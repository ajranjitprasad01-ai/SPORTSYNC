package com.sportsync.app.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.sportsync.app.R;

public class MatchQRActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_qr);

        ImageView ivQrCode = findViewById(R.id.ivQrCode);
        String matchId = getIntent().getStringExtra("MATCH_ID");

        if (matchId != null) {
            try {
                // Generate QR Code bitmap from the Match ID
                BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
                Bitmap bitmap = barcodeEncoder.encodeBitmap(matchId, BarcodeFormat.QR_CODE, 800, 800);
                ivQrCode.setImageBitmap(bitmap);
            } catch (Exception e) {
                Toast.makeText(this, "Error generating QR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Invalid Match ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}