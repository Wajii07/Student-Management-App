package com.example.myapplication;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.IOException;
public class OCRActivity extends AppCompatActivity {
    private ImageView selectedImageView;
    private EditText extractedText;
    private ProgressBar ocrProgress;
    private Button selectImageButton;
    private Button extractTextButton;
    private Button copyTextButton;
    private Button clearButton;
    private Uri selectedImageUri;
    private TextRecognizer textRecognizer;
    private boolean isProcessing = false;

    // System image picker
    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {

                            selectedImageUri = uri;

                            selectedImageView.setImageURI(uri);

                            extractedText.setText("");

                            extractTextButton.setEnabled(true);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocractivity);

        // Connect XML views with Java
        selectedImageView =
                findViewById(R.id.selectedImageView);

        extractedText =
                findViewById(R.id.extractedText);

        ocrProgress =
                findViewById(R.id.ocrProgress);

        selectImageButton =
                findViewById(R.id.selectImageButton);

        extractTextButton =
                findViewById(R.id.extractTextButton);

        copyTextButton =
                findViewById(R.id.copyTextButton);

        clearButton =
                findViewById(R.id.clearButton);

        // Initialize Google ML Kit text recognition model
        textRecognizer = TextRecognition.getClient(
                TextRecognizerOptions.DEFAULT_OPTIONS
        );

        // Select image from gallery
        selectImageButton.setOnClickListener(v -> {

            imagePicker.launch("image/*");
        });

        // Extract text using AI model
        extractTextButton.setOnClickListener(v -> {

            recognizeText();
        });

        // Copy recognized text
        copyTextButton.setOnClickListener(v -> {

            copyExtractedText();
        });

        // Clear image and text
        clearButton.setOnClickListener(v -> {

            clearScanner();
        });
    }

    // Perform OCR using Google ML Kit
    private void recognizeText() {

        if (isProcessing) {
            return;
        }

        if (selectedImageUri == null) {

            Toast.makeText(
                    this,
                    "Please select an image first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        setProcessing(true);

        extractedText.setText("");

        try {

            // Convert selected image into ML Kit input
            InputImage image = InputImage.fromFilePath(
                    this,
                    selectedImageUri
            );

            // Run AI text recognition
            textRecognizer.process(image)

                    .addOnSuccessListener(result -> {

                        if (isDestroyed() || isFinishing()) {
                            return;
                        }

                        String recognizedText =
                                result.getText();

                        if (recognizedText.trim().isEmpty()) {

                            extractedText.setText("");

                            Toast.makeText(
                                    OCRActivity.this,
                                    "No text detected in the image",
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            extractedText.setText(
                                    recognizedText
                            );

                            Toast.makeText(
                                    OCRActivity.this,
                                    "Text extracted successfully",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })

                    .addOnFailureListener(e -> {

                        if (isDestroyed() || isFinishing()) {
                            return;
                        }

                        Toast.makeText(
                                OCRActivity.this,
                                "Text recognition failed: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    })

                    .addOnCompleteListener(task -> {

                        if (!isDestroyed() && !isFinishing()) {
                            setProcessing(false);
                        }
                    });

        } catch (IOException | SecurityException e) {

            setProcessing(false);

            Toast.makeText(
                    this,
                    "Unable to read selected image",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Copy extracted text to clipboard
    private void copyExtractedText() {

        String text = extractedText
                .getText().toString().trim();

        if (text.isEmpty()) {

            Toast.makeText(
                    this,
                    "No text available to copy",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(
                        Context.CLIPBOARD_SERVICE
                );

        if (clipboard != null) {

            ClipData clip = ClipData.newPlainText(
                    "Extracted Text",
                    text
            );

            clipboard.setPrimaryClip(clip);

            Toast.makeText(
                    this,
                    "Text copied to clipboard",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Reset scanner
    private void clearScanner() {

        selectedImageUri = null;

        selectedImageView.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        extractedText.setText("");

        extractTextButton.setEnabled(false);

        Toast.makeText(
                this,
                "Scanner cleared",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Manage loading state
    private void setProcessing(boolean processing) {

        isProcessing = processing;

        ocrProgress.setVisibility(
                processing ? View.VISIBLE : View.GONE
        );

        selectImageButton.setEnabled(!processing);

        extractTextButton.setEnabled(
                !processing && selectedImageUri != null
        );

        copyTextButton.setEnabled(!processing);

        clearButton.setEnabled(!processing);
    }

    // Release AI model resources
    @Override
    protected void onDestroy() {

        if (textRecognizer != null) {
            textRecognizer.close();
        }

        super.onDestroy();
    }
}
