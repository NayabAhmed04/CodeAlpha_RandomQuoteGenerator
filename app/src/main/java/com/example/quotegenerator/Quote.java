package com.example.quotegenerator;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Quote {

    @PrimaryKey(autoGenerate = true)
    int id;

    String text;
    String author;

    public Quote(String text, String author) {
        this.text = text;
        this.author = author;
    }
}
