package com.mychess.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBC {

    public static void main(String[] args) {


        String url = "jdbc:mysql://localhost:3306/hr";

        String username = "root";
        String password = "dbms";

        try {

            // Establish database connection
            Connection con = DriverManager.getConnection(url, username, password );

            System.out.println("Database Connected Successfully!");

            // Close the connection
            con.close();

            System.out.println("Connection Closed!");

        }
        catch (SQLException e) {

            System.out.println("Database Connection Failed!");

            e.printStackTrace();
        }
    }
}