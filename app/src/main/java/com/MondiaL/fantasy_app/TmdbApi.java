package com.MondiaL.fantasy_app;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Appels HTTP vers l'API TMDB avec HttpURLConnection natif.
 * DOIT être appelée depuis un thread background (Executors).
 */
public class TmdbApi {

    private static final String TAG = "TmdbApi";
    private static final String BASE = "https://api.themoviedb.org/3";
    private final String apiKey;

    public TmdbApi(String apiKey) {
        this.apiKey = apiKey;
    }

    /** Recherche films par titre (filtrés Fantasy genre 14) */
    public List<Movie> rechercherFilms(String query) {
        List<Movie> res = new ArrayList<>();
        try {
            String url = BASE + "/search/movie?api_key=" + apiKey
                    + "&query=" + URLEncoder.encode(query, "UTF-8")
                    + "&language=fr-FR";
            String json = get(url);
            if (json == null) return res;
            JSONArray arr = new JSONObject(json).getJSONArray("results");
            for (int i = 0; i < arr.length(); i++) res.add(parse(arr.getJSONObject(i)));
        } catch (Exception e) { Log.e(TAG, "rechercherFilms : " + e.getMessage()); }
        return res;
    }

    /** Films Fantasy populaires (genre 14) */
    public List<Movie> filmsFantasyPopulaires() {
        List<Movie> res = new ArrayList<>();
        try {
            String url = BASE + "/discover/movie?api_key=" + apiKey
                    + "&with_genres=14&language=fr-FR&sort_by=popularity.desc";
            String json = get(url);
            if (json == null) return res;
            JSONArray arr = new JSONObject(json).getJSONArray("results");
            for (int i = 0; i < arr.length(); i++) res.add(parse(arr.getJSONObject(i)));
        } catch (Exception e) { Log.e(TAG, "filmsPopulaires : " + e.getMessage()); }
        return res;
    }

    /** Requête GET HTTP — retourne le corps ou null si erreur */
    private String get(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) sb.append(l);
            r.close();
            return sb.toString();
        } catch (IOException e) {
            Log.e(TAG, "Erreur réseau : " + e.getMessage());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private Movie parse(JSONObject o) throws JSONException {
        return new Movie(
            o.optInt("id"),
            o.optString("title", "Titre inconnu"),
            o.optString("overview", ""),
            o.optString("poster_path", ""),
            o.optDouble("vote_average", 0),
            o.optString("release_date", "")
        );
    }
}
