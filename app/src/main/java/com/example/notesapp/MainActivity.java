package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.SearchView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import com.example.notesapp.adapter.NoteAdapter;
import com.example.notesapp.room.Note;
import com.example.notesapp.viewmodel.NoteViewModel;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    SearchView searchView;
    NoteAdapter adapter;
    NoteViewModel viewModel;

    List<Note> noteList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        adapter = new NoteAdapter(noteList, new NoteAdapter.OnItemClickListener() {
            @Override
            public void onEdit(Note note) {
                Intent i = new Intent(MainActivity.this, AddEditNoteActivity.class);
                i.putExtra("id", note.id);
                i.putExtra("title", note.title);
                i.putExtra("desc", note.description);
                i.putExtra("color", note.getColor());
                startActivity(i);
            }

            @Override
            public void onDelete(Note note) {
                viewModel.delete(note);
            }
        });

        recyclerView.setAdapter(adapter);

        // 🔥 Observe Room DB
        viewModel.getAllNotes().observe(this, notes -> {
            noteList = notes;
            adapter.updateList(notes);
        });

        // ➕ Add button
        findViewById(R.id.btnAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddNoteActivity.class))
        );

        // 🔍 Search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        // 🔥 Firebase sync only once
        syncFirebase();
    }

    // ✅ Firebase → Room sync (NO duplicate + color fix)
    private void syncFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("notes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    viewModel.deleteAll(); // clear old data

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {

                        String id = doc.getId();
                        String title = doc.getString("title");
                        String desc = doc.getString("desc");
                        String time = doc.getString("time");
                        String color = doc.getString("color"); // 🎨 FIX

                        // null safety
                        if (color == null) color = "#FFFFFF";

                        if (title != null && desc != null) {
                            viewModel.insert(new Note(id, title, desc, time, color));
                        }
                    }
                });
    }

    // 🔍 Filter
    private void filter(String text) {
        List<Note> filtered = new ArrayList<>();

        for (Note note : noteList) {
            if (note.title.toLowerCase().contains(text.toLowerCase())
                    || note.description.toLowerCase().contains(text.toLowerCase())) {
                filtered.add(note);
            }
        }

        adapter.updateList(filtered);
    }
}