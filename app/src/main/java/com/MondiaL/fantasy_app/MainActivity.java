package com.MondiaL.fantasy_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

/**
 * MainActivity — Collection personnelle de films Fantasy.
 */
public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieListener {

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> collection;

    // Launcher pour rafraîchir la liste au retour de SearchActivity ou DetailActivity
    private final ActivityResultLauncher<Intent> launcher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
            result -> chargerCollection());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // onCreate : initialise l'UI, le RecyclerView et charge la collection locale.
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recyclerViewCollection);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        chargerCollection();

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> launcher.launch(new Intent(this, SearchActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume : l'activité reprend le premier plan.
        // On recharge la collection au cas où un film aurait été ajouté/modifié.
        chargerCollection();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // onPause : l'activité perd le focus.
        // La collection est déjà persistée dans collection.json.
    }

    private void chargerCollection() {
        collection = FileHelper.lireCollection(this);
        if (adapter == null) {
            adapter = new MovieAdapter(collection, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.mettreAJourListe(collection);
        }
        if (collection.isEmpty()) {
            Toast.makeText(this, "Collection vide. Recherche des films Fantasy !", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_parametres) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_recherche) {
            launcher.launch(new Intent(this, SearchActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // --- Callbacks adaptateur ---

    @Override
    public void onMovieClick(Movie movie) {
        Intent i = new Intent(this, DetailActivity.class);
        i.putExtra("tmdb_id",      movie.getTmdbId());
        i.putExtra("titre",        movie.getTitre());
        i.putExtra("synopsis",     movie.getSynopsis());
        i.putExtra("affiche_path", movie.getAffichePath());
        i.putExtra("note_tmdb",    movie.getNoteTmdb());
        i.putExtra("date_sortie",  movie.getDateSortie());
        launcher.launch(i);
    }

    @Override
    public void onModifierStatut(Movie movie) {
        String[] statuts = {"À voir", "En cours", "Vu"};
        new AlertDialog.Builder(this)
            .setTitle("Modifier le statut")
            .setItems(statuts, (d, w) -> {
                movie.setStatut(statuts[w]);
                FileHelper.ajouterOuMettreAJour(this, movie);
                chargerCollection();
                Toast.makeText(this, "Statut : " + statuts[w], Toast.LENGTH_SHORT).show();
            }).show();
    }

    @Override
    public void onModifierNote(Movie movie) {
        String[] notes = {"★ 1", "★★ 2", "★★★ 3", "★★★★ 4", "★★★★★ 5"};
        new AlertDialog.Builder(this)
            .setTitle("Note pour " + movie.getTitre())
            .setItems(notes, (d, w) -> {
                movie.setNotePersonnelle(w + 1f);
                FileHelper.ajouterOuMettreAJour(this, movie);
                chargerCollection();
                Toast.makeText(this, "Note mise à jour !", Toast.LENGTH_SHORT).show();
            }).show();
    }

    @Override
    public void onSupprimer(Movie movie) {
        new AlertDialog.Builder(this)
            .setTitle("Supprimer")
            .setMessage("Supprimer \"" + movie.getTitre() + "\" de ta collection ?")
            .setPositiveButton("Supprimer", (d, w) -> {
                FileHelper.supprimer(this, movie.getTmdbId());
                chargerCollection();
                Toast.makeText(this, movie.getTitre() + " supprimé.", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Annuler", null)
            .show();
    }
}
