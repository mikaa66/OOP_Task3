package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Слон.
 */
public final class Bishop extends Piece {

    public Bishop(PlayerColor color, Position position) {
        super(PieceType.BISHOP, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> targets = new ArrayList<>();
        addRay(board, targets, 1, 1);
        addRay(board, targets, 1, -1);
        addRay(board, targets, -1, 1);
        addRay(board, targets, -1, -1);
        return targets;
    }

    private void addRay(Board board, List<Position> targets, int dr, int dc) {
        int r = position.row() + dr;
        int c = position.col() + dc;
        while (r >= 0 && r < 8 && c >= 0 && c < 8) {
            Position p = new Position(r, c);
            Piece at = board.get(p);
            if (at == null) {
                targets.add(p);
            } else {
                if (at.color() != color) {
                    targets.add(p);
                }
                break;
            }
            r += dr;
            c += dc;
        }
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "\u2657" : "\u265D";
    }
}
