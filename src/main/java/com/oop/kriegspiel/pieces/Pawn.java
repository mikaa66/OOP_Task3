package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Пешка.
 *
 * <p>Реализованы: обычные ходы, двойной ход с начальной позиции, взятие по диагонали.
 * Превращение выполняется движком автоматически, когда пешка достигает последней горизонтали.</p>
 */
public final class Pawn extends Piece {

    public Pawn(PlayerColor color, Position position) {
        super(PieceType.PAWN, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> targets = new ArrayList<>();

        int dir = (color == PlayerColor.WHITE) ? 1 : -1;
        int startRow = (color == PlayerColor.WHITE) ? 1 : 6;

        // 1) Вперёд на 1
        Position one = new Position(position.row() + dir, position.col());
        if (one.isValid() && board.get(one) == null) {
            targets.add(one);

            // 2) Вперёд на 2 с начальной позиции (если клетка между ними пустая)
            Position two = new Position(position.row() + 2 * dir, position.col());
            if (position.row() == startRow && two.isValid() && board.get(two) == null) {
                targets.add(two);
            }
        }

        // 3) Взятия по диагонали
        Position left = new Position(position.row() + dir, position.col() - 1);
        if (left.isValid()) {
            Piece p = board.get(left);
            if (p != null && p.color() != color) {
                targets.add(left);
            }
        }
        Position right = new Position(position.row() + dir, position.col() + 1);
        if (right.isValid()) {
            Piece p = board.get(right);
            if (p != null && p.color() != color) {
                targets.add(right);
            }
        }

        return targets;
    }

    @Override
    public List<Position> attackTargets(Board board) {
        List<Position> attacks = new ArrayList<>();
        int dir = (color == PlayerColor.WHITE) ? 1 : -1;

        Position left = new Position(position.row() + dir, position.col() - 1);
        if (left.isValid()) {
            attacks.add(left);
        }

        Position right = new Position(position.row() + dir, position.col() + 1);
        if (right.isValid()) {
            attacks.add(right);
        }

        return attacks;
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "\u2659" : "\u265F"; // ♙ / ♟
    }
}
