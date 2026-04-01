package com.example.qrcodegenerator;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class MainActivity extends AppCompatActivity {

    // Declare variables
    private EditText editTextLink;
    private Button buttonGenerate;
    private ImageView imageViewQR;
    private TextView textViewHint;
    private AlertDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Java variables with XML elements
        editTextLink = findViewById(R.id.editTextLink);
        buttonGenerate = findViewById(R.id.buttonGenerate);
        imageViewQR = findViewById(R.id.imageViewQR);
        textViewHint = findViewById(R.id.textViewHint);

        // Set click listener for the button
        buttonGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateQRCode();
            }
        });
    }

    private void generateQRCode() {
        // Get the link from the input field
        String link = editTextLink.getText().toString().trim();

        // Check if the link is empty
        if (link.isEmpty()) {
            Toast.makeText(this, "Please paste a link first!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show the "Generating Code" window using AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Please Wait");
        builder.setMessage("Generating Code...");
        builder.setCancelable(false); // User cannot cancel it

        progressDialog = builder.create();
        progressDialog.show();

        // Create a delay of 2 seconds (to simulate processing)
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    // Generate the QR code
                    Bitmap qrCode = generateQR(link, 400, 400);

                    // Display the QR code
                    imageViewQR.setImageBitmap(qrCode);
                    imageViewQR.setVisibility(View.VISIBLE);

                    // Hide the hint text
                    textViewHint.setVisibility(View.GONE);

                    // Close the progress dialog
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    // Show success message
                    Toast.makeText(MainActivity.this, "QR Code Generated Successfully!", Toast.LENGTH_SHORT).show();

                } catch (WriterException e) {
                    // If error occurs
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "Error: Could not generate QR code", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        }, 2000); // 2 seconds delay
    }

    // Method to generate QR code as Bitmap
    private Bitmap generateQR(String text, int width, int height) throws WriterException {
        // Create QR code writer
        QRCodeWriter writer = new QRCodeWriter();

        // Encode the text into a QR code matrix
        BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height);

        // Create a bitmap to hold the QR code
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

        // Fill the bitmap with black and white pixels
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Set pixel color: black for QR code, white for background
                bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }

        return bitmap;
    }
}