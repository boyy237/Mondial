package com.MondiaL.fantasy_app;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import java.util.Calendar;
import java.util.List;

/**
 * DetailActivity — Détail d'un film TMDB + section personnelle.
 */
public class DetailActivity extends AppCompatActivity {

    private ImageView imgAffiche;
    private TextView tvTitre, tvSynopsis, tvNoteTmdb, tvDateSortie, tvDateVisionnage;
    private Spinner spinnerStatut;
    private RatingBar ratingBar;
    private EditText etAvis;
    private CheckBox checkFavori;
    private Switch switchNotifier;
    private RadioGroup radioGroupFormat;
    private Button btnAjouter;

    private Movie movieCourant;
    private String dateVisionnageChoisie = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // onCreate : reçoit les données du film via Intent et initialise tous les widgets.
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Récupérer les données depuis l'Intent
        int tmdbId        = getIntent().getIntExtra("tmdb_id", 0);
        String titre      = getIntent().getStringExtra("titre");
        String synopsis   = getIntent().getStringExtra("synopsis");
        String affiche    = getIntent().getStringExtra("affiche_path");
        double noteTmdb   = getIntent().getDoubleExtra("note_tmdb", 0);
        String dateSortie = getIntent().getStringExtra("date_sortie");

        movieCourant = new Movie(tmdbId, titre, synopsis, affiche, noteTmdb, dateSortie);

        // Lier les vues
        imgAffiche       = findViewById(R.id.imgAffiche);
        tvTitre          = findViewById(R.id.tvTitre);
        tvSynopsis       = findViewById(R.id.tvSynopsis);
        tvNoteTmdb       = findViewById(R.id.tvNoteTmdb);
        tvDateSortie     = findViewById(R.id.tvDateSortie);
        spinnerStatut    = findViewById(R.id.spinnerStatut);
        ratingBar        = findViewById(R.id.ratingBar);
        etAvis           = findViewById(R.id.etAvis);
        tvDateVisionnage = findViewById(R.id.tvDateVisionnage);
        checkFavori      = findViewById(R.id.checkFavori);
        switchNotifier   = findViewById(R.id.switchNotifier);
        radioGroupFormat = findViewById(R.id.radioGroupFormat);
        btnAjouter       = findViewById(R.id.btnAjouter);

        // Remplir les données TMDB
        tvTitre.setText(titre != null ? titre : "");
        tvSynopsis.setText((synopsis != null && !synopsis.isEmpty()) ? synopsis : "Synopsis non disponible.");
        tvNoteTmdb.setText(String.format("Note TMDB : %.1f / 10", noteTmdb));
        tvDateSortie.setText("Sortie : " + (dateSortie != null ? dateSortie : "Inconnue"));

        if (affiche != null && !affiche.isEmpty()) {
            Glide.with(this)
                .load("https://image.tmdb.org/t/p/w500" + affiche)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(imgAffiche);
        }

        // Spinner statut
        ArrayAdapter<String> sa = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, new String[]{"À voir", "En cours", "Vu"});
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatut.setAdapter(sa);

        // Pré-remplir si film déjà dans la collection
        List<Movie> col = FileHelper.lireCollection(this);
        for (Movie m : col) {
            if (m.getTmdbId() == tmdbId) {
                movieCourant = m;
                preRemplir(m);
                btnAjouter.setText("Mettre à jour");
                break;
            }
        }

        // DatePickerDialog
        tvDateVisionnage.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, mo, d) -> {
                dateVisionnageChoisie = d + "/" + (mo + 1) + "/" + y;
                tvDateVisionnage.setText("Date : " + dateVisionnageChoisie);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnAjouter.setOnClickListener(v -> sauvegarder());
    }

    private void preRemplir(Movie m) {
        String[] s = {"À voir", "En cours", "Vu"};
        for (int i = 0; i < s.length; i++) {
            if (s[i].equals(m.getStatut())) { spinnerStatut.setSelection(i); break; }
        }
        ratingBar.setRating(m.getNotePersonnelle());
        etAvis.setText(m.getAvisEcrit());
        checkFavori.setChecked(m.isEstFavori());
        switchNotifier.setChecked(m.isNotifierMoi());
        dateVisionnageChoisie = m.getDateVisionnage();
        if (!dateVisionnageChoisie.isEmpty())
            tvDateVisionnage.setText("Date : " + dateVisionnageChoisie);
        String fmt = m.getFormatVu();
        if ("Cinéma".equals(fmt))   radioGroupFormat.check(R.id.radioCinema);
        else if ("DVD".equals(fmt)) radioGroupFormat.check(R.id.radioDvd);
        else                        radioGroupFormat.check(R.id.radioStreaming);
    }

    private void sauvegarder() {
        movieCourant.setStatut((String) spinnerStatut.getSelectedItem());
        movieCourant.setNotePersonnelle(ratingBar.getRating());
        movieCourant.setAvisEcrit(etAvis.getText().toString().trim());
        movieCourant.setDateVisionnage(dateVisionnageChoisie);
        movieCourant.setEstFavori(checkFavori.isChecked());
        movieCourant.setNotifierMoi(switchNotifier.isChecked());
        int rid = radioGroupFormat.getCheckedRadioButtonId();
        if (rid == R.id.radioCinema)      movieCourant.setFormatVu("Cinéma");
        else if (rid == R.id.radioDvd)    movieCourant.setFormatVu("DVD");
        else                              movieCourant.setFormatVu("Streaming");
        movieCourant.setDateAjout(System.currentTimeMillis());
        FileHelper.ajouterOuMettreAJour(this, movieCourant);
        Toast.makeText(this, "\"" + movieCourant.getTitre() + "\" ajouté !", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // onPause : l'activité perd le focus. La sauvegarde se fait via le bouton.
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume : retour au premier plan. Rien de particulier ici.
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
