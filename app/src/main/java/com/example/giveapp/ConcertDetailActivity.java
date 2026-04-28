package com.example.giveapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ConcertDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CONCERT_ID = "concertId";

    private ImageView img;
    private TextView artistTxt, countryTxt, chancesTxt;
    private Button btnJoin;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String concertId;
    private int myChances = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_concert_detail);

        img = findViewById(R.id.detailImage);
        artistTxt = findViewById(R.id.detailArtist);
        countryTxt = findViewById(R.id.detailCountry);
        chancesTxt = findViewById(R.id.detailChances);
        btnJoin = findViewById(R.id.btnParticipate);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        concertId = getIntent().getStringExtra(EXTRA_CONCERT_ID);

        if (concertId == null) {
            finish();
            return;
        }

        loadData();

        btnJoin.setOnClickListener(v -> join());
    }

    private void loadData() {
        db.collection("concert").document(concertId).get().addOnSuccessListener(doc -> {

            artistTxt.setText(doc.getString("artist"));
            countryTxt.setText(doc.getString("country"));

            String image = doc.getString("image");
            Glide.with(this).load(image).into(img);
        });

        String uid = auth.getCurrentUser().getUid();

        db.collection("participate")
                .document(uid + "_" + concertId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists()) {
                        Long c = doc.getLong("chances");
                        myChances = c != null ? c.intValue() : 0;
                    }

                    chancesTxt.setText("Tus chances: " + myChances);
                });
    }

    private void join() {
        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("userId", uid);
        data.put("concertId", concertId);
        data.put("chances", 1);

        db.collection("participate")
                .document(uid + "_" + concertId)
                .set(data)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Participando", Toast.LENGTH_SHORT).show();
                    myChances = 1;
                    chancesTxt.setText("Tus chances: 1");
                    btnJoin.setEnabled(false);
                });
    }
}