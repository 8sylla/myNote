package com.mynotes;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mynotes.manager.NoteManager;
import com.mynotes.model.Note;

public class DetailsNoteActivity extends AppCompatActivity {

    private TextView tvTitle, tvDate, tvDesc, tvPriority;
    private ImageView ivImage;
    private Note currentNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_note);

        // --- 1. CONFIGURATION DE LA TOOLBAR (OBLIGATOIRE POUR LE MENU) ---
        Toolbar toolbar = findViewById(R.id.toolbar_details);
        setSupportActionBar(toolbar); // Dit à l'activité : "Utilise cette barre comme ActionBar"

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Flèche retour
            getSupportActionBar().setTitle("Détails");
        }

        // Liaison des vues
        tvTitle = findViewById(R.id.tv_details_title);
        tvDate = findViewById(R.id.tv_details_date);
        tvDesc = findViewById(R.id.tv_details_desc);
        tvPriority = findViewById(R.id.tv_details_priority);
        ivImage = findViewById(R.id.iv_details_image);
        FloatingActionButton fabEdit = findViewById(R.id.fab_edit);

        // Récupération des données
        currentNote = (Note) getIntent().getSerializableExtra("note_data");

        if (currentNote != null) {
            displayNoteData(currentNote);
        }

        // Clic sur Editer
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailsNoteActivity.this, AddNoteActivity.class);
                intent.putExtra("note_to_edit", currentNote);
                startActivity(intent);
                finish();
            }
        });
    }

    // --- 2. AFFICHER LE MENU (Charge le fichier xml créé à l'étape 1) ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_details, menu);
        return true;
    }

    // --- 3. GÉRER LE CLIC SUR LES BOUTONS DU MENU ---
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Si on clique sur la flèche retour
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        // Si on clique sur la Poubelle (Supprimer)
        else if (id == R.id.action_delete) {
            showDeleteConfirmationDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void displayNoteData(Note note) {
        tvTitle.setText(note.getNom());
        tvDate.setText(note.getDate());
        tvDesc.setText(note.getDescription());
        tvPriority.setText(note.getPriority());

        // Gestion de l'image (URI Galerie)
        if (note.getImagePath() != null && !note.getImagePath().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(note.getImagePath());
                ivImage.setImageURI(imageUri);
                ivImage.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                ivImage.setVisibility(View.GONE);
            }
        }

        // Couleur Priorité
        int colorRes;
        switch (note.getPriority()) {
            case "Haute": colorRes = R.color.priority_high; break;
            case "Moyenne": colorRes = R.color.priority_medium; break;
            default: colorRes = R.color.priority_low; break;
        }
        tvPriority.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }

    // Fenêtre de confirmation avant suppression
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la note ?")
                .setMessage("Cette action est irréversible.")
                .setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        NoteManager.getInstance().deleteNote(currentNote);
                        Toast.makeText(DetailsNoteActivity.this, "Note supprimée", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}