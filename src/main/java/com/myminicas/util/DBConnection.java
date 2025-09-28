package com.myminicas.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL = "jdbc:oracle:thin:@10.1.50.198:1535/nsbt19c";
    private static final String USER = "TRAINING";
    private static final String PASSWORD = "TRAINING";

    public static Connection getConnection() throws Exception {
        Class.forName("oracle.jdbc.driver.OracleDriver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}