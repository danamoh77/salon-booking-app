package com.example.project;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;

public class UpdateBookingActivity extends AppCompatActivity {

    EditText etName, etPhone, etDate, etTime;
    Spinner spinnerService;
    TextView tvTotal;
    Button btnUpdate, btnBackMenu;

    FirebaseDatabase database;
    DatabaseReference bookingsRef;

    String bookingCode;
    Booking currentBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_booking);

        // ربط عناصر الواجهة
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        spinnerService = findViewById(R.id.spinnerService);
        tvTotal = findViewById(R.id.tvTotal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnBackMenu = findViewById(R.id.btnBackMenu);

        // زر Back to Menu
        btnBackMenu.setOnClickListener(v -> {
            Intent intent = new Intent(UpdateBookingActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // Firebase
        database = FirebaseDatabase.getInstance();
        bookingsRef = database.getReference("bookings");


        bookingCode = getIntent().getStringExtra("bookingCode");

        // الخدمات داخل الـ Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.services_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerService.setAdapter(adapter);

        // جلب بيانات الحجز من Firebase
        bookingsRef.child(bookingCode).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                currentBooking = snapshot.getValue(Booking.class);
                if (currentBooking != null) {
                    etName.setText(currentBooking.name);
                    etPhone.setText(currentBooking.phone);
                    etDate.setText(currentBooking.date);
                    etTime.setText(currentBooking.time);
                    tvTotal.setText("Total: " + currentBooking.price + " SAR");

                    int spinnerPosition = adapter.getPosition(currentBooking.service);
                    spinnerService.setSelection(spinnerPosition);
                }
            } else {
                Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error loading booking", Toast.LENGTH_SHORT).show()
        );

        // Date & Time pickers
        Calendar calendar = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    UpdateBookingActivity.this,
                    (view, y, m, d) -> etDate.setText(d + "/" + (m + 1) + "/" + y),
                    year, month, day
            );
            dialog.show();
        });

        etTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timeDialog = new TimePickerDialog(
                    UpdateBookingActivity.this,
                    (view, h, m) -> etTime.setText(String.format("%02d:%02d", h, m)),
                    hour, minute, true
            );
            timeDialog.show();
        });

        // زر التحديث
        btnUpdate.setOnClickListener(v -> {
            if (currentBooking == null) {
                Toast.makeText(UpdateBookingActivity.this,
                        "No booking loaded", Toast.LENGTH_SHORT).show();
                return;
            }

            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String service = spinnerService.getSelectedItem().toString();

            if (name.isEmpty() || phone.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(UpdateBookingActivity.this,
                        "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // تحديث بيانات الحجز
            currentBooking.name = name;
            currentBooking.phone = phone;
            currentBooking.date = date;
            currentBooking.time = time;
            currentBooking.service = service;

            bookingsRef.child(bookingCode).setValue(currentBooking)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(UpdateBookingActivity.this,
                                "Booking updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(UpdateBookingActivity.this,
                                    "Error updating booking", Toast.LENGTH_SHORT).show()
                    );
        });
    }
}
