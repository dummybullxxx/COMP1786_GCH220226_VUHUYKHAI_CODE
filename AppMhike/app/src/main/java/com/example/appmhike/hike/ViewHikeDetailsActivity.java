package com.example.appmhike.hike;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Hike;
import com.example.appmhike.observation.ViewObservationsActivity;
import com.example.appmhike.R;

public class ViewHikeDetailsActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private Hike hike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_hike_details);

        dbHelper = new DatabaseHelper(this);
        long hikeId = getIntent().getLongExtra("HIKE_ID", -1);

        if (hikeId != -1) {
            hike = dbHelper.getHike(hikeId);
            if (hike != null) {
                displayHikeDetails();
            }
        }

        MaterialButton btnEdit = findViewById(R.id.btnEdit);
        MaterialButton btnViewObservations = findViewById(R.id.btnViewObservations);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ViewHikeDetailsActivity.this, AddEditHikeActivity.class);
            intent.putExtra("HIKE_ID", hike.getId());
            startActivity(intent);
        });

        btnViewObservations.setOnClickListener(v -> {
            Intent intent = new Intent(ViewHikeDetailsActivity.this, ViewObservationsActivity.class);
            intent.putExtra("HIKE_ID", hike.getId());
            intent.putExtra("HIKE_NAME", hike.getName());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hike != null) {
            hike = dbHelper.getHike(hike.getId());
            displayHikeDetails();
        }
    }

    private void displayHikeDetails() {
        ((TextView) findViewById(R.id.tvName)).setText("Name: " + hike.getName());
        ((TextView) findViewById(R.id.tvLocation)).setText("Location: " + hike.getLocation());
        ((TextView) findViewById(R.id.tvDate)).setText("Date: " + hike.getDate());
        ((TextView) findViewById(R.id.tvParking)).setText("Parking: " + hike.getParkingAvailable());
        ((TextView) findViewById(R.id.tvLength)).setText("Length: " + hike.getLength());
        ((TextView) findViewById(R.id.tvDifficulty)).setText("Difficulty: " + hike.getDifficulty());
        ((TextView) findViewById(R.id.tvDescription)).setText("Description: " + (hike.getDescription() != null && !hike.getDescription().isEmpty() ? hike.getDescription() : "N/A"));
    }
}



