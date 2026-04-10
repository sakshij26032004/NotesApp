package com.example.notesapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.notesapp.room.Note;
import com.example.notesapp.room.NoteDao;
import com.example.notesapp.room.NoteDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private NoteDao noteDao;
    private LiveData<List<Note>> allNotes;
    private ExecutorService executor;
    private FirebaseFirestore firestore;

    public NoteRepository(Application application) {
        NoteDatabase db = NoteDatabase.getInstance(application);
        noteDao = db.noteDao();
        allNotes = noteDao.getAllNotes();

        executor = Executors.newSingleThreadExecutor();
        firestore = FirebaseFirestore.getInstance();
    }

    // 📥 Get all notes (Room)
    public LiveData<List<Note>> getAllNotes() {
        return allNotes;
    }

    // ➕ Insert note
    public void insert(Note note) {
        executor.execute(() -> noteDao.insert(note));
    }


    // ✏️ Update note
    public void update(Note note) {
        executor.execute(() -> noteDao.update(note));
    }

    // ❌ Delete note
    public void delete(Note note) {
        executor.execute(() -> noteDao.delete(note));
    }

    public void deleteAll() {
        NoteDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.deleteAll();
        });
    }

    // 🔍 Search notes
    public LiveData<List<Note>> searchNotes(String query) {
        return noteDao.searchNotes(query);
    }
}