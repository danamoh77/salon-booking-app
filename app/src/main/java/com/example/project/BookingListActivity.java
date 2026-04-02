package com.example.project;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class BookingListActivity extends AppCompatActivity {

    ListView listViewBookings;
    Button btnBackToMenu;

    ArrayList<Booking> bookingsList = new ArrayList<>();
    ArrayList<String> bookingStrings = new ArrayList<>();

    FirebaseDatabase database;
    DatabaseReference bookingsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);

        // عناصر الواجهة
        listViewBookings = findViewById(R.id.listViewBookings);
        btnBackToMenu   = findViewById(R.id.btnBackToMenu);

        // زر Back to Menu
        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(BookingListActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Firebase
        database = FirebaseDatabase.getInstance();
        bookingsRef = database.getReference("bookings");

        // تحميل الحجوزات من Firebase
        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingsList.clear();
                bookingStrings.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Booking booking = ds.getValue(Booking.class);
                    if (booking != null) {
                        bookingsList.add(booking);
                        bookingStrings.add(
                                booking.bookingCode + " | " +
                                        booking.service     + " | " +
                                        booking.date        + " " +
                                        booking.time
                        );
                    }
                }

                ArrayAdapter<String> adapter =
                        new ArrayAdapter<>(BookingListActivity.this,
                                android.R.layout.simple_list_item_1,
                                bookingStrings);
                listViewBookings.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BookingListActivity.this,
                        "Error loading bookings", Toast.LENGTH_SHORT).show();
            }
        });

        // عند الضغط على أي حجز خيارات (تحديث / حذف)
        listViewBookings.setOnItemClickListener((parent, view, position, id) -> {
            Booking selectedBooking = bookingsList.get(position);

            AlertDialog.Builder builder =
                    new AlertDialog.Builder(BookingListActivity.this);
            builder.setTitle("Booking Options");
            builder.setMessage("Choose an action for booking code: "
                    + selectedBooking.bookingCode);

            // Update → يروح لصفحة تحديث
            builder.setPositiveButton("Update", (dialog, which) -> {
                Intent intent = new Intent(
                        BookingListActivity.this,
                        UpdateBookingActivity.class
                );
                intent.putExtra("bookingCode", selectedBooking.bookingCode);
                startActivity(intent);
            });

            // Delete → يروح لصفحة DeleteBookingActivity
            builder.setNegativeButton("Delete", (dialog, which) -> {
                Intent intent = new Intent(
                        BookingListActivity.this,
                        DeleteBookingActivity.class
                );

                intent.putExtra("bookingCode", selectedBooking.bookingCode);
                startActivity(intent);
            });

            builder.setNeutralButton("Cancel", null);
            builder.show();
        });
    }
}
