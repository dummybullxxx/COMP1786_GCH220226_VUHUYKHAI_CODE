package com.example.appmhike.hike;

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
import com.example.appmhike.db.Hike;
import com.example.appmhike.R;

public class ListHikesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private HikeAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Hike> hikeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_hikes);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(ListHikesActivity.this, AddEditHikeActivity.class);
            startActivity(intent);
        });

        loadHikes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        hikeList = dbHelper.getAllHikes();
        adapter = new HikeAdapter(hikeList);
        recyclerView.setAdapter(adapter);
    }

    private class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.ViewHolder> {
        private List<Hike> hikes;

        public HikeAdapter(List<Hike> hikes) {
            this.hikes = hikes;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_hike, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Hike hike = hikes.get(position);
            holder.tvName.setText(hike.getName());
            holder.tvLocation.setText("Location: " + hike.getLocation());
            holder.tvDate.setText("Date: " + hike.getDate());
            holder.tvDifficulty.setText("Difficulty: " + hike.getDifficulty());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(ListHikesActivity.this, ViewHikeDetailsActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                startActivity(intent);
            });

            holder.btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(ListHikesActivity.this, AddEditHikeActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                startActivity(intent);
            });

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(ListHikesActivity.this)
                        .setTitle("Delete Hike")
                        .setMessage("Are you sure you want to delete this hike?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            dbHelper.deleteHike(hike.getId());
                            loadHikes();
                            android.widget.Toast.makeText(ListHikesActivity.this, "Hike deleted", android.widget.Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return hikes.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvLocation, tvDate, tvDifficulty;
            MaterialButton btnEdit, btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}



