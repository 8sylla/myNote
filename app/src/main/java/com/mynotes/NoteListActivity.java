package com.mynotes;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.mynotes.adapter.NoteAdapter;
import com.mynotes.manager.NoteManager;
import com.mynotes.model.Note;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class NoteListActivity extends AppCompatActivity {

    private ListView listView;
    private NoteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_list);
        setTitle("Mes Notes");

        listView = findViewById(R.id.list_view_notes);
        FloatingActionButton fab = findViewById(R.id.fab_add);

        // Initialisation de l'adapter avec le Singleton
        adapter = new NoteAdapter(this, NoteManager.getInstance().getNotes());
        listView.setAdapter(adapter);

        // Navigation vers Ajouter (Intent explicite)
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NoteListActivity.this, AddNoteActivity.class);
                startActivity(intent);
            }
        });

        // Navigation vers Détails (Click sur item)
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Note selectedNote = (Note) adapter.getItem(position);
                Intent intent = new Intent(NoteListActivity.this, DetailsNoteActivity.class);
                // On passe l'objet complet (il est Serializable)
                intent.putExtra("note_data", selectedNote);
                startActivity(intent);
            }
        });
    }

    // Astuce Pro : Rafraîchir la liste au retour de l'écran d'ajout
    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
    }
}