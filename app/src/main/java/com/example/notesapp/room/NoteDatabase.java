package com.example.notesapp.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Note.class}, version = 1)
public abstract class NoteDatabase extends RoomDatabase {

    public abstract NoteDao noteDao();

    private static volatile NoteDatabase instance;

    // 🔥 ADD THIS (IMPORTANT)
    private static final int NUMBER_OF_THREADS = 4;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static synchronized NoteDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            NoteDatabase.class,
                            "notes_db"
                    )
                    // ❗ REMOVE THIS (not recommended)
                    // .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}

//package com.example.notesapp.room;


//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
//import com.example.notesapp.room.Note;
//
//import android.content.Context;
//import androidx.room.*;
//
//
//
//@Database(entities = {Note.class}, version = 1)
//public abstract class NoteDatabase extends RoomDatabase {
//
//    public abstract NoteDao noteDao();
//
//    private static NoteDatabase instance;
//
//    public static synchronized NoteDatabase getInstance(Context context) {
//        if (instance == null) {
//            instance = Room.databaseBuilder(
//                    context.getApplicationContext(),
//                    NoteDatabase.class,
//                    "notes_db"
//            ).allowMainThreadQueries().build();
//        }
//        return instance;
//    }
//}