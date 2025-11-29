package com.cscorner.duolingo2.Fragment;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.cscorner.duolingo2.R;
import com.google.android.material.button.MaterialButton;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MaterialFragment extends Fragment {

    private static final String TAG = "MaterialFragment";

    private ImageView imageView;
    private TextView tvResult;
    private Bitmap selectedBitmap;

    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;

    private Uri photoUri;
    private File photoFile;

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        selectedBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
                        imageView.setImageBitmap(selectedBitmap);
                        tvResult.setText(""); // Clear previous result
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK) {
                    // Load the bitmap from the file we created earlier
                    try {
                        // Decode with scaling to avoid OOM errors
                        selectedBitmap = getBitmapFromFile(photoFile.getAbsolutePath());
                        imageView.setImageBitmap(selectedBitmap);
                        tvResult.setText(""); // Clear previous result
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Failed to load captured image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(getContext(), "Camera permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_material, container, false);

        imageView = view.findViewById(R.id.imageView);
        tvResult = view.findViewById(R.id.tvResult);
        MaterialButton btnSelect = view.findViewById(R.id.btnSelect);
        MaterialButton btnCapture = view.findViewById(R.id.btnCapture);
        MaterialButton btnDetect = view.findViewById(R.id.btnDetect);

        preferences = requireContext().getSharedPreferences("DUOLINGO_PREF", 0);
        editor = preferences.edit();

        Toast.makeText(getContext(), "Material Fragment Loaded", Toast.LENGTH_SHORT).show();

        btnSelect.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnCapture.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnDetect.setOnClickListener(v -> {
            if (selectedBitmap != null) {
                detectText(selectedBitmap);
            } else {
                Toast.makeText(getContext(), "Please select or capture an image first", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            try {
                photoFile = createImageFile();
                photoUri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                cameraLauncher.launch(intent);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Error creating image file", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private File createImageFile() throws IOException {
        // Create an image file name with timestamp
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireActivity().getExternalFilesDir(null);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );
        return image;
    }

    private Bitmap getBitmapFromFile(String path) {
        // Optionally scale down the bitmap to avoid OOM if image is too large
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1; // change to 2 or 4 if needed to scale down

        return BitmapFactory.decodeFile(path, options);
    }

    private void detectText(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(result -> {
                    StringBuilder resultText = new StringBuilder();
                    for (Text.TextBlock block : result.getTextBlocks()) {
                        resultText.append(block.getText()).append("\n");
                    }
                    tvResult.setText(resultText.toString());

                    editor.putString("last_detected_text", resultText.toString());
                    editor.apply();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(),
                        "Failed to detect text: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
    }
}
