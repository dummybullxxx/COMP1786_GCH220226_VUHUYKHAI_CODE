package com.example.appmhike.observation;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Observation;
import com.example.appmhike.R;

public class AddEditObservationActivity extends AppCompatActivity {
    private TextInputEditText etObservation, etTime, etComments;
    private MaterialButton btnSave;
    private DatabaseHelper dbHelper;
    private long hikeId;
    private String hikeName;
    private Observation observation;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_observation);

        dbHelper = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra("HIKE_ID", -1);
        hikeName = getIntent().getStringExtra("HIKE_NAME");

        // Check if we're editing an existing observation
        long observationId = getIntent().getLongExtra("OBSERVATION_ID", -1);
        if (observationId != -1) {
            isEditMode = true;
            observation = dbHelper.getObservation(observationId);
        }

        initializeViews();
        setupTimeField();

        if (hikeName != null) {
            setTitle("Add Observation - " + hikeName);
        }

        btnSave.setOnClickListener(v -> saveObservation());
    }

    private void initializeViews() {
        etObservation = findViewById(R.id.etObservation);
        etTime = findViewById(R.id.etTime);
        etComments = findViewById(R.id.etComments);
        btnSave = findViewById(R.id.btnSave);

        if (isEditMode && observation != null) {
            etObservation.setText(observation.getObservation());
            etTime.setText(observation.getTime());
            etComments.setText(observation.getAdditionalComments());
        }
    }

    private void setupTimeField() {
        if (!isEditMode) {
            // Set default to current date and time
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            etTime.setText(sdf.format(new Date()));
        }

        etTime.setOnClickListener(v -> {
            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        android.app.TimePickerDialog timePickerDialog = new android.app.TimePickerDialog(
                                this,
                                (timeView, hourOfDay, minute) -> {
                                    String dateTimeStr = String.format("%02d/%02d/%04d %02d:%02d", dayOfMonth, month + 1, year, hourOfDay, minute);
                                    etTime.setText(dateTimeStr);
                                },
                                java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
                                java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE),
                                true
                        );
                        timePickerDialog.show();
                    },
                    java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                    java.util.Calendar.getInstance().get(java.util.Calendar.MONTH),
                    java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
    }

    private void saveObservation() {
        String observationText = etObservation.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String comments = etComments.getText().toString().trim();

        // Validate required fields
        if (observationText.isEmpty()) {
            etObservation.setError("Observation is required");
            return;
        }
        if (time.isEmpty()) {
            etTime.setError("Time is required");
            return;
        }

        if (isEditMode && observation != null) {
            observation.setObservation(observationText);
            observation.setTime(time);
            observation.setAdditionalComments(comments);
            dbHelper.updateObservation(observation);
            Toast.makeText(this, "Observation updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Observation newObservation = new Observation(hikeId, observationText, time, comments);
            dbHelper.addObservation(newObservation);
            Toast.makeText(this, "Observation added successfully", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}



