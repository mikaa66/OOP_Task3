package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Король.
 */
public final class King extends Piece {

    public King(PlayerColor color, Position position) {
        super(PieceType.KING, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> out = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                Position to = new Position(position.row() + dr, position.col() + dc);
                if (!to.isValid()) {
                    continue;
                }
                Piece target = board.get(to);
                if (target == null || target.color() != color) {
                    out.add(to);
                }
            }
        }
        return out;
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "\u2654" : "\u265A";
    }
}
