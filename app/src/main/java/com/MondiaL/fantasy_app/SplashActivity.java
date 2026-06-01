package com.MondiaL.fantasy_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity — Premier écran affiché au lancement.
 * Affiche le logo Fantasy 3 secondes puis redirige vers MainActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int DUREE_SPLASH = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // onCreate : point d'entrée, on initialise les SharedPreferences et lance le timer.
        setContentView(R.layout.activity_splash);

        // Initialiser la clé API au premier lancement
        SharedPreferences prefs = getSharedPreferences("mondial_prefs", MODE_PRIVATE);
        if (!prefs.contains("api_key")) {
            prefs.edit()
                .putString("api_key",BuildConfig.TMDB_API_KEY)
                .putString("nom_utilisateur", "")
                .putString("thematique", "Fantasy")
                .putBoolean("mode_sombre", true)
                .apply();
        }

        // Redirection automatique après DUREE_SPLASH
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, DUREE_SPLASH);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // onPause : l'activité perd le focus. Rien à sauvegarder ici.
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume : retour au premier plan. Rien de spécial pour le splash.
    }
}
