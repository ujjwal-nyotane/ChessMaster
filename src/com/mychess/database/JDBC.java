package com.mychess.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.mychess.pieces.PieceColor;

public class JDBC {
    private static String url = "jdbc:mysql://localhost:3306/chess_db";
    private static String username = "root";
    private static String password = "dbms";
    static {
        ensureTableExists();
    }

    public static void ensureTableExists() {

        try {

            // Establish database connection
            Connection con = DriverManager.getConnection(url, username, password);
            String sql = """
                    Create table if not exists saved_games(
                        id int auto_increment primary key,
                        name varchar(50),
                        board_state varchar(500),
                        current_Turn enum('BLACK','WHITE'),
                        saved_at TimeStamp default current_timestamp
                    );
                    """;
            PreparedStatement statement = con.prepareStatement(sql);
            statement.executeUpdate();
            System.out.println("Tbale create or skipped");
            con.close();
        } catch (SQLException e) {

            System.out.println("Database Failed!");

            e.printStackTrace();
        }

    }

    public static boolean saveGame(int id, String name, String boardState, PieceColor currentTurn) {
        boolean Exists = false;
        try {

            Connection con = DriverManager.getConnection(url, username, password);
            PreparedStatement statement = con.prepareStatement("""
                Select count(*) from saved_games where id = ?;
            """);

            statement.setInt(1, id);
            ResultSet resultst = statement.executeQuery();
            while (resultst.next()) {
                Exists = (resultst.getInt(1))>0?true:false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erroro");
        }
        if (Exists) {
            try {
                Connection con = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = con.prepareStatement("""
                            update saved_games set name=?,board_state=?,current_Turn=? where id = ?;
                        """);
                statement.setString(1, name);
                statement.setString(2, boardState);
                statement.setString(3, currentTurn.name());
                statement.setInt(4, id);
                int rowAffected = statement.executeUpdate();
                System.out.println("Game Saved succesfuly rows effected" + rowAffected);
                con.close();
                return true;

            } catch (SQLException e) {
                System.out.println("Error while saving game");
                e.printStackTrace();
                return false;
            }
        } else {
            try {
                Connection con = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = con.prepareStatement("""
                            Insert into saved_games(name,board_state,current_Turn) values(?,?,?);
                        """);
                statement.setString(1, name);
                statement.setString(2, boardState);
                statement.setString(3, currentTurn.name());
                int rowAffected = statement.executeUpdate();
                System.out.println("Game Saved succesfuly rows effected" + rowAffected);
                con.close();
                return true;

            } catch (SQLException e) {
                System.out.println("Error while saving game");
                e.printStackTrace();
                return false;
            }
        }
    }

    public static boolean deleteGame(int id) {
        try {
            Connection con = DriverManager.getConnection(url, username, password);
            PreparedStatement statement = con.prepareStatement("""
                    delete from saved_games where id = ?;
                        """);
            statement.setInt(1, id);
            int rowAffected = statement.executeUpdate();
            System.out.println("Game Delete succesfuly rows effected" + rowAffected);
            con.close();
            return true;

        } catch (SQLException e) {
            System.out.println("Error while deleting game");
            e.printStackTrace();
            return false;
        }
    }

    public static List<SavedGame> getAllSavedGames() {
        List<SavedGame> savedGamesList = new ArrayList<>();

        try {
            Connection con = DriverManager.getConnection(url, username, password);
            PreparedStatement statement = con.prepareStatement("""
                        select * from saved_games order by saved_at desc;
                    """);
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                savedGamesList.add(new SavedGame(
                        result.getInt("id"),
                        result.getString("name"),
                        result.getString("board_state"),
                        PieceColor.valueOf(result.getString("current_Turn")),
                        result.getTimestamp("saved_at").toLocalDateTime()));
            }
            con.close();
        } catch (SQLException e) {
            System.out.println("Error while fetching the rows ");
            e.printStackTrace();
        }
        return savedGamesList;
    }
    public static int newId() {
        int id = -1;
        try {
            Connection con = DriverManager.getConnection(url, username, password);
            PreparedStatement statement = con.prepareStatement("""
                        select max(id) from saved_games;
                    """);
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                id = result.getInt(1);
            }
            con.close();
        } catch (SQLException e) {
            System.out.println("Error while fetching the rows ");
            e.printStackTrace();
        }
        return id + 1;
    }

}