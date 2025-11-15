package com.example.quotegenerator;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuoteDao {

    @Insert
    void insertQuote(Quote quote);

    @Query("SELECT * FROM Quote ORDER BY id DESC LIMIT 1")
    Quote getLastQuote();
}
