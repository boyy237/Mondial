package com.MondiaL.fantasy_app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * SettingsActivity — Paramètres utilisateur sauvegardés via SharedPreferences.
 */
public class SettingsActivity extends AppCompatActivity {

    private EditText etNom;
    private Spinner spinnerThematique;
    private Switch switchModeSombre;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // onCreate : charge les préférences sauvegardées et remplit les widgets.
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Paramètres");
        }

        prefs = getSharedPreferences("mondial_prefs", MODE_PRIVATE);

        etNom            = findViewById(R.id.etNom);
        spinnerThematique= findViewById(R.id.spinnerThematique);
        switchModeSombre = findViewById(R.id.switchModeSombre);
        Button btnSave   = findViewById(R.id.btnSauvegarder);

        // Remplir le Spinner
        String[] themes = {"Fantasy"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, themes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerThematique.setAdapter(adapter);

        // Charger les valeurs sauvegardées
        etNom.setText(prefs.getString("nom_utilisateur", ""));
        switchModeSombre.setChecked(prefs.getBoolean("mode_sombre", false));
        String t = prefs.getString("thematique", "Fantasy");
        for (int i = 0; i < themes.length; i++) {
            if (themes[i].equals(t)) { spinnerThematique.setSelection(i); break; }
        }

        btnSave.setOnClickListener(v -> sauvegarder());
    }

    private void sauvegarder() {
        prefs.edit()
            .putString("nom_utilisateur", etNom.getText().toString().trim())
            .putString("thematique", spinnerThematique.getSelectedItem().toString())
            .putBoolean("mode_sombre", switchModeSombre.isChecked())
            .apply();
        Toast.makeText(this, "Paramètres sauvegardés !", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // onPause : l'utilisateur quitte l'écran. Prefs sauvegardées au clic du bouton.
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume : retour au premier plan. Rien à recharger.
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
