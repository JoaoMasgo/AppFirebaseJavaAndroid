package com.example.giveapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.giveapp.adapters.ConcertCardAdapter;
import com.example.giveapp.models.ConcertCard;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private EditText searchInput;

    private ConcertCardAdapter adapter;
    private List<ConcertCard> allConcerts = new ArrayList<>();

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        recycler = findViewById(R.id.recyclerConcerts);
        searchInput = findViewById(R.id.searchInput);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ConcertCardAdapter(new ArrayList<>());
        recycler.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadConcerts();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
        });
    }

    private void loadConcerts() {
        db.collection("concert").get().addOnSuccessListener(snap -> {
            allConcerts.clear();

            for (var d : snap.getDocuments()) {
                ConcertCard c = new ConcertCard(
                        d.getId(),
                        d.getString("artist"),
                        d.getString("country"),
                        d.getString("status"),
                        0,
                        d.getLong("goal") != null ? d.getLong("goal").intValue() : 0,
                        d.getString("image")
                );
                allConcerts.add(c);
            }

            adapter.updateList(allConcerts);
        });
    }

    private void filter(String text) {
        List<ConcertCard> list = new ArrayList<>();

        for (ConcertCard c : allConcerts) {
            if ((c.getArtist() != null && c.getArtist().toLowerCase().contains(text.toLowerCase())) ||
                    (c.getCountry() != null && c.getCountry().toLowerCase().contains(text.toLowerCase()))) {
                list.add(c);
            }
        }

        adapter.updateList(list);
    }
}