package com.mychess.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import com.mychess.database.JDBC;

public class ChessFrame {

    public static void initFrame() {
        JFrame jframe = new JFrame("Chess 1.0.0");

        CardLayout cardLayout = new CardLayout();
        JPanel masterPanel = new JPanel(cardLayout);

        ChessBoard chessBoard = new ChessBoard(() -> {
            cardLayout.show(masterPanel, "MENU");
        },
    JDBC.newId());
        LoadGamePanel loadGamePanel = new LoadGamePanel(() -> {
            cardLayout.show(masterPanel, "GAME");
        }, () -> {
            cardLayout.show(masterPanel, "MENU");
        },
                chessBoard);
        MainMenuPanel mainMenuPanel = new MainMenuPanel(() -> {
            cardLayout.show(masterPanel, "GAME");
            chessBoard.resetGame();
        }, () -> {
            cardLayout.show(masterPanel, "LOAD");
            loadGamePanel.getSavedGame();
        });

        masterPanel.add(mainMenuPanel, "MENU");
        masterPanel.add(chessBoard, "GAME");
        masterPanel.add(loadGamePanel, "LOAD");
        cardLayout.show(masterPanel, "MENU");
        jframe.add(masterPanel);
        jframe.setResizable(false);
        jframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        jframe.pack();
        jframe.setLocationRelativeTo(null);

        jframe.setVisible(true);
    }

}