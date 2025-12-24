package com.example.appmhike;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.hike.AddEditHikeActivity;
import com.example.appmhike.hike.ListHikesActivity;
import com.example.appmhike.observation.SelectHikeForObservationActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton btnAddHike = findViewById(R.id.btnAddHike);
        MaterialButton btnViewHikes = findViewById(R.id.btnViewHikes);
        MaterialButton btnAddObservation = findViewById(R.id.btnAddObservation);
        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        MaterialButton btnResetDatabase = findViewById(R.id.btnResetDatabase);

        btnAddHike.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditHikeActivity.class);
            startActivity(intent);
        });

        btnViewHikes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListHikesActivity.class);
            startActivity(intent);
        });

        btnAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SelectHikeForObservationActivity.class);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        btnResetDatabase.setOnClickListener(v -> {
            DatabaseHelper dbHelper = new DatabaseHelper(MainActivity.this);
            dbHelper.getWritableDatabase();
            dbHelper.deleteAllHikes();
            android.widget.Toast.makeText(MainActivity.this, "Database reset successfully", android.widget.Toast.LENGTH_SHORT).show();
        });
    }
}

