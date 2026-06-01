package com.MondiaL.fantasy_app;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

/**
 * Adaptateur RecyclerView pour la collection personnelle (MainActivity).
 */
public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnMovieListener {
        void onMovieClick(Movie movie);
        void onModifierStatut(Movie movie);
        void onModifierNote(Movie movie);
        void onSupprimer(Movie movie);
    }

    private List<Movie> liste;
    private final OnMovieListener listener;

    public MovieAdapter(List<Movie> liste, OnMovieListener listener) {
        this.liste = liste;
        this.listener = listener;
    }

    public void mettreAJourListe(List<Movie> nouvelle) {
        this.liste = nouvelle;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_movie_card, parent, false);
        return new MovieViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder h, int position) {
        Movie m = liste.get(position);
        h.tvTitre.setText(m.getTitre());
        h.tvStatut.setText(m.getStatut());
        h.tvNote.setText(String.format("★ %.1f", m.getNotePersonnelle()));
        h.ratingBar.setRating(m.getNotePersonnelle());
        h.tvFavori.setVisibility(m.isEstFavori() ? View.VISIBLE : View.GONE);

        Glide.with(h.itemView.getContext())
            .load(m.getAficheUrl())
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(h.imgAffiche);

        h.itemView.setOnClickListener(v -> listener.onMovieClick(m));

        // Menu contextuel (appui long)
        h.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            menu.setHeaderTitle(m.getTitre());
            menu.add(0, 1, 0, "Modifier le statut")
                .setOnMenuItemClickListener(item -> { listener.onModifierStatut(m); return true; });
            menu.add(0, 2, 1, "Modifier la note")
                .setOnMenuItemClickListener(item -> { listener.onModifierNote(m); return true; });
            menu.add(0, 3, 2, "Supprimer")
                .setOnMenuItemClickListener(item -> { listener.onSupprimer(m); return true; });
        });
    }

    @Override
    public int getItemCount() { return liste.size(); }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAffiche;
        TextView tvTitre, tvStatut, tvNote, tvFavori;
        RatingBar ratingBar;

        MovieViewHolder(View v) {
            super(v);
            imgAffiche = v.findViewById(R.id.imgAffiche);
            tvTitre    = v.findViewById(R.id.tvTitre);
            tvStatut   = v.findViewById(R.id.tvStatut);
            tvNote     = v.findViewById(R.id.tvNote);
            tvFavori   = v.findViewById(R.id.tvFavori);
            ratingBar  = v.findViewById(R.id.ratingBar);
        }
    }
}
