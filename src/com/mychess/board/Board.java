package com.mychess.board;

import com.mychess.pieces.Piece;
import com.mychess.pieces.PieceColor;
import com.mychess.pieces.PieceType;
import javax.swing.JOptionPane;

public class Board {
    private Piece[][] grid = new Piece[8][8];

    public Board() {
        setupInitialPosition();
    }

    public void setupInitialPosition() {
        grid[0][0] = new Piece(PieceColor.BLACK, PieceType.ROOK);
        grid[0][1] = new Piece(PieceColor.BLACK, PieceType.KNIGHT);
        grid[0][2] = new Piece(PieceColor.BLACK, PieceType.BISHOP);
        grid[0][3] = new Piece(PieceColor.BLACK, PieceType.QUEEN);
        grid[0][4] = new Piece(PieceColor.BLACK, PieceType.KING);
        grid[0][5] = new Piece(PieceColor.BLACK, PieceType.BISHOP);
        grid[0][6] = new Piece(PieceColor.BLACK, PieceType.KNIGHT);
        grid[0][7] = new Piece(PieceColor.BLACK, PieceType.ROOK);

        for (int i = 0; i < 8; i++) {
            grid[1][i] = new Piece(PieceColor.BLACK, PieceType.PAWN);
        }
        for (int i = 0; i < 8; i++) {
            grid[6][i] = new Piece(PieceColor.WHITE, PieceType.PAWN);
        }
        grid[7][0] = new Piece(PieceColor.WHITE, PieceType.ROOK);
        grid[7][1] = new Piece(PieceColor.WHITE, PieceType.KNIGHT);
        grid[7][2] = new Piece(PieceColor.WHITE, PieceType.BISHOP);
        grid[7][3] = new Piece(PieceColor.WHITE, PieceType.QUEEN);
        grid[7][4] = new Piece(PieceColor.WHITE, PieceType.KING);
        grid[7][5] = new Piece(PieceColor.WHITE, PieceType.BISHOP);
        grid[7][6] = new Piece(PieceColor.WHITE, PieceType.KNIGHT);
        grid[7][7] = new Piece(PieceColor.WHITE, PieceType.ROOK);
    }

    public Piece getPiece(int row, int col) {
        if (row < 8 && row >= 0 && col < 8 && col >= 0) {
            return grid[row][col];
        }

        return null;
    }

    public void setPiece(int row, int col, Piece piece) {
        if (row < 8 && row >= 0 && col < 8 && col >= 0) {
            grid[row][col] = piece;
        }
    }

    public void movePiece(int fromrow, int fromcol, int torow, int tocol) {
        Piece piece = getPiece(fromrow, fromcol);
        if (piece != null) {
            setPiece(torow, tocol, piece);
            setPiece(fromrow, fromcol, null);
            piece.markMoved();
            if (piece.getType() == PieceType.PAWN) {
                promotePawn(torow, tocol);
            }
        }

    }

    void promotePawn(int row, int col) {
        Piece piece = getPiece(row, col);
        if (piece.getType() == PieceType.PAWN && piece.getcolor() == PieceColor.WHITE && row == 0) {
            setPiece(row, col, new Piece(PieceColor.WHITE, getuserChoice()));
        }
        if (piece.getType() == PieceType.PAWN && piece.getcolor() == PieceColor.BLACK && row == 7) {
            setPiece(row, col, new Piece(PieceColor.BLACK, getuserChoice()));
        }
    }
    PieceType getuserChoice(){
        String optionPane = "Choose a piece for promotion:";
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(null, optionPane, "Pawn Promotion", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        switch (choice) {
            case 0:
                return PieceType.QUEEN;
            case 1:
                return PieceType.ROOK;
            case 2:
                return PieceType.BISHOP;
            case 3:
                return PieceType.KNIGHT;
            default:
                return PieceType.QUEEN; // Default to Queen if no valid choice is made
        }
    }

    public boolean isValidMove(int fromrow, int fromcol, int torow, int tocol) {
        Piece piece = getPiece(fromrow, fromcol);
        Piece targetPiece = getPiece(torow, tocol);
        if (targetPiece != null && piece.getcolor() == targetPiece.getcolor()) {
            return false;
        }

        switch (piece.getType()) {
            case KNIGHT:
                return isValidKnightMove(fromrow, fromcol, torow, tocol);
            case PAWN:
                return isValidPawnMove(fromrow, fromcol, torow, tocol);
            case ROOK:
                return isValidRookMove(fromrow, fromcol, torow, tocol);
            case BISHOP:
                return isValidBishopMove(fromrow, fromcol, torow, tocol);
            case QUEEN:
                return isValidQueenMove(fromrow, fromcol, torow, tocol);
            case KING:
                return isValidKingMove(fromrow, fromcol, torow, tocol);
            case null, default:
                return false;
        }

    }

    boolean isValidKnightMove(int fromrow, int fromcol, int torow, int tocol) {
        int rowdiff = Math.abs(fromrow - torow);
        int coldiff = Math.abs(fromcol - tocol);
        if ((rowdiff == 1 && coldiff == 2) || (rowdiff == 2 && coldiff == 1))
            return true;
        return false;
    }

    boolean isPathClear(int fromrow, int fromcol, int torow, int tocol) {
        int rowdir = Integer.compare(torow, fromrow);
        int coldir = Integer.compare(tocol, fromcol);
        System.out.println(fromrow + " " + fromcol + " " + torow + " " + tocol);
        System.out.println(rowdir + " " + coldir);
        int currRow = fromrow + rowdir;
        int currCol = fromcol + coldir;

        while (currRow != torow || currCol != tocol) {
            if (getPiece(currRow, currCol) != null)
                return false;
            currRow += rowdir;
            currCol += coldir;
        }

        return true;

    }

    boolean isValidRookMove(int fromrow, int fromcol, int torow, int tocol) {
        if ((fromrow == torow || fromcol == tocol) && isPathClear(fromrow, fromcol, torow, tocol)) {
            return true;
        }
        return false;
    }

    boolean isValidBishopMove(int fromrow, int fromcol, int torow, int tocol) {
        if (Math.abs(torow - fromrow) == Math.abs(tocol - fromcol) && isPathClear(fromrow, fromcol, torow, tocol)) {
            return true;
        }
        return false;
    }

    boolean isValidQueenMove(int fromrow, int fromcol, int torow, int tocol) {
        if (isValidBishopMove(fromrow, fromcol, torow, tocol) || isValidRookMove(fromrow, fromcol, torow, tocol)) {
            return true;
        }
        return false;
    }

    boolean isValidKingMove(int fromrow, int fromcol, int torow, int tocol) {
        if (Math.abs(torow - fromrow) <= 1 && Math.abs(tocol - fromcol) <= 1) {
            return true;
        }
        if (Math.abs(fromcol - tocol) == 2 && torow == fromrow && !getPiece(fromrow, fromcol).hasMoved()) {
            System.out.println(fromcol + "" + tocol);
            if (tocol > fromcol && getPiece(torow, 7) != null && getPiece(torow, 7).getType() == PieceType.ROOK
                    && !getPiece(torow, 7).hasMoved()) {
                int rookCol = 7;
                if (isPathClear(fromrow, fromcol, torow, rookCol)
                        && !isUnderAttack(fromrow, fromcol, getPiece(fromrow, fromcol).getcolor().opposite())) {
                    movePiece(fromrow, rookCol, torow, 5);
                    return true;
                }
            }
            if (tocol < fromcol && getPiece(torow, 0) != null && getPiece(torow, 0).getType() == PieceType.ROOK
                    && !getPiece(torow, 0).hasMoved()) {
                int rookCol = 0;
                if (isPathClear(fromrow, fromcol, torow, rookCol)
                        && !isUnderAttack(fromrow, fromcol, getPiece(fromrow, fromcol).getcolor().opposite())) {
                    movePiece(fromrow, rookCol, torow, 3);
                    return true;
                }
            }
        }
        return false;
    }

    boolean isUnderAttack(int row, int col, PieceColor attacker) {

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {

                if (getPiece(i, j) != null && getPiece(i, j).getcolor() == attacker) {
                    switch (getPiece(i, j).getType()) {
                        case ROOK:
                            if (isValidRookMove(i, j, row, col))
                                return true;
                            break;
                        case BISHOP:
                            if (isValidBishopMove(i, j, row, col))
                                return true;
                            break;
                        case QUEEN:
                            if (isValidQueenMove(i, j, row, col))
                                return true;
                            break;
                        case KNIGHT:
                            if (isValidKnightMove(i, j, row, col))
                                return true;
                            break;
                        case PAWN:
                            if (isValidPawnMove(i, j, row, col))
                                return true;
                            break;
                        case KING:
                            if (isValidKingMove(i, j, row, col))
                                return true;
                            break;
                    }
                }
            }
        }
        return false;
    }

    boolean isValidPawnMove(int fromrow, int fromcol, int torow, int tocol) {
        Piece piece = getPiece(fromrow, fromcol);
        int direction = piece.getcolor() == PieceColor.WHITE ? -1 : 1;
        if (tocol == fromcol && torow == fromrow + direction && getPiece(torow, tocol) == null) {
            return true;
        }
        if (!piece.hasMoved() && tocol == fromcol && torow == fromrow + 2 * direction && getPiece(torow, tocol) == null
                && getPiece(fromrow + direction, fromcol) == null) {
            return true;
        }
        if (Math.abs(tocol - fromcol) == 1 && torow == fromrow + direction && getPiece(torow, tocol) != null
                && getPiece(torow, tocol).getcolor() != piece.getcolor()) {
            return true;
        }

        return false;
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (grid[i][j] == null) {
                    sb.append(". ");
                } else {
                    char c = grid[i][j].getcolor().toString().toUpperCase().charAt(0);
                    char t = grid[i][j].getType() == PieceType.KNIGHT ? 'N'
                            : grid[i][j].getType().toString().toUpperCase().charAt(0);
                    char m = grid[i][j].hasMoved() ? '1' : '0';
                    sb.append("" + c + t + m + " ");
                }
            }
        }

        return sb.toString().trim();
    }

    public static Board deserialize(String data) {
        String[] pieces = data.split("\\s+");
        try {
            if (pieces.length != 64)
                throw new IllegalArgumentException();
            Board loadedgame = new Board();
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    if (pieces[i * 8 + j].equals(".")) {
                        loadedgame.grid[i][j] = null;
                    } else {
                        PieceColor c = PieceColor.getPieceColor(pieces[i * 8 + j].charAt(0));
                        PieceType t = PieceType.getPieceType(pieces[i * 8 + j].charAt(1));
                        boolean m = pieces[i * 8 + j].charAt(2) == '1' ? true : false;
                        loadedgame.grid[i][j] = new Piece(c, t, m);
                    }
                }
            }
            return loadedgame;

        } catch (IllegalArgumentException e) {
            System.out.println("Error in Board.java deserialize method");
        }
        return null;
    }

}
