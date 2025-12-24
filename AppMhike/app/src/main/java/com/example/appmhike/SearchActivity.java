package com.example.appmhike;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

import com.example.appmhike.db.DatabaseHelper;
import com.example.appmhike.db.Hike;
import com.example.appmhike.hike.ViewHikeDetailsActivity;

public class SearchActivity extends AppCompatActivity {
    private TextInputEditText etSearch;
    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private HikeAdapter adapter;
    private List<Hike> allHikes;
    private List<Hike> filteredHikes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        dbHelper = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allHikes = dbHelper.getAllHikes();
        filteredHikes = new ArrayList<>();
        adapter = new HikeAdapter(filteredHikes);
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterHikes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data in case hikes were added/edited while away from this screen
        allHikes = dbHelper.getAllHikes();
        filterHikes(etSearch.getText() != null ? etSearch.getText().toString() : "");
    }

    private void filterHikes(String query) {
        filteredHikes.clear();
        if (query.isEmpty()) {
            adapter.notifyDataSetChanged();
            return;
        }

        query = query.toLowerCase().trim();
        for (Hike hike : allHikes) {
            if (hike.getName().toLowerCase().contains(query)
                    || hike.getLocation().toLowerCase().contains(query)) {
                filteredHikes.add(hike);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.ViewHolder> {
        private List<Hike> hikes;

        public HikeAdapter(List<Hike> hikes) {
            this.hikes = hikes;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_hike_search, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Hike hike = hikes.get(position);
            holder.tvName.setText(hike.getName());
            holder.tvLocation.setText("Location: " + hike.getLocation());
            holder.tvDate.setText("Date: " + hike.getDate());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(SearchActivity.this, ViewHikeDetailsActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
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

