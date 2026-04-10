package com.example.notesapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.notesapp.repository.NoteRepository;
import com.example.notesapp.room.Note;

import java.util.List;

public class NoteViewModel extends AndroidViewModel {

    private NoteRepository repository;
    private LiveData<List<Note>> allNotes;

    public NoteViewModel(@NonNull Application application) {
        super(application);
        repository = new NoteRepository(application);
        allNotes = repository.getAllNotes();
    }

    // 📥 Get all notes
    public LiveData<List<Note>> getAllNotes() {
        return allNotes;
    }

    // ➕ Insert
    public void insert(Note note) {
        repository.insert(note);
    }

    // ✏️ Update
    public void update(Note note) {
        repository.update(note);
    }

    // ❌ Delete
    public void delete(Note note) {
        repository.delete(note);
    }

    // ❌ Delete all (IMPORTANT for Firebase sync)
    public void deleteAll() {
        repository.deleteAll();
    }

    // 🔍 Search
    public LiveData<List<Note>> searchNotes(String query) {
        return repository.searchNotes(query);
    }
}