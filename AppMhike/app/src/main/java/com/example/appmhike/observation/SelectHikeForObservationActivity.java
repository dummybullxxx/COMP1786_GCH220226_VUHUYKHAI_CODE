package com.example.appmhike.observation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Hike;
import com.example.appmhike.R;

public class SelectHikeForObservationActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private List<Hike> hikeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_hike);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHikes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        hikeList = dbHelper.getAllHikes();
        HikeSelectionAdapter adapter = new HikeSelectionAdapter(hikeList);
        recyclerView.setAdapter(adapter);
    }

    private class HikeSelectionAdapter extends RecyclerView.Adapter<HikeSelectionAdapter.ViewHolder> {
        private List<Hike> hikes;

        public HikeSelectionAdapter(List<Hike> hikes) {
            this.hikes = hikes;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_hike_selection, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Hike hike = hikes.get(position);
            holder.tvName.setText(hike.getName());
            holder.tvLocation.setText("Location: " + hike.getLocation());
            holder.tvDate.setText("Date: " + hike.getDate());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(SelectHikeForObservationActivity.this, AddEditObservationActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                intent.putExtra("HIKE_NAME", hike.getName());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return hikes.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvLocation, tvDate;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvLocation = itemView.findViewById(R.id.tvLocation);
                tvDate = itemView.findViewById(R.id.tvDate);
            }
        }
    }
}



