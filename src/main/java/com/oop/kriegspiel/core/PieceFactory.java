package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.*;

/**
 * Создаёт фигуры по типу.
 */
public final class PieceFactory {

    private PieceFactory() {
    }

    /**
     * Создаёт фигуру заданного типа.
     *
     * @param type тип фигуры
     * @param color цвет
     * @param pos позиция
     * @return новая фигура
     */
    public static Piece create(PieceType type, PlayerColor color, Position pos) {
        return switch (type) {
            case PAWN -> new Pawn(color, pos);
            case ROOK -> new Rook(color, pos);
            case KNIGHT -> new Knight(color, pos);
            case BISHOP -> new Bishop(color, pos);
            case QUEEN -> new Queen(color, pos);
            case KING -> new King(color, pos);
        };
    }
}
