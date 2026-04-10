package com.example.notesapp.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {

    @PrimaryKey
    @NonNull
    public String id;

    public String title;
    public String description;
    public String time;
    public String color;

    // Empty constructor
    public Note() {
    }

    // ✅ Correct constructor
    public Note(@NonNull String id, String title, String description, String time,String color) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.time = time;
        this.color=color;
    }

    // ✅ Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTime() {
        return time;
    }
    public String getColor() {
        return color;
    }
}