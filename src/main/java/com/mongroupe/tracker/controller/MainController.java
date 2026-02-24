package com.mongroupe.tracker.controller;

import com.mongroupe.tracker.model.Contenu;
import com.mongroupe.tracker.model.Genre;
import com.mongroupe.tracker.model.StatutVisionnage;
import com.mongroupe.tracker.service.ApiService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;

public class MainController {

    @FXML private Label lblStatus;
    @FXML private TextField txtRecherche;
    @FXML private ComboBox<Genre> cbGenre;
    @FXML private ComboBox<StatutVisionnage> cbStatut;

    @FXML private TableView<Contenu> table;
    @FXML private TableColumn<Contenu, String> colTitre;
    @FXML private TableColumn<Contenu, String> colType;
    @FXML private TableColumn<Contenu, String> colGenre;
    @FXML private TableColumn<Contenu, String> colStatut;
    @FXML private TableColumn<Contenu, Number> colNote;

    @FXML private Label detailTitre;
    @FXML private Label detailMeta;
    @FXML private TextArea detailSynopsis;

    private final ApiService api = new ApiService();
    private final ObservableList<Contenu> data = FXCollections.observableArrayList();
    private final ObservableList<Contenu> master = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colTitre.setCellValueFactory(cell -> new SimpleStringProperty(safe(cell.getValue().getTitre())));
        colType.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getType() == null ? "" : cell.getValue().getType().name()
        ));
        colGenre.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getGenre() == null ? "" : cell.getValue().getGenre().getNom()
        ));
        colStatut.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getStatut() == null ? "" : cell.getValue().getStatut().name()
        ));
        colNote.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getNote()));

        table.setItems(data);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) {
                detailTitre.setText("—");
                detailMeta.setText("");
                detailSynopsis.setText("");
                return;
            }
            detailTitre.setText(safe(newV.getTitre()));
            String meta = (newV.getType() == null ? "" : newV.getType().name())
                    + (newV.getAnneeSortie() != null ? " • " + newV.getAnneeSortie() : "")
                    + (newV.getGenre() != null ? " • " + newV.getGenre().getNom() : "");
            detailMeta.setText(meta);
            detailSynopsis.setText(safe(newV.getSynopsis()));
        });

        cbStatut.setItems(FXCollections.observableArrayList(StatutVisionnage.values()));

        refresh();

        txtRecherche.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) onFiltrer();
        });
    }

    @FXML
    public void refresh() {
        boolean ok = api.testConnexion();
        lblStatus.setText(ok ? "Connexion DB: OK" : "Connexion DB: ERREUR (check application.properties)");

        cbGenre.setItems(FXCollections.observableArrayList(api.getGenres()));
        master.setAll(api.getTousLesContenus());
        data.setAll(master);
    }

    @FXML
    public void onFiltrer() {
        String q = txtRecherche.getText() == null ? "" : txtRecherche.getText().trim().toLowerCase();
        Genre g = cbGenre.getValue();
        StatutVisionnage st = cbStatut.getValue();

        data.setAll(master.filtered(c -> {
            boolean okQ = q.isEmpty()
                    || (c.getTitre() != null && c.getTitre().toLowerCase().contains(q))
                    || (c.getRealisateur() != null && c.getRealisateur().toLowerCase().contains(q));

            boolean okG = (g == null) || (c.getGenre() != null && c.getGenre().getId() == g.getId());
            boolean okS = (st == null) || (c.getStatut() == st);

            return okQ && okG && okS;
        }));
    }

    @FXML
    public void onAjouter() {
        try {
            Dialog<Contenu> dialog = buildFormDialog(null);
            dialog.showAndWait().ifPresent(contenu -> {
                try {
                    api.ajouterContenu(contenu);
                    refresh();
                } catch (Exception e) {
                    erreur("Erreur ajout", e.getMessage());
                }
            });
        } catch (Exception e) {
            erreur("Erreur", e.getMessage());
        }
    }

    @FXML
    public void onModifier() {
        Contenu selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            info("Oups", "Sélectionne un film/série à modifier.");
            return;
        }

        try {
            Dialog<Contenu> dialog = buildFormDialog(selected);
            dialog.showAndWait().ifPresent(contenu -> {
                try {
                    api.modifierContenu(contenu);
                    refresh();
                } catch (Exception e) {
                    erreur("Erreur modification", e.getMessage());
                }
            });
        } catch (Exception e) {
            erreur("Erreur", e.getMessage());
        }
    }

    @FXML
    public void onSupprimer() {
        Contenu selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            info("Oups", "Sélectionne un film/série à supprimer.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmer");
        alert.setHeaderText("Supprimer: " + safe(selected.getTitre()) + " ?");
        alert.setContentText("Cette action est irréversible.");

        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    api.supprimerContenu(selected.getId());
                    refresh();
                } catch (Exception ex) {
                    erreur("Erreur suppression", ex.getMessage());
                }
            }
        });
    }

    private Dialog<Contenu> buildFormDialog(Contenu editing) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mongroupe/tracker/view/form-view.fxml"));
        Parent root = loader.load();

        FormController form = loader.getController();
        form.setGenres(api.getGenres());
        if (editing != null) form.setEditing(editing);

        Dialog<Contenu> dialog = new Dialog<>();
        dialog.setTitle(editing == null ? "Ajouter" : "Modifier");

        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        ButtonType okType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == okType) {
                try {
                    return form.buildFromFields();
                } catch (Exception e) {
                    erreur("Validation", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private void info(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void erreur(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(msg == null ? "Erreur inconnue" : msg);
        a.showAndWait();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}