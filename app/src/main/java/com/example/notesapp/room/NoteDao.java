package com.example.notesapp.room;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import java.util.List;

@Dao
public interface NoteDao {

    // ⭐ IMPORTANT FIX
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    // ✅ Get all notes
    @Query("SELECT * FROM notes")
    LiveData<List<Note>> getAllNotes();

    // ✅ Delete all
    @Query("DELETE FROM notes")
    void deleteAll();

    // ✅ Search
    @Query("SELECT * FROM notes WHERE title LIKE :search OR description LIKE :search")
    LiveData<List<Note>> searchNotes(String search);
}