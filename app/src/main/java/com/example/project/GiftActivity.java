package com.example.project;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class GiftActivity extends AppCompatActivity {

    EditText etFrom, etTo, etService;
    Button btnShowCard, btnBackToMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gift);

        // ربط عناصر الواجهة اللي ب XML
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etService = findViewById(R.id.etService);
        btnShowCard = findViewById(R.id.btnShowCard);
        btnBackToMenu = findViewById(R.id.btnBackToMenu);

        // زر يطلع لنا الكارد
        btnShowCard.setOnClickListener(v -> {
            String from = etFrom.getText().toString().trim();
            String to = etTo.getText().toString().trim();
            String service = etService.getText().toString().trim();

            if (from.isEmpty() || to.isEmpty() || service.isEmpty()) {
                Toast.makeText(GiftActivity.this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String message =
                    "From: " + from + "\n" +
                            "To: " + to + "\n" +
                            "Service: " + service + "\n\n" +
                            "Enjoy your glow time at our salon!";

            new AlertDialog.Builder(GiftActivity.this)
                    .setTitle("Gift Card")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        });

        // زر الرجوع الى MainActivity
        btnBackToMenu.setOnClickListener(v -> {
            Intent intent = new Intent(GiftActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
