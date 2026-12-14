package com.mychess.gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import java.awt.GridLayout;
import java.awt.FlowLayout;
import com.mychess.board.Board;
import com.mychess.database.JDBC;
import com.mychess.pieces.Piece;
import com.mychess.pieces.PieceColor;
import com.mychess.pieces.PieceType;

public class ChessBoard extends JPanel {
    private Board board;
    private ChessSquare[][] squares = new ChessSquare[8][8];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private PieceColor currentTurn = PieceColor.WHITE;
    private Runnable backtomenu;
    private int gameid;
    
    public ChessBoard(Runnable backtomenu,int gameid) {
        this.gameid=gameid;
        this.backtomenu = backtomenu;
        this.board = new Board();
        setLayout(new BorderLayout());
        JPanel buttonContainer = new JPanel();
        buttonContainer.setLayout(new BoxLayout(buttonContainer,BoxLayout.Y_AXIS));
        buttonContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JButton save = new JButton("Save");
        JButton back = new JButton("Back");

        buttonContainer.add(save);
        buttonContainer.add(Box.createVerticalStrut(20));
        buttonContainer.add(back);
        buttonContainer.setBackground(new Color(200, 200, 200));

        

        back.addActionListener(e -> backtomenu.run());
        save.addActionListener(e -> saveGame());

        add(buttonContainer,BorderLayout.WEST);
        JPanel mainchess = new JPanel();
        mainchess.setLayout(new GridLayout(8, 8));
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                ChessSquare square = new ChessSquare(i, j);

                if ((i + j) % 2 == 0) {
                    square.setBackground(new Color(240, 217, 181));
                } else {
                    square.setBackground(new Color(181, 136, 99));
                }

                squares[i][j] = square;

                mainchess.add(squares[i][j]);

                final int row = i;
                final int col = j;
                square.addActionListener(e -> handleSquareClick(row, col));
            }
        }
        mainchess.setPreferredSize(new Dimension(800, 800));
        add(mainchess,BorderLayout.CENTER);
        updateBoard();

    }

    void updateBoard() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int boardRow = toBoardCoord(i);
                int boardCol = toBoardCoord(j);
                Piece piece = board.getPiece(boardRow, boardCol);
                squares[i][j].setIcon(ImageLoader.getPiece(piece));
            }
        }
    }

    void handleSquareClick(int viewR, int viewC) {
        int r = toBoardCoord(viewR);
        int c = toBoardCoord(viewC);
        if (selectedRow == -1) {
            Piece piece = board.getPiece(r, c);
            if (piece != null && piece.getcolor() == currentTurn) {
                selectedRow = r;
                selectedCol = c;
                squares[viewR][viewC].setSelectedSquare(true);
            }
        } else {
            if (selectedRow == r && selectedCol == c) {
                squares[viewR][viewC].setSelectedSquare(false);
                selectedCol = -1;
                selectedRow = -1;
            } else if (board.getPiece(r, c) != null && board.getPiece(r, c).getcolor() == currentTurn) {
                squares[toBoardCoord(selectedRow)][toBoardCoord(selectedCol)].setSelectedSquare(false);
                selectedRow = r;
                selectedCol = c;
                squares[viewR][viewC].setSelectedSquare(true);
            } else if (board.isValidMove(selectedRow, selectedCol, r, c)) {
                squares[toBoardCoord(selectedRow)][toBoardCoord(selectedCol)].setSelectedSquare(false);
                boolean kingCaptured = board.getPiece(r, c) != null && board.getPiece(r, c).getType() == PieceType.KING
                        ? true
                        : false;
                PieceColor winningcolor = currentTurn;
                board.movePiece(selectedRow, selectedCol, r, c);
                if(!kingCaptured) currentTurn = currentTurn.opposite();
                selectedRow = -1;
                selectedCol = -1;
                updateBoard();
                if (kingCaptured) {
                    String a = (PieceColor.WHITE == winningcolor ? "WHITE" : "BLACK") + "Winner";
                    int choice = JOptionPane.showConfirmDialog(this, a, "Game Over", JOptionPane.DEFAULT_OPTION);
                    if (choice == JOptionPane.OK_OPTION || choice == JOptionPane.CANCEL_OPTION) {
                        backtomenu.run();
                    }
                }
            }
        }
    }

    void resetGame() {
        this.board = new Board();
        currentTurn = PieceColor.WHITE;
        selectedCol = -1;
        selectedRow = -1;
        updateBoard();

    }

    boolean isFlipped() {
        return currentTurn == PieceColor.BLACK;
    }

    int toBoardCoord(int coord) {
        return isFlipped() ? 7 - coord : coord;
    }
    
    public void loadGame(int id,String board_str, PieceColor currentturn){
        gameid=id;
        board = Board.deserialize(board_str);
        currentTurn = currentturn;
        updateBoard();

    }
    void saveGame(){

        boolean saved = JDBC.saveGame(gameid,"SaveGame", board.serialize(), currentTurn);
        if(saved) System.out.println("Saved Succesfully");
        else{
            System.out.println("Unable to Save");
        }
    }
}
