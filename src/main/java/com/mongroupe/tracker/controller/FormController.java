package com.mongroupe.tracker.controller;

import com.mongroupe.tracker.model.Contenu;
import com.mongroupe.tracker.model.Genre;
import com.mongroupe.tracker.model.StatutVisionnage;
import com.mongroupe.tracker.model.TypeContenu;
import javafx.fxml.FXML;
import javafx.scene.control.*;
public class FormController {

    @FXML private TextField txtTitre;
    @FXML private ComboBox<TypeContenu> cbType;
    @FXML private ComboBox<Genre> cbGenre;
    @FXML private TextField txtAnnee;
    @FXML private TextField txtRealisateur;
    @FXML private TextArea txtSynopsis;

    @FXML private ComboBox<StatutVisionnage> cbStatut;
    @FXML private Spinner<Integer> spNote;
    @FXML private CheckBox chkWatchlist;

    @FXML private Spinner<Integer> spSaisonsTotales;
    @FXML private Spinner<Integer> spSaisonsVues;
    @FXML private Spinner<Integer> spEpisodesTotaux;
    @FXML private Spinner<Integer> spEpisodesVus;

    private Contenu editing;

    @FXML
    public void initialize() {
        cbType.getItems().setAll(TypeContenu.values());
        cbStatut.getItems().setAll(StatutVisionnage.values());

        spNote.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

        spSaisonsTotales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 200, 1));
        spSaisonsVues.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 200, 0));
        spEpisodesTotaux.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5000, 1));
        spEpisodesVus.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5000, 0));
    }

    public void setGenres(java.util.List<Genre> genres) {
        cbGenre.getItems().setAll(genres);
    }

    public void setEditing(Contenu contenu) {
    this.editing = contenu;

    txtTitre.setText(contenu.getTitre());
    cbType.setValue(contenu.getType());
    cbGenre.setValue(contenu.getGenre());
    txtAnnee.setText(contenu.getAnneeSortie() == null ? "" : String.valueOf(contenu.getAnneeSortie()));
    txtRealisateur.setText(contenu.getRealisateur());
    txtSynopsis.setText(contenu.getSynopsis());

    cbStatut.setValue(contenu.getStatut());
    spNote.getValueFactory().setValue(contenu.getNote());
    chkWatchlist.setSelected(contenu.isWatchlist());

    spSaisonsTotales.getValueFactory().setValue(contenu.getSaisonsTotales());
    spSaisonsVues.getValueFactory().setValue(contenu.getSaisonsVues());
    spEpisodesTotaux.getValueFactory().setValue(contenu.getEpisodesTotaux());
    spEpisodesVus.getValueFactory().setValue(contenu.getEpisodesVus());
}

    public Contenu buildFromFields() {
    String titre = txtTitre.getText() == null ? "" : txtTitre.getText().trim();
    if (titre.isEmpty()) throw new IllegalArgumentException("Le titre ne peut pas être vide.");

    TypeContenu type = cbType.getValue();
    if (type == null) throw new IllegalArgumentException("Choisis un type (FILM ou SERIE).");

    Genre genre = cbGenre.getValue();
    if (genre == null) throw new IllegalArgumentException("Choisis un genre.");

    Integer annee = parseIntOrNull(txtAnnee.getText());
    if (txtAnnee.getText() != null && !txtAnnee.getText().isBlank() && annee == null) {
        throw new IllegalArgumentException("Année invalide (ex: 2021).");
    }

    int note = spNote.getValue();
    if (note < 0 || note > 5) throw new IllegalArgumentException("La note doit être entre 0 et 5.");

    StatutVisionnage statut = cbStatut.getValue();
    if (statut == null) statut = StatutVisionnage.A_VOIR;

    Contenu c = (editing != null) ? editing : new Contenu();
    c.setTitre(titre);
    c.setType(type);
    c.setGenre(genre);
    c.setAnneeSortie(annee);
    c.setRealisateur(txtRealisateur.getText());
    c.setSynopsis(txtSynopsis.getText());
    c.setStatut(statut);
    c.setNote(note);
    c.setWatchlist(chkWatchlist.isSelected());

    if (type == TypeContenu.SERIE) {
        c.setSaisonsTotales(spSaisonsTotales.getValue());
        c.setSaisonsVues(spSaisonsVues.getValue());
        c.setEpisodesTotaux(spEpisodesTotaux.getValue());
        c.setEpisodesVus(spEpisodesVus.getValue());

        if (c.getSaisonsVues() > c.getSaisonsTotales()) {
            throw new IllegalArgumentException("Saisons vues ne peut pas dépasser saisons totales.");
        }
        if (c.getEpisodesVus() > c.getEpisodesTotaux()) {
            throw new IllegalArgumentException("Épisodes vus ne peut pas dépasser épisodes totaux.");
        }
    }
    return c;
}

    private Integer parseIntOrNull(String s) {
        try {
            if (s == null || s.isBlank()) return null;
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
