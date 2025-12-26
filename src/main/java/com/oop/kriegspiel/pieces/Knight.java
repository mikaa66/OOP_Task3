package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Конь.
 */
public final class Knight extends Piece {

    public Knight(PlayerColor color, Position position) {
        super(PieceType.KNIGHT, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> targets = new ArrayList<>();
        int[][] steps = {
                {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
                {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
        };
        for (int[] s : steps) {
            Position p = new Position(position.row() + s[0], position.col() + s[1]);
            if (!p.isValid()) {
                continue;
            }
            Piece occ = board.get(p);
            if (occ == null || occ.color() != color) {
                targets.add(p);
            }
        }
        return targets;
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "♘" : "♞";
    }
}
