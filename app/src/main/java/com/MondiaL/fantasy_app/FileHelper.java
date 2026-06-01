package com.MondiaL.fantasy_app;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitaire de persistance locale.
 * Lit et écrit la collection dans collection.json (stockage interne privé).
 */
public class FileHelper {

    private static final String FICHIER = "collection.json";
    private static final String TAG = "FileHelper";

    /** Lit la collection depuis le fichier interne. */
    public static List<Movie> lireCollection(Context context) {
        List<Movie> liste = new ArrayList<>();
        try {
            FileInputStream fis = context.openFileInput(FICHIER);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String ligne;
            while ((ligne = reader.readLine()) != null) sb.append(ligne);
            fis.close();

            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                liste.add(jsonVersMovie(array.getJSONObject(i)));
            }
        } catch (FileNotFoundException e) {
            Log.d(TAG, "Première utilisation : collection.json introuvable.");
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Erreur lecture : " + e.getMessage());
        }
        return liste;
    }

    /** Écrit toute la collection dans collection.json. */
    public static void ecrireCollection(Context context, List<Movie> liste) {
        try {
            JSONArray array = new JSONArray();
            for (Movie m : liste) array.put(movieVersJson(m));
            FileOutputStream fos = context.openFileOutput(FICHIER, Context.MODE_PRIVATE);
            fos.write(array.toString().getBytes());
            fos.close();
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Erreur écriture : " + e.getMessage());
        }
    }

    /** Ajoute ou met à jour un film dans la collection. */
    public static void ajouterOuMettreAJour(Context context, Movie nouveau) {
        List<Movie> liste = lireCollection(context);
        boolean trouve = false;
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).getTmdbId() == nouveau.getTmdbId()) {
                liste.set(i, nouveau);
                trouve = true;
                break;
            }
        }
        if (!trouve) liste.add(nouveau);
        ecrireCollection(context, liste);
    }

    /** Supprime un film par son ID TMDB. */
    public static void supprimer(Context context, int tmdbId) {
        List<Movie> liste = lireCollection(context);
        liste.removeIf(m -> m.getTmdbId() == tmdbId);
        ecrireCollection(context, liste);
    }

    private static JSONObject movieVersJson(Movie m) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("tmdbId", m.getTmdbId());
        o.put("titre", m.getTitre());
        o.put("synopsis", m.getSynopsis());
        o.put("affichePath", m.getAffichePath());
        o.put("noteTmdb", m.getNoteTmdb());
        o.put("dateSortie", m.getDateSortie());
        o.put("statut", m.getStatut());
        o.put("notePersonnelle", m.getNotePersonnelle());
        o.put("avisEcrit", m.getAvisEcrit());
        o.put("dateVisionnage", m.getDateVisionnage());
        o.put("estFavori", m.isEstFavori());
        o.put("notifierMoi", m.isNotifierMoi());
        o.put("formatVu", m.getFormatVu());
        o.put("dateAjout", m.getDateAjout());
        return o;
    }

    private static Movie jsonVersMovie(JSONObject o) throws JSONException {
        Movie m = new Movie();
        m.setTmdbId(o.optInt("tmdbId"));
        m.setTitre(o.optString("titre"));
        m.setSynopsis(o.optString("synopsis"));
        m.setAffichePath(o.optString("affichePath"));
        m.setNoteTmdb(o.optDouble("noteTmdb", 0));
        m.setDateSortie(o.optString("dateSortie"));
        m.setStatut(o.optString("statut", "À voir"));
        m.setNotePersonnelle((float) o.optDouble("notePersonnelle", 0));
        m.setAvisEcrit(o.optString("avisEcrit"));
        m.setDateVisionnage(o.optString("dateVisionnage"));
        m.setEstFavori(o.optBoolean("estFavori", false));
        m.setNotifierMoi(o.optBoolean("notifierMoi", false));
        m.setFormatVu(o.optString("formatVu", "Streaming"));
        m.setDateAjout(o.optLong("dateAjout", 0));
        return m;
    }
}
