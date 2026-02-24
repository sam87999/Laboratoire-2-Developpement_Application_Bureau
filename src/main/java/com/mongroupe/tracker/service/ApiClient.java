package com.mongroupe.tracker.service;

import com.mongroupe.tracker.util.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ApiClient {

    public static Connection getConnexion() throws SQLException {
        String url = Config.get("db.url");
        String user = Config.get("db.user");
        String password = Config.get("db.password");
        return DriverManager.getConnection(url, user, password);
    }
}
