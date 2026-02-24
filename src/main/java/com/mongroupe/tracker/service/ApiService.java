package com.mongroupe.tracker.service;

import com.mongroupe.tracker.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApiService {

    public List<Genre> getGenres() {
        List<Genre> genres = new ArrayList<>();
        String sql = "SELECT id, nom FROM genres ORDER BY nom";

        try (Connection conn = ApiClient.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                genres.add(new Genre(rs.getInt("id"), rs.getString("nom")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return genres;
    }

    public List<Contenu> getTousLesContenus() {
        List<Contenu> list = new ArrayList<>();

        String sql = """
            SELECT c.id, c.titre, c.type, c.annee_sortie, c.realisateur, c.synopsis,
                   c.genre_id, g.nom AS genre_nom,
                   c.statut, c.note, c.watchlist,
                   ps.saisons_totales, ps.saisons_vues, ps.episodes_totaux, ps.episodes_vus
            FROM contenus c
            LEFT JOIN genres g ON g.id = c.genre_id
            LEFT JOIN progression_series ps ON ps.contenu_id = c.id
            ORDER BY c.date_ajout DESC, c.titre ASC
        """;

        try (Connection conn = ApiClient.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Contenu c = new Contenu();
                c.setId(rs.getInt("id"));
                c.setTitre(rs.getString("titre"));

                String type = rs.getString("type");
                c.setType(type == null ? null : TypeContenu.valueOf(type));

                int annee = rs.getInt("annee_sortie");
                c.setAnneeSortie(rs.wasNull() ? null : annee);

                c.setRealisateur(rs.getString("realisateur"));
                c.setSynopsis(rs.getString("synopsis"));

                int genreId = rs.getInt("genre_id");
                if (!rs.wasNull()) {
                    c.setGenre(new Genre(genreId, rs.getString("genre_nom")));
                }

                String statut = rs.getString("statut");
                c.setStatut(statut == null ? StatutVisionnage.A_VOIR : StatutVisionnage.valueOf(statut));

                c.setNote(rs.getInt("note"));
                c.setWatchlist(rs.getBoolean("watchlist"));

                Integer saisonsTotales = getNullableInt(rs, "saisons_totales");
                if (saisonsTotales != null) {
                    c.setSaisonsTotales(saisonsTotales);
                    c.setSaisonsVues(getNullableInt(rs, "saisons_vues") == null ? 0 : rs.getInt("saisons_vues"));
                    c.setEpisodesTotaux(getNullableInt(rs, "episodes_totaux") == null ? 1 : rs.getInt("episodes_totaux"));
                    c.setEpisodesVus(getNullableInt(rs, "episodes_vus") == null ? 0 : rs.getInt("episodes_vus"));
                }

                list.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public void ajouterContenu(Contenu c) throws SQLException {
        String sql = """
            INSERT INTO contenus(titre, type, annee_sortie, realisateur, synopsis, genre_id, statut, note, watchlist)
            VALUES(?,?,?,?,?,?,?,?,?)
            RETURNING id
        """;

        try (Connection conn = ApiClient.getConnexion()) {
            conn.setAutoCommit(false);

            int newId;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getTitre());
                ps.setString(2, c.getType().name());
                setNullableInt(ps, 3, c.getAnneeSortie());
                ps.setString(4, c.getRealisateur());
                ps.setString(5, c.getSynopsis());
                ps.setInt(6, c.getGenre().getId());
                ps.setString(7, c.getStatut().name());
                ps.setInt(8, c.getNote());
                ps.setBoolean(9, c.isWatchlist());

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    newId = rs.getInt("id");
                }
            }

            if (c.getType() == TypeContenu.SERIE) {
                String sqlProg = """
                    INSERT INTO progression_series(contenu_id, saisons_totales, saisons_vues, episodes_totaux, episodes_vus)
                    VALUES(?,?,?,?,?)
                """;
                try (PreparedStatement ps2 = conn.prepareStatement(sqlProg)) {
                    ps2.setInt(1, newId);
                    ps2.setInt(2, c.getSaisonsTotales());
                    ps2.setInt(3, c.getSaisonsVues());
                    ps2.setInt(4, c.getEpisodesTotaux());
                    ps2.setInt(5, c.getEpisodesVus());
                    ps2.executeUpdate();
                }
            }

            conn.commit();
        }
    }

    public void modifierContenu(Contenu c) throws SQLException {
        String sql = """
            UPDATE contenus
            SET titre=?, type=?, annee_sortie=?, realisateur=?, synopsis=?, genre_id=?, statut=?, note=?, watchlist=?
            WHERE id=?
        """;

        try (Connection conn = ApiClient.getConnexion()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getTitre());
                ps.setString(2, c.getType().name());
                setNullableInt(ps, 3, c.getAnneeSortie());
                ps.setString(4, c.getRealisateur());
                ps.setString(5, c.getSynopsis());
                ps.setInt(6, c.getGenre().getId());
                ps.setString(7, c.getStatut().name());
                ps.setInt(8, c.getNote());
                ps.setBoolean(9, c.isWatchlist());
                ps.setInt(10, c.getId());
                ps.executeUpdate();
            }

            if (c.getType() == TypeContenu.SERIE) {
                String sqlUpsert = """
                    INSERT INTO progression_series(contenu_id, saisons_totales, saisons_vues, episodes_totaux, episodes_vus)
                    VALUES(?,?,?,?,?)
                    ON CONFLICT (contenu_id)
                    DO UPDATE SET saisons_totales=EXCLUDED.saisons_totales,
                                  saisons_vues=EXCLUDED.saisons_vues,
                                  episodes_totaux=EXCLUDED.episodes_totaux,
                                  episodes_vus=EXCLUDED.episodes_vus
                """;
                try (PreparedStatement ps2 = conn.prepareStatement(sqlUpsert)) {
                    ps2.setInt(1, c.getId());
                    ps2.setInt(2, c.getSaisonsTotales());
                    ps2.setInt(3, c.getSaisonsVues());
                    ps2.setInt(4, c.getEpisodesTotaux());
                    ps2.setInt(5, c.getEpisodesVus());
                    ps2.executeUpdate();
                }
            } else {
                try (PreparedStatement ps3 = conn.prepareStatement("DELETE FROM progression_series WHERE contenu_id=?")) {
                    ps3.setInt(1, c.getId());
                    ps3.executeUpdate();
                }
            }

            conn.commit();
        }
    }

    public void supprimerContenu(int id) throws SQLException {
        try (Connection conn = ApiClient.getConnexion();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM contenus WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean testConnexion() {
        try (Connection c = ApiClient.getConnexion()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }

    private static Integer getNullableInt(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }
}