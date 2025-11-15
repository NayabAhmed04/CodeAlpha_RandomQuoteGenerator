package com.example.quotegenerator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    TextView tvQuote, tvAuthor;
    Button btnNewQuote, btnShare, btnFavorite;
    ProgressBar progressBar;

    AppDatabase db;
    String currentQuote = "";
    String currentAuthor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvQuote = findViewById(R.id.tvQuote);
        tvAuthor = findViewById(R.id.tvAuthor);
        btnNewQuote = findViewById(R.id.btnNewQuote);
        btnShare = findViewById(R.id.btnShare);
        btnFavorite = findViewById(R.id.btnFavorite);
        progressBar = findViewById(R.id.progressBar);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "quotes_db").allowMainThreadQueries().build();

        // Load last quote if offline
        loadOfflineQuote();

        getQuoteFromAPI();

        btnNewQuote.setOnClickListener(v -> {
            animateButton(v);
            getQuoteFromAPI();
        });

        btnShare.setOnClickListener(v -> {
            animateButton(v);
            shareQuote();
        });

        btnFavorite.setOnClickListener(v -> {
            animateButton(v);
            saveQuoteToDB();
        });
    }

    private void animateButton(android.view.View v) {
        AlphaAnimation animation = new AlphaAnimation(0.3f, 1f);
        animation.setDuration(150);
        v.startAnimation(animation);
    }

    private void getQuoteFromAPI() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        tvQuote.setText("Loading quote...");
        tvAuthor.setText("");

        new Thread(() -> {
            try {
                URL url = new URL("https://api.quotable.io/random");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestMethod("GET");

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) throw new Exception("HTTP Error " + responseCode);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                currentQuote = json.getString("content");
                currentAuthor = json.getString("author");

                runOnUiThread(() -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    tvQuote.setText("\"" + currentQuote + "\"");
                    tvAuthor.setText("- " + currentAuthor);
                    fadeAnimation();
                    saveQuoteToDB();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressBar.setVisibility(android.view.View.GONE);

                    // Dummy fallback quotes
                    String[][] fallbackQuotes = {
                            {"Life is what happens when you're busy making other plans.", "John Lennon"},
                            {"The purpose of our lives is to be happy.", "Dalai Lama"},
                            {"Get busy living or get busy dying.", "Stephen King"}
                    };

                    int index = (int)(Math.random() * fallbackQuotes.length);
                    currentQuote = fallbackQuotes[index][0];
                    currentAuthor = fallbackQuotes[index][1];

                    tvQuote.setText("\"" + currentQuote + "\"");
                    tvAuthor.setText("- " + currentAuthor);

                    fadeAnimation();
                });
            }
        }).start();
    }


    private void fadeAnimation() {
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(600);
        tvQuote.startAnimation(fade);
        tvAuthor.startAnimation(fade);
    }

    private void shareQuote() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, currentQuote + "\n\n- " + currentAuthor);
        startActivity(Intent.createChooser(intent, "Share Quote"));
    }

    private void saveQuoteToDB() {
        db.quoteDao().insertQuote(new Quote(currentQuote, currentAuthor));
    }

    private void loadOfflineQuote() {
        Quote last = db.quoteDao().getLastQuote();
        if (last != null) {
            tvQuote.setText("\"" + last.text + "\"");
            tvAuthor.setText("- " + last.author);
        }
    }
}
