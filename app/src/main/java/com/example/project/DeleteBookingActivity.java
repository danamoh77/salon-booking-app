package com.example.project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DeleteBookingActivity extends AppCompatActivity {

    TextView tvBookingCode;
    Button btnConfirmDelete, btnCancelDelete;
    DatabaseReference databaseBookings;

    String bookingCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_booking);

        // ربط عناصر الواجهة
        tvBookingCode = findViewById(R.id.tvBookingCode);
        btnConfirmDelete = findViewById(R.id.btnConfirmDelete);
        btnCancelDelete = findViewById(R.id.btnCancelDelete);

        // مرجع الـ Firebase Realtime Database
        databaseBookings = FirebaseDatabase.getInstance().getReference("bookings");

        // استلام كود الحجز من الإنتنت
        Intent intent = getIntent();
        bookingCode = intent.getStringExtra("bookingCode");

        if (bookingCode != null && !bookingCode.isEmpty()) {
            tvBookingCode.setText(bookingCode);
        } else {
            tvBookingCode.setText("-");
            Toast.makeText(this, "No booking code received", Toast.LENGTH_SHORT).show();
        }

        // زر Yes, delete
        btnConfirmDelete.setOnClickListener(v -> {
            if (bookingCode == null || bookingCode.isEmpty()) {
                Toast.makeText(DeleteBookingActivity.this,
                        "Booking code is missing", Toast.LENGTH_SHORT).show();
                return;
            }

            databaseBookings.child(bookingCode).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(DeleteBookingActivity.this,
                                "Booking deleted successfully", Toast.LENGTH_SHORT).show();

                        // نرجع لقائمة الحجوزات
                        Intent backIntent = new Intent(DeleteBookingActivity.this,
                                BookingListActivity.class);
                        backIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(backIntent);
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(DeleteBookingActivity.this,
                                    "Failed to delete booking", Toast.LENGTH_SHORT).show()
                    );
        });

        // زر No
        btnCancelDelete.setOnClickListener(v -> {
            // رجوع لصفحة قائمة الحجوزات بدون حذف
            Intent backIntent = new Intent(DeleteBookingActivity.this,
                    BookingListActivity.class);
            backIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(backIntent);
            finish();
        });
    }
}
