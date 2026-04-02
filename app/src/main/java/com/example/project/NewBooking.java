package com.example.project;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.UUID;

public class NewBooking extends AppCompatActivity {

    EditText etName, etPhone, etDate, etTime;
    Spinner spinnerService;
    TextView tvTotal;
    Button btnBookNow, btnBackToMenu;

    FirebaseDatabase database;
    DatabaseReference bookingsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_booking);

        // ربط عناصر الواجهة
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        spinnerService = findViewById(R.id.spinnerService);
        tvTotal = findViewById(R.id.tvTotal);
        btnBookNow = findViewById(R.id.btnBookNow);
        btnBackToMenu = findViewById(R.id.btnBackToMenu);

        // Firebase
        database = FirebaseDatabase.getInstance();
        bookingsRef = database.getReference("bookings");

        // الخدمات داخل الـ Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.services_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerService.setAdapter(adapter);

        // Date & Time pickers
        Calendar calendar = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    NewBooking.this,
                    (DatePicker view, int y, int m, int d) ->
                            etDate.setText(d + "/" + (m + 1) + "/" + y),
                    year, month, day
            );
            dialog.show();
        });

        etTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timeDialog = new TimePickerDialog(
                    NewBooking.this,
                    (TimePicker view, int h, int m) ->
                            etTime.setText(String.format("%02d:%02d", h, m)),
                    hour, minute, true
            );
            timeDialog.show();
        });

        // زر Book Now
        btnBookNow.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String service = spinnerService.getSelectedItem().toString();

            if (name.isEmpty() || phone.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(NewBooking.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // توليد كود حجز فريد
            String bookingCode = "BB-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            // حساب السعر
            int price = getServicePrice(service);
            tvTotal.setText("Total: " + price + " SAR");

            // إنشاء الكائن
            Booking booking = new Booking(
                    name,
                    phone,
                    service,
                    date,
                    time,
                    price,
                    bookingCode
            );

            //  Save to Firebase
            bookingsRef.child(bookingCode).setValue(booking)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(NewBooking.this,
                                "Booking Confirmed!\nCode: " + bookingCode,
                                Toast.LENGTH_LONG).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(NewBooking.this,
                                "Error saving booking: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        });

        //  Back to Menu button
        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(NewBooking.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // حساب السعر حسب الخدمة
    private int getServicePrice(String service) {
        switch (service) {
            case "Hair Cut":
                return 80;
            case "Blow Dry":
                return 60;
            case "Hair Color":
                return 200;
            case "Manicure":
                return 70;
            case "Pedicure":
                return 90;
            default:
                return 100;
        }
    }
}
