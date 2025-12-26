package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.Piece;
import com.oop.kriegspiel.pieces.PieceType;
import com.oop.kriegspiel.pieces.PlayerColor;
import com.oop.kriegspiel.pieces.Position;

/**
 * Рендерит доску в ASCII-виде для вывода в консоль.
 */
public final class BoardTextRenderer {

    private BoardTextRenderer() {
    }

    /**
     * Рендерит полное состояние доски (все фигуры видны).
     *
     * @param board доска
     * @return строка с доской
     */
    public static String renderFull(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("   a b c d e f g h\n");
        for (int r = 7; r >= 0; r--) {
            sb.append(r + 1).append("  ");
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(new Position(r, c));
                if (p == null) {
                    sb.append(". ");
                } else {
                    char ch = symbol(p);
                    sb.append(ch).append(' ');
                }
            }
            sb.append(' ').append(r + 1).append('\n');
        }
        sb.append("   a b c d e f g h");
        return sb.toString();
    }

    private static char symbol(Piece p) {
        char ch = switch (p.type()) {
            case PAWN -> 'P';
            case ROOK -> 'R';
            case KNIGHT -> 'N';
            case BISHOP -> 'B';
            case QUEEN -> 'Q';
            case KING -> 'K';
        };
        return p.color() == PlayerColor.WHITE ? ch : Character.toLowerCase(ch);
    }
}
