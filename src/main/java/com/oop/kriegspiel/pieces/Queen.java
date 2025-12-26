package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Ферзь.
 */
public final class Queen extends Piece {

    public Queen(PlayerColor color, Position position) {
        super(PieceType.QUEEN, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> targets = new ArrayList<>();
        addRay(board, targets, 1, 0);
        addRay(board, targets, -1, 0);
        addRay(board, targets, 0, 1);
        addRay(board, targets, 0, -1);
        addRay(board, targets, 1, 1);
        addRay(board, targets, 1, -1);
        addRay(board, targets, -1, 1);
        addRay(board, targets, -1, -1);
        return targets;
    }

    private void addRay(Board board, List<Position> out, int dr, int dc) {
        int r = position.row() + dr;
        int c = position.col() + dc;
        while (true) {
            Position p = new Position(r, c);
            if (!p.isValid()) {
                return;
            }
            Piece other = board.get(p);
            if (other == null) {
                out.add(p);
            } else {
                if (other.color() != this.color) {
                    out.add(p);
                }
                return;
            }
            r += dr;
            c += dc;
        }
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "\u2655" : "\u265B";
    }
}
