package com.example.aplicatieexercitiuseminar4;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {BMW.class}, version = 1, exportSchema = false)
public abstract class BmwDatabase extends RoomDatabase {

    private static final String DB_NAME = "bmw_db";
    private static BmwDatabase instance;

    public abstract BmwDao bmwDao();

    public static synchronized BmwDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    BmwDatabase.class, DB_NAME).build();
        }
        return instance;
    }
}
