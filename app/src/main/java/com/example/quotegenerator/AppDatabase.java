package com.example.quotegenerator;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Quote.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract QuoteDao quoteDao();
}
