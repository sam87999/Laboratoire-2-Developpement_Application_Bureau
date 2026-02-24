package com.mongroupe.tracker.model;

public class Contenu {
    private int id;
    private String titre;
    private TypeContenu type;
    private Integer anneeSortie;
    private String realisateur;
    private String synopsis;

    private Genre genre;
    private StatutVisionnage statut = StatutVisionnage.A_VOIR;
    private int note;
    private boolean watchlist;

    private int saisonsTotales = 1;
    private int saisonsVues = 0;
    private int episodesTotaux = 1;
    private int episodesVus = 0;

    public Contenu() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public TypeContenu getType() { return type; }
    public void setType(TypeContenu type) { this.type = type; }

    public Integer getAnneeSortie() { return anneeSortie; }
    public void setAnneeSortie(Integer anneeSortie) { this.anneeSortie = anneeSortie; }

    public String getRealisateur() { return realisateur; }
    public void setRealisateur(String realisateur) { this.realisateur = realisateur; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }

    public StatutVisionnage getStatut() { return statut; }
    public void setStatut(StatutVisionnage statut) { this.statut = statut; }

    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }

    public boolean isWatchlist() { return watchlist; }
    public void setWatchlist(boolean watchlist) { this.watchlist = watchlist; }

    public int getSaisonsTotales() { return saisonsTotales; }
    public void setSaisonsTotales(int saisonsTotales) { this.saisonsTotales = saisonsTotales; }

    public int getSaisonsVues() { return saisonsVues; }
    public void setSaisonsVues(int saisonsVues) { this.saisonsVues = saisonsVues; }

    public int getEpisodesTotaux() { return episodesTotaux; }
    public void setEpisodesTotaux(int episodesTotaux) { this.episodesTotaux = episodesTotaux; }

    public int getEpisodesVus() { return episodesVus; }
    public void setEpisodesVus(int episodesVus) { this.episodesVus = episodesVus; }

    public double getProgressionSeries() {
        if (type != TypeContenu.SERIE) return 0.0;
        if (episodesTotaux <= 0) return 0.0;
        return (episodesVus * 1.0) / episodesTotaux;
    }
}
