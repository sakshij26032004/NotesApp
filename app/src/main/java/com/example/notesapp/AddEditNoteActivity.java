package com.example.notesapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.notesapp.room.Note;
import com.example.notesapp.viewmodel.NoteViewModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddEditNoteActivity extends AppCompatActivity {

    EditText etTitle, etDesc;
    Button btnSave;

    NoteViewModel viewModel;
    FirebaseFirestore db;

    String id = null; // ⭐ अब String ID
    String color = "#FFF59D"; // 🎨 default yellow

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        btnSave = findViewById(R.id.btnSave);

        viewModel = new ViewModelProvider(this).get(NoteViewModel.class);
        db = FirebaseFirestore.getInstance();

        // 🔥 Edit case
        if (getIntent().hasExtra("id")) {
            id = getIntent().getStringExtra("id"); // ⭐ String
            etTitle.setText(getIntent().getStringExtra("title"));
            etDesc.setText(getIntent().getStringExtra("desc"));
        }

        btnSave.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            String currentTime = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                    .format(new java.util.Date());
            // 🔥 NEW NOTE
            if (id == null) {

                String docId = db.collection("notes").document().getId(); // ⭐ Firebase ID

                Note note = new Note(docId, title, desc,currentTime,color);
                viewModel.insert(note); // Room

                Map<String, Object> map = new HashMap<>();
                map.put("title", title);
                map.put("desc", desc);
                map.put("time", currentTime);
                map.put("color",color);

                db.collection("notes").document(docId).set(map); // Firebase

                Toast.makeText(this, "Note added", Toast.LENGTH_SHORT).show();
            }

            // 🔥 UPDATE NOTE
            else {

                Note note = new Note(id, title, desc,currentTime,color);
                viewModel.update(note); // REPLACE (DAO me already set hai)

                Map<String, Object> map = new HashMap<>();
                map.put("title", title);
                map.put("desc", desc);
                map.put("time", currentTime);

                db.collection("notes").document(id).set(map); // update Firebase

                Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }
}