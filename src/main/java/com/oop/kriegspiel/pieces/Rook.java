package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.ArrayList;
import java.util.List;

/**
 * Ладья.
 */
public final class Rook extends Piece {

    public Rook(PlayerColor color, Position position) {
        super(PieceType.ROOK, color, position);
    }

    @Override
    public List<Position> pseudoLegalTargets(Board board) {
        List<Position> targets = new ArrayList<>();
        addRay(board, targets, 1, 0);
        addRay(board, targets, -1, 0);
        addRay(board, targets, 0, 1);
        addRay(board, targets, 0, -1);
        return targets;
    }

    private void addRay(Board board, List<Position> targets, int dr, int dc) {
        Position p = new Position(position.row() + dr, position.col() + dc);
        while (p.isValid()) {
            Piece other = board.get(p);
            if (other == null) {
                targets.add(p);
            } else {
                if (other.color() != this.color) {
                    targets.add(p);
                }
                break;
            }
            p = new Position(p.row() + dr, p.col() + dc);
        }
    }

    @Override
    public String uiSymbol() {
        return color == PlayerColor.WHITE ? "♖" : "♜";
    }
}
