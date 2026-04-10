package com.example.notesapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.firestore.FirebaseFirestore;
import com.example.notesapp.viewmodel.NoteViewModel;
import com.example.notesapp.room.Note;

import java.util.HashMap;
import java.util.Map;

public class AddNoteActivity extends AppCompatActivity {

    EditText etTitle, etDesc;
    Button btnSave;

    FirebaseFirestore db;
    NoteViewModel viewModel;

    String color = "#FFF59D"; // 🎨 Default Yellow

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        btnSave = findViewById(R.id.btnSave);

        db = FirebaseFirestore.getInstance();
        viewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        btnSave.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (title.isEmpty()) {
                etTitle.setError("Enter title");
                return;
            }

            btnSave.setEnabled(false);

            // 🕒 Current Time
            String currentTime = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                    .format(new java.util.Date());

            // 🆔 Unique ID
            String id = db.collection("notes").document().getId();

            // 🔥 Firebase data
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);
            map.put("title", title);
            map.put("desc", desc);
            map.put("time", currentTime);
            map.put("color", color); // 🎨 ADD THIS

            // 🔥 Firebase Save
            db.collection("notes")
                    .document(id)
                    .set(map)
                    .addOnSuccessListener(unused -> {

                        // ✅ Room Save
                        Note note = new Note(id, title, desc, currentTime, color);
                        viewModel.insert(note);

                        Toast.makeText(this, "Saved ✅", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnSave.setEnabled(true);
                        Toast.makeText(this, "Error ❌", Toast.LENGTH_SHORT).show();
                    });

        });
    }
}