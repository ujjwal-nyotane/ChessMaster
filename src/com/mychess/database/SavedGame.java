package com.mychess.database;

import java.time.LocalDateTime;

import com.mychess.pieces.PieceColor;

public record SavedGame(int id,String name, String boardState, PieceColor currentTurn , LocalDateTime savedAt){}
