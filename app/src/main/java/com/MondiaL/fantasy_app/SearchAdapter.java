package com.MondiaL.fantasy_app;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

/**
 * Adaptateur RecyclerView pour les résultats de recherche TMDB (SearchActivity).
 */
public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewHolder> {

    public interface OnSearchListener {
        void onFilmClick(Movie movie);
    }

    private final List<Movie> liste;
    private final OnSearchListener listener;

    public SearchAdapter(List<Movie> liste, OnSearchListener listener) {
        this.liste = liste;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_search_result, parent, false);
        return new SearchViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder h, int position) {
        Movie m = liste.get(position);
        h.tvTitre.setText(m.getTitre());
        h.tvNoteTmdb.setText(String.format("★ %.1f TMDB", m.getNoteTmdb()));
        h.tvDateSortie.setText(m.getDateSortie());

        Glide.with(h.itemView.getContext())
            .load(m.getAficheUrl())
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(h.imgAffiche);

        h.itemView.setOnClickListener(v -> listener.onFilmClick(m));
    }

    @Override
    public int getItemCount() { return liste.size(); }

    static class SearchViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAffiche;
        TextView tvTitre, tvNoteTmdb, tvDateSortie;

        SearchViewHolder(View v) {
            super(v);
            imgAffiche   = v.findViewById(R.id.imgAffiche);
            tvTitre      = v.findViewById(R.id.tvTitre);
            tvNoteTmdb   = v.findViewById(R.id.tvNoteTmdb);
            tvDateSortie = v.findViewById(R.id.tvDateSortie);
        }
    }
}
