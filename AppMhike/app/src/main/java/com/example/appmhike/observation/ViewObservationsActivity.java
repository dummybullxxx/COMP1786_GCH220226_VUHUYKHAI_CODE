package com.example.appmhike.observation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Observation;
import com.example.appmhike.R;

public class ViewObservationsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ObservationAdapter adapter;
    private DatabaseHelper dbHelper;
    private long hikeId;
    private String hikeName;
    private List<Observation> observationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_observations);

        dbHelper = new DatabaseHelper(this);
        hikeId = getIntent().getLongExtra("HIKE_ID", -1);
        hikeName = getIntent().getStringExtra("HIKE_NAME");

        if (hikeName != null) {
            setTitle("Observations - " + hikeName);
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(ViewObservationsActivity.this, AddEditObservationActivity.class);
            intent.putExtra("HIKE_ID", hikeId);
            intent.putExtra("HIKE_NAME", hikeName);
            startActivity(intent);
        });

        loadObservations();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservations();
    }

    private void loadObservations() {
        observationList = dbHelper.getObservationsForHike(hikeId);
        adapter = new ObservationAdapter(observationList);
        recyclerView.setAdapter(adapter);

        TextView tvNoObservations = findViewById(R.id.tvNoObservations);
        if (observationList.isEmpty()) {
            tvNoObservations.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoObservations.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ViewHolder> {
        private List<Observation> observations;

        public ObservationAdapter(List<Observation> observations) {
            this.observations = observations;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_observation, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Observation obs = observations.get(position);
            holder.tvObservation.setText(obs.getObservation());
            holder.tvTime.setText("Time: " + obs.getTime());
            holder.tvComments.setText("Comments: " + (obs.getAdditionalComments() != null && !obs.getAdditionalComments().isEmpty() ? obs.getAdditionalComments() : "N/A"));

            holder.btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(ViewObservationsActivity.this, AddEditObservationActivity.class);
                intent.putExtra("OBSERVATION_ID", obs.getId());
                intent.putExtra("HIKE_ID", hikeId);
                intent.putExtra("HIKE_NAME", hikeName);
                startActivity(intent);
            });

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(ViewObservationsActivity.this)
                        .setTitle("Delete Observation")
                        .setMessage("Are you sure you want to delete this observation?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            dbHelper.deleteObservation(obs.getId());
                            loadObservations();
                            android.widget.Toast.makeText(ViewObservationsActivity.this, "Observation deleted", android.widget.Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return observations.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvObservation, tvTime, tvComments;
            MaterialButton btnEdit, btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                tvObservation = itemView.findViewById(R.id.tvObservation);
                tvTime = itemView.findViewById(R.id.tvTime);
                tvComments = itemView.findViewById(R.id.tvComments);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}



