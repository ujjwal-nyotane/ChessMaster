package com.mychess.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.mychess.database.JDBC;
import com.mychess.database.SavedGame;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

public class LoadGamePanel extends JPanel {
    private ChessBoard chessBoard;
    private DefaultTableModel tablemodel;
    private JTable savedGames;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private int selectedRow;
    private List<SavedGame> list;
    private Runnable onStart;

    public LoadGamePanel(Runnable onStart, Runnable onMenu,ChessBoard chessBoard) {
        this.chessBoard = chessBoard;
        this.onStart =onStart;
        setLayout(new BorderLayout(10, 10));

        JLabel label = new JLabel("Load Game");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        add(label, BorderLayout.NORTH);

        String[] columns = { "name", "Cuurent Turn", "Time Saved" };
        tablemodel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        savedGames = new JTable(tablemodel);
        savedGames.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        savedGames.setRowHeight(30);
        savedGames.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(savedGames);

        JLabel empty = new JLabel("No Saved Games Found", SwingConstants.CENTER);
        empty.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(empty, "EMPTY");
        contentPanel.add(scrollPane, "TABLE");

        add(contentPanel, BorderLayout.CENTER);
        setBackground(new Color(181, 136, 99));
        contentPanel.setBackground(new Color(181, 136, 99));
        updateEmptyState();

        JButton loadButton = new JButton("Load Selected");
        JButton deleteButton = new JButton("Delete");
        JButton backButton = new JButton("Back");
        JButton refresh = new JButton("Refresh");
        loadButton.setEnabled(false);
        deleteButton.setEnabled(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(loadButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        buttonPanel.add(refresh);

        backButton.addActionListener(e -> onMenu.run());
        refresh.addActionListener(e->getSavedGame());
        loadButton.addActionListener(e->loadGame());
        deleteButton.addActionListener(e->handleDelete());

        savedGames.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                if(savedGames.getSelectedRow()!=-1) selectedRow=savedGames.getSelectedRow();
                loadButton.setEnabled(savedGames.getSelectedRow() != -1);
                deleteButton.setEnabled(savedGames.getSelectedRow() != -1);
            }
        });
        scrollPane.setBackground(new Color(181, 136, 99));
        add(buttonPanel, BorderLayout.SOUTH);
        buttonPanel.setBackground(new Color(181, 136, 99));
        getSavedGame();
    }

    private void updateEmptyState() {
        if (tablemodel.getRowCount() == 0) {
            cardLayout.show(contentPanel, "EMPTY");
        } else {
            cardLayout.show(contentPanel, "TABLE");
        }
        revalidate();
        repaint();
    }

    public void getSavedGame() {
        tablemodel.setRowCount(0);
        selectedRow=-1;
        list = JDBC.getAllSavedGames();
        for( SavedGame game :list){
        tablemodel.addRow(new Object[] {
                game.name()+" "+game.id(),
                game.currentTurn(),
                game.savedAt()
        });
    }

        updateEmptyState();
    }
    public void handleDelete(){
        if(selectedRow!=-1){
            System.out.println(list.get(savedGames.convertRowIndexToModel(selectedRow)));
            JDBC.deleteGame(list.get(savedGames.convertRowIndexToModel(selectedRow)).id());
            getSavedGame();

        }
    }
    public void loadGame(){
        if(selectedRow!=-1){
            chessBoard.loadGame(list.get(savedGames.convertRowIndexToModel(selectedRow)).id(),list.get(savedGames.convertRowIndexToModel(selectedRow)).boardState(),list.get(savedGames.convertRowIndexToModel(selectedRow)).currentTurn());
            onStart.run();
        }
    }
    
}
