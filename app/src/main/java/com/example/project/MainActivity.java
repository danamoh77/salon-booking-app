package com.example.project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    Button btnBookingNow;
    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnBookingNow = findViewById(R.id.btnBookingNow);
        bottomNav = findViewById(R.id.bottomNav);

        //  Booking Now Button
        btnBookingNow.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NewBooking.class);
            startActivity(intent);
        });

        // Bar
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;

            } else if (id == R.id.nav_my_booking) {
                Intent intent = new Intent(MainActivity.this, BookingListActivity.class);
                startActivity(intent);
                return true;

            } else if (id == R.id.nav_more) {
                //  Gift Card
                Intent intent = new Intent(MainActivity.this, GiftActivity.class);
                startActivity(intent);
                return true;
            }

            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }
}
