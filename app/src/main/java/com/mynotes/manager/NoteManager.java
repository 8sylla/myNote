package com.mynotes.manager;


import com.mynotes.model.Note;
import java.util.ArrayList;
import java.util.List;

public class NoteManager {
    private static NoteManager instance;
    private List<Note> notes;

    private NoteManager() {
        notes = new ArrayList<>();
    }

    public static synchronized NoteManager getInstance() {
        if (instance == null) {
            instance = new NoteManager();
        }
        return instance;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void addNote(Note note) {
        notes.add(note);
    }

    public void updateNote(Note updatedNote) {
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(updatedNote.getId())) {
                notes.set(i, updatedNote);
                return;
            }
        }
    }

    public void deleteNote(Note noteToDelete) {
        // On utilise removeIf (Java 8+) ou une boucle classique
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(noteToDelete.getId())) {
                notes.remove(i);
                return;
            }
        }
    }
}
