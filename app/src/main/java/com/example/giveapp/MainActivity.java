package com.example.giveapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private InterstitialAd ad;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private View overlay;
    private EditText emailInput;
    private EditText passInput;
    private TextView errorTxt;
    private ProgressBar loading;

    private boolean loadingAd = false;
    private long lastAdTime = 0;
    private static final long AD_DELAY = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MobileAds.initialize(this);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setContentView(R.layout.activity_main);

        overlay = findViewById(R.id.loginOverlay);
        emailInput = findViewById(R.id.edtLoginEmail);
        passInput = findViewById(R.id.edtLoginPass);
        errorTxt = findViewById(R.id.txtLoginError);
        loading = findViewById(R.id.loginProgress);

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.btnRegister).setOnClickListener(v -> register());

        findViewById(R.id.main).setOnClickListener(v -> {
            if (auth.getCurrentUser() == null) {
                overlay.setVisibility(View.VISIBLE);
            } else {
                openWithAd();
            }
        });

        overlay.setVisibility(View.GONE);
    }

    private void login() {
        hideError();

        String email = emailInput.getText().toString().trim();
        String pass = passInput.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            showError("Completá email y contraseña");
            return;
        }

        loading.setVisibility(View.VISIBLE);

        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    loading.setVisibility(View.GONE);

                    if (!task.isSuccessful()) {
                        showError("Error al iniciar sesión");
                        return;
                    }

                    overlay.setVisibility(View.GONE);
                    openWithAd();
                });
    }

    private void register() {
        hideError();

        String email = emailInput.getText().toString().trim();
        String pass = passInput.getText().toString().trim();

        if (email.isEmpty()) {
            showError("Ingresá un email");
            return;
        }

        if (pass.length() < 6) {
            showError("La contraseña debe tener al menos 6 caracteres");
            return;
        }

        loading.setVisibility(View.VISIBLE);

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    loading.setVisibility(View.GONE);

                    if (!task.isSuccessful()) {
                        showError("No se pudo registrar");
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user != null) {
                        Map<String, Object> data = new HashMap<>();
                        data.put("email", user.getEmail());

                        db.collection("users")
                                .document(user.getUid())
                                .set(data);
                    }

                    overlay.setVisibility(View.GONE);
                    openWithAd();
                });
    }

    private void showError(String msg) {
        errorTxt.setText(msg);
        errorTxt.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorTxt.setVisibility(View.GONE);
    }

    private void openWithAd() {
        long now = SystemClock.elapsedRealtime();

        if (now - lastAdTime < AD_DELAY) {
            openSearch();
            return;
        }

        lastAdTime = now;

        if (loadingAd) {
            return;
        }

        loadingAd = true;

        AdRequest request = new AdRequest.Builder().build();

        InterstitialAd.load(
                this,
                AdIds.interstitial(),
                request,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd interstitialAd) {
                        loadingAd = false;
                        ad = interstitialAd;

                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                ad = null;
                                openSearch();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(com.google.android.gms.ads.AdError adError) {
                                ad = null;
                                openSearch();
                            }
                        });

                        ad.show(MainActivity.this);
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        loadingAd = false;
                        ad = null;
                        openSearch();
                    }
                }
        );
    }

    private void openSearch() {
        Intent intent = new Intent(MainActivity.this, SearchActivity.class);
        startActivity(intent);
        finish();
    }
}