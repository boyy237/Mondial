package com.MondiaL.fantasy_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SearchActivity — Recherche de films Fantasy via l'API TMDB.
 * Les appels réseau se font dans un thread background (Executors).
 */
public class SearchActivity extends AppCompatActivity implements SearchAdapter.OnSearchListener {

    private SearchAdapter adapter;
    private final List<Movie> resultats = new ArrayList<>();
    private String derniereRecherche = "";
    private TmdbApi tmdbApi;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // onCreate : initialise l'UI, récupère la clé API et charge les films populaires.
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        SharedPreferences prefs = getSharedPreferences("mondial_prefs", MODE_PRIVATE);
        tmdbApi = new TmdbApi(prefs.getString("api_key", ""));

        RecyclerView rv = findViewById(R.id.recyclerViewSearch);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchAdapter(resultats, this);
        rv.setAdapter(adapter);

        // Restaurer la dernière recherche après rotation d'écran
        if (savedInstanceState != null) {
            derniereRecherche = savedInstanceState.getString("derniere_recherche", "");
        }

        lancerRecherche(derniereRecherche.isEmpty() ? null : derniereRecherche);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume : l'activité est au premier plan. Rien de spécial ici.
    }

    @Override
    protected void onPause() {
        super.onPause();
        // onPause : l'activité perd le focus. L'executor continue en background.
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        // Sauvegarde la dernière recherche pour survie à la rotation d'écran
        out.putString("derniere_recherche", derniereRecherche);
    }

    @Override
    protected void onRestoreInstanceState(Bundle saved) {
        super.onRestoreInstanceState(saved);
        // Restaure la dernière recherche après rotation
        derniereRecherche = saved.getString("derniere_recherche", "");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        MenuItem item = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) item.getActionView();
        sv.setQueryHint("Rechercher un film Fantasy...");
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) {
                derniereRecherche = q;
                lancerRecherche(q);
                return true;
            }
            @Override public boolean onQueryTextChange(String s) { return false; }
        });
        if (!derniereRecherche.isEmpty()) {
            item.expandActionView();
            sv.setQuery(derniereRecherche, false);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void lancerRecherche(String query) {
        if (!estConnecte()) {
            Toast.makeText(this, "Pas de connexion Internet.", Toast.LENGTH_LONG).show();
            return;
        }
        executor.execute(() -> {
            List<Movie> res = (query == null || query.isEmpty())
                ? tmdbApi.filmsFantasyPopulaires()
                : tmdbApi.rechercherFilms(query);
            runOnUiThread(() -> {
                resultats.clear();
                resultats.addAll(res);
                adapter.notifyDataSetChanged();
                if (res.isEmpty())
                    Toast.makeText(this, "Aucun résultat.", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private boolean estConnecte() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    @Override
    public void onFilmClick(Movie movie) {
        Intent i = new Intent(this, DetailActivity.class);
        i.putExtra("tmdb_id",      movie.getTmdbId());
        i.putExtra("titre",        movie.getTitre());
        i.putExtra("synopsis",     movie.getSynopsis());
        i.putExtra("affiche_path", movie.getAffichePath());
        i.putExtra("note_tmdb",    movie.getNoteTmdb());
        i.putExtra("date_sortie",  movie.getDateSortie());
        startActivity(i);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
