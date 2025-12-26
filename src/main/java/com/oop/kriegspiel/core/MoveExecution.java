package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.Piece;
import com.oop.kriegspiel.pieces.Position;

/**
 * Снимок, который позволяет откатить выполненный ход.
 */
public final class MoveExecution {

    /** Ход, который был применён. */
    private final Move move;

    /** Фигура, которая ходила (до превращения). */
    private final Piece movingPiece;

    /** Захваченная фигура (если была), иначе null. */
    private final Piece capturedPiece;

    /** Позиция фигуры до хода. */
    private final Position from;

    /** Позиция фигуры после хода. */
    private final Position to;

    /** Фигура на клетке to после хода (может отличаться при превращении). */
    private final Piece pieceAfterMove;

    MoveExecution(Move move, Piece movingPiece, Piece capturedPiece,
                  Position from, Position to, Piece pieceAfterMove) {
        this.move = move;
        this.movingPiece = movingPiece;
        this.capturedPiece = capturedPiece;
        this.from = from;
        this.to = to;
        this.pieceAfterMove = pieceAfterMove;
    }

    /**
     * Возвращает ход.
     *
     * @return ход
     */
    public Move move() {
        return move;
    }

    /**
     * Возвращает захваченную фигуру.
     *
     * @return фигура или null
     */
    public Piece capturedPiece() {
        return capturedPiece;
    }

    Piece movingPiece() {
        return movingPiece;
    }

    Position from() {
        return from;
    }

    Position to() {
        return to;
    }

    Piece pieceAfterMove() {
        return pieceAfterMove;
    }
}
