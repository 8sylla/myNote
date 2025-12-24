package com.mynotes;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.mynotes.manager.NoteManager;
import com.mynotes.model.Note;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddNoteActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 100;
    private static final int REQUEST_PERMISSION_CAMERA = 200;

    private EditText etTitle, etDesc;
    private Spinner spinnerPriority;
    private ImageView ivNoteImage;
    private Button btnSave;

    private String currentPhotoUriString = null; // On stocke l'URI (content://...)
    private Note noteToEdit = null;
    private boolean isEditMode = false;
    private Bitmap tempBitmap = null; // Pour garder l'image en mémoire avant sauvegarde

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        etTitle = findViewById(R.id.et_title);
        etDesc = findViewById(R.id.et_desc);
        spinnerPriority = findViewById(R.id.spinner_priority);
        ivNoteImage = findViewById(R.id.iv_note_image);
        Button btnPhoto = findViewById(R.id.btn_photo);
        btnSave = findViewById(R.id.btn_save);

        String[] priorities = {"Basse", "Moyenne", "Haute"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities);
        spinnerPriority.setAdapter(adapter);

        if (getIntent().hasExtra("note_to_edit")) {
            noteToEdit = (Note) getIntent().getSerializableExtra("note_to_edit");
            isEditMode = true;
            setupEditMode();
        } else {
            setTitle("Nouvelle Note");
        }

        btnPhoto.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnSave.setOnClickListener(v -> saveNote());
    }

    private void setupEditMode() {
        setTitle("Modifier la note");
        btnSave.setText("Mettre à jour");
        etTitle.setText(noteToEdit.getNom());
        etDesc.setText(noteToEdit.getDescription());

        String[] priorities = {"Basse", "Moyenne", "Haute"};
        for(int i=0; i<priorities.length; i++) {
            if(priorities[i].equals(noteToEdit.getPriority())) {
                spinnerPriority.setSelection(i);
                break;
            }
        }

        // Charger l'image depuis l'URI de la galerie
        if (noteToEdit.getImagePath() != null) {
            currentPhotoUriString = noteToEdit.getImagePath();
            try {
                Uri imageUri = Uri.parse(currentPhotoUriString);
                ivNoteImage.setImageURI(imageUri);
                ivNoteImage.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION_CAMERA);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            tempBitmap = (Bitmap) extras.get("data");

            ivNoteImage.setVisibility(View.VISIBLE);
            ivNoteImage.setImageBitmap(tempBitmap);
        }
    }

    // --- NOUVELLE MÉTHODE : SAUVEGARDE DANS LA GALERIE PUBLIQUE ---
    private String saveImageToGallery(Bitmap bitmap) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "MyNotes_" + timeStamp + ".jpg";

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, imageFileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

        // Pour Android 10+ (Q), on organise dans un dossier "Pictures/MyNotes"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MyNotes");
        }

        ContentResolver resolver = getContentResolver();
        Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        try {
            if (uri != null) {
                OutputStream stream = resolver.openOutputStream(uri);
                if (stream != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                    stream.close();
                    return uri.toString(); // On retourne l'adresse de la galerie (content://...)
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur sauvegarde image", Toast.LENGTH_SHORT).show();
        }
        return null;
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();

        if (title.isEmpty()) {
            etTitle.setError("Titre requis");
            return;
        }

        // Si on a pris une nouvelle photo, on la sauvegarde dans la galerie maintenant
        if (tempBitmap != null) {
            currentPhotoUriString = saveImageToGallery(tempBitmap);
            Toast.makeText(this, "Photo enregistrée dans la Galerie", Toast.LENGTH_SHORT).show();
        }

        if (isEditMode) {
            noteToEdit.setNom(title);
            noteToEdit.setDescription(desc);
            noteToEdit.setPriority(priority);
            if (currentPhotoUriString != null) {
                noteToEdit.setImagePath(currentPhotoUriString);
            }
            NoteManager.getInstance().updateNote(noteToEdit);
            Toast.makeText(this, "Note modifiée", Toast.LENGTH_SHORT).show();
        } else {
            String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            Note newNote = new Note(title, desc, date, priority, currentPhotoUriString);
            NoteManager.getInstance().addNote(newNote);
            Toast.makeText(this, "Note créée", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    // Permission Result (identique)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_CAMERA && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        }
    }
}