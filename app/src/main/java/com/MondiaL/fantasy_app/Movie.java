package com.MondiaL.fantasy_app;

/**
 * Modèle de données représentant un film.
 * Contient les données TMDB + les données personnelles de l'utilisateur.
 */
public class Movie {

    // Données TMDB
    private int tmdbId;
    private String titre;
    private String synopsis;
    private String affichePath;
    private double noteTmdb;
    private String dateSortie;

    // Données personnelles
    private String statut;
    private float notePersonnelle;
    private String avisEcrit;
    private String dateVisionnage;
    private boolean estFavori;
    private boolean notifierMoi;
    private String formatVu;
    private long dateAjout;

    public Movie() {}

    public Movie(int tmdbId, String titre, String synopsis,
                 String affichePath, double noteTmdb, String dateSortie) {
        this.tmdbId = tmdbId;
        this.titre = titre;
        this.synopsis = synopsis;
        this.affichePath = affichePath;
        this.noteTmdb = noteTmdb;
        this.dateSortie = dateSortie;
        this.statut = "À voir";
        this.notePersonnelle = 0f;
        this.avisEcrit = "";
        this.dateVisionnage = "";
        this.estFavori = false;
        this.notifierMoi = false;
        this.formatVu = "Streaming";
        this.dateAjout = System.currentTimeMillis();
    }

    // Getters
    public int getTmdbId()            { return tmdbId; }
    public String getTitre()          { return titre; }
    public String getSynopsis()       { return synopsis; }
    public String getAffichePath()    { return affichePath; }
    public double getNoteTmdb()       { return noteTmdb; }
    public String getDateSortie()     { return dateSortie; }
    public String getStatut()         { return statut; }
    public float getNotePersonnelle() { return notePersonnelle; }
    public String getAvisEcrit()      { return avisEcrit; }
    public String getDateVisionnage() { return dateVisionnage; }
    public boolean isEstFavori()      { return estFavori; }
    public boolean isNotifierMoi()    { return notifierMoi; }
    public String getFormatVu()       { return formatVu; }
    public long getDateAjout()        { return dateAjout; }

    // Setters
    public void setTmdbId(int v)            { this.tmdbId = v; }
    public void setTitre(String v)          { this.titre = v; }
    public void setSynopsis(String v)       { this.synopsis = v; }
    public void setAffichePath(String v)    { this.affichePath = v; }
    public void setNoteTmdb(double v)       { this.noteTmdb = v; }
    public void setDateSortie(String v)     { this.dateSortie = v; }
    public void setStatut(String v)         { this.statut = v; }
    public void setNotePersonnelle(float v) { this.notePersonnelle = v; }
    public void setAvisEcrit(String v)      { this.avisEcrit = v; }
    public void setDateVisionnage(String v) { this.dateVisionnage = v; }
    public void setEstFavori(boolean v)     { this.estFavori = v; }
    public void setNotifierMoi(boolean v)   { this.notifierMoi = v; }
    public void setFormatVu(String v)       { this.formatVu = v; }
    public void setDateAjout(long v)        { this.dateAjout = v; }

    /** Retourne l'URL complète de l'affiche TMDB */
    public String getAficheUrl() {
        if (affichePath == null || affichePath.isEmpty()) return "";
        return "https://image.tmdb.org/t/p/w500" + affichePath;
    }
}
