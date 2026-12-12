package com.mychess.pieces;

public enum PieceType {
    PAWN,
    KNIGHT,
    BISHOP,
    ROOK,
    QUEEN,
    KING;

    public static PieceType getPieceType(char a) {
        switch (a) {
            case 'P':
                return PAWN;
            case 'B':
                return BISHOP;
            case 'R':
                return ROOK;
            case 'N':
                return KNIGHT;
            case 'Q':
                return QUEEN;
            case 'K':
                return KING;

        }
        return null;
    }
}