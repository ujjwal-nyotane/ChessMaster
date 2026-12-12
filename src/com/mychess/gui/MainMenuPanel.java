package com.mychess.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MainMenuPanel extends JPanel {
    public MainMenuPanel(Runnable onstart,Runnable onLoad) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(Box.createVerticalGlue());

        JLabel label = new JLabel("CHESS");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        label.setAlignmentX(CENTER_ALIGNMENT);
        add(label);

        add(Box.createVerticalStrut(40));

        JButton start = new JButton("New Game");
        start.setPreferredSize(new Dimension(220, 50));
        start.setMaximumSize(new Dimension(220, 50));
        start.addActionListener(e -> onstart.run());
        start.setAlignmentX(CENTER_ALIGNMENT);
        add(start);

        add(Box.createVerticalStrut(20));

        JButton load = new JButton("Load Game");
        load.setPreferredSize(new Dimension(220, 50));
        load.setMaximumSize(new Dimension(220, 50));
        load.addActionListener(e -> onLoad.run());
        load.setAlignmentX(CENTER_ALIGNMENT);
        add(load);

        add(Box.createVerticalStrut(20));

        JButton exit = new JButton("Exit");
        exit.setPreferredSize(new Dimension(220, 50));
        exit.setMaximumSize(new Dimension(220, 50));
        exit.addActionListener(e -> System.exit(0));
        exit.setAlignmentX(CENTER_ALIGNMENT);
        add(exit);

        add(Box.createVerticalGlue());
        
        setBackground(new Color(181, 136, 99));

    }
}
