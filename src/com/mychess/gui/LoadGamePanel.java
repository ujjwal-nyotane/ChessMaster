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
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

public class LoadGamePanel extends JPanel {

    private DefaultTableModel tablemodel;
    private JTable savedGames;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    public LoadGamePanel(Runnable onStart, Runnable onMenu) {
        setLayout(new BorderLayout(10, 10));

        JLabel label = new JLabel("Load Game");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        add(label, BorderLayout.NORTH);

        String[] columns = { "Name", "Cuurent Turn", "Time Saved" };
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
        loadButton.setEnabled(false);
        deleteButton.setEnabled(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(loadButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        backButton.addActionListener(e -> onMenu.run());

        savedGames.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadButton.setEnabled(savedGames.getSelectedRow() != -1);
                deleteButton.setEnabled(savedGames.getSelectedRow() != -1);
            }
        });

        add(buttonPanel, BorderLayout.SOUTH);
        buttonPanel.setBackground(new Color(181, 136, 99));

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

    public void addSavedGame(String name, String turn, String dateTime) {
        tablemodel.addRow(new Object[] {
                name, turn, dateTime
        });

        updateEmptyState();
    }
}
