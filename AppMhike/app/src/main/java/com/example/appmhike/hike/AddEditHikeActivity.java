package com.example.appmhike.hike;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Hike;
import com.example.appmhike.R;

public class AddEditHikeActivity extends AppCompatActivity {
    private TextInputEditText etName, etLocation, etDate, etLength, etDescription;
    private Spinner spinnerParking, spinnerDifficulty;
    private MaterialButton btnSave, btnConfirm;
    private DatabaseHelper dbHelper;
    private Hike hike;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_hike);

        dbHelper = new DatabaseHelper(this);
        initializeViews();
        setupSpinners();

        // Check if we're editing an existing hike
        long hikeId = getIntent().getLongExtra("HIKE_ID", -1);
        if (hikeId != -1) {
            isEditMode = true;
            hike = dbHelper.getHike(hikeId);
            if (hike != null) {
                populateFields();
            }
        }

        btnSave.setOnClickListener(v -> validateAndShowConfirmation());
        btnConfirm.setOnClickListener(v -> saveHike());
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        spinnerParking = findViewById(R.id.spinnerParking);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnSave = findViewById(R.id.btnSave);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Set date picker
        etDate.setOnClickListener(v -> {
            android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String dateStr = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                        etDate.setText(dateStr);
                    },
                    java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                    java.util.Calendar.getInstance().get(java.util.Calendar.MONTH),
                    java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
    }

    private void setupSpinners() {
        // Parking spinner
        ArrayAdapter<String> parkingAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Yes", "No"});
        parkingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerParking.setAdapter(parkingAdapter);

        // Difficulty spinner
        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Easy", "Moderate", "Hard", "Very Hard"});
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(difficultyAdapter);
    }

    private void populateFields() {
        etName.setText(hike.getName());
        etLocation.setText(hike.getLocation());
        etDate.setText(hike.getDate());
        etLength.setText(hike.getLength());
        etDescription.setText(hike.getDescription());

        // Set spinner values
        if (hike.getParkingAvailable() != null) {
            int parkingPosition = hike.getParkingAvailable().equals("Yes") ? 0 : 1;
            spinnerParking.setSelection(parkingPosition);
        }

        String[] difficulties = {"Easy", "Moderate", "Hard", "Very Hard"};
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equals(hike.getDifficulty())) {
                spinnerDifficulty.setSelection(i);
                break;
            }
        }
    }

    private void validateAndShowConfirmation() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String length = etLength.getText().toString().trim();

        // Validate required fields
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (location.isEmpty()) {
            etLocation.setError("Location is required");
            return;
        }
        if (date.isEmpty()) {
            etDate.setError("Date is required");
            return;
        }
        if (length.isEmpty()) {
            etLength.setError("Length is required");
            return;
        }

        // Show confirmation view
        findViewById(R.id.inputForm).setVisibility(android.view.View.GONE);
        findViewById(R.id.confirmationView).setVisibility(android.view.View.VISIBLE);

        // Populate confirmation fields
        ((android.widget.TextView) findViewById(R.id.tvConfirmName)).setText("Name: " + name);
        ((android.widget.TextView) findViewById(R.id.tvConfirmLocation)).setText("Location: " + location);
        ((android.widget.TextView) findViewById(R.id.tvConfirmDate)).setText("Date: " + date);
        ((android.widget.TextView) findViewById(R.id.tvConfirmParking)).setText("Parking: " + spinnerParking.getSelectedItem().toString());
        ((android.widget.TextView) findViewById(R.id.tvConfirmLength)).setText("Length: " + length);
        ((android.widget.TextView) findViewById(R.id.tvConfirmDifficulty)).setText("Difficulty: " + spinnerDifficulty.getSelectedItem().toString());
        ((android.widget.TextView) findViewById(R.id.tvConfirmDescription)).setText("Description: " + (etDescription.getText().toString().trim().isEmpty() ? "N/A" : etDescription.getText().toString().trim()));

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            findViewById(R.id.inputForm).setVisibility(android.view.View.VISIBLE);
            findViewById(R.id.confirmationView).setVisibility(android.view.View.GONE);
        });
    }

    private void saveHike() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String parking = spinnerParking.getSelectedItem().toString();
        String length = etLength.getText().toString().trim();
        String difficulty = spinnerDifficulty.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();

        if (isEditMode && hike != null) {
            hike.setName(name);
            hike.setLocation(location);
            hike.setDate(date);
            hike.setParkingAvailable(parking);
            hike.setLength(length);
            hike.setDifficulty(difficulty);
            hike.setDescription(description);
            dbHelper.updateHike(hike);
            Toast.makeText(this, "Hike updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Hike newHike = new Hike(name, location, date, parking, length, difficulty, description);
            dbHelper.addHike(newHike);
            Toast.makeText(this, "Hike added successfully", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}



