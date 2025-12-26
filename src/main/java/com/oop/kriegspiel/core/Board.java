package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.*;

/**
 * Шахматная доска 8x8.
 */
public final class Board {

    /** Клетки доски; null означает пустую клетку. */
    private final Piece[][] squares = new Piece[8][8];

    /**
     * Возвращает фигуру на клетке.
     *
     * @param pos позиция
     * @return фигура или null
     */
    public Piece get(Position pos) {
        if (pos == null || !pos.isValid()) {
            return null;
        }
        return squares[pos.row()][pos.col()];
    }

    /**
     * Ставит фигуру на клетку (может быть null - очистить).
     *
     * @param pos позиция
     * @param piece фигура (может быть null)
     */
    public void set(Position pos, Piece piece) {
        if (pos == null || !pos.isValid()) {
            return;
        }
        squares[pos.row()][pos.col()] = piece;
        if (piece != null) {
            piece.setPosition(pos);
        }
    }

    /**
     * Инициализирует стартовую позицию шахмат.
     */
    public void initializeStandard() {
        // Очистка
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                squares[r][c] = null;
            }
        }

        PieceType[] back = {
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };

        for (int c = 0; c < 8; c++) {
            set(new Position(1, c), PieceFactory.create(PieceType.PAWN, PlayerColor.WHITE, new Position(1, c)));
            set(new Position(6, c), PieceFactory.create(PieceType.PAWN, PlayerColor.BLACK, new Position(6, c)));

            set(new Position(0, c), PieceFactory.create(back[c], PlayerColor.WHITE, new Position(0, c)));
            set(new Position(7, c), PieceFactory.create(back[c], PlayerColor.BLACK, new Position(7, c)));
        }
    }

    /**
     * Ищет короля заданного цвета.
     *
     * @param color цвет
     * @return позиция короля или null
     */
    public Position findKing(PlayerColor color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = squares[r][c];
                if (p != null && p.type() == PieceType.KING && p.color() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

    /**
     * Применяет ход на доске.
     *
     * <p>Метод не проверяет легальность хода; это задача правил.</p>
     *
     * @param move ход
     * @return объект для отката (undo)
     */
    public MoveExecution applyMove(Move move) {
        Piece moving = get(move.from());
        Piece captured = get(move.to());

        // Удаляем с клетки from.
        set(move.from(), null);

        // Превращение пешки: заменяем фигуру на новую.
        Piece pieceAfterMove = moving;
        if (move.promotion() != null) {
            pieceAfterMove = PieceFactory.create(move.promotion(), moving.color(), move.to());
        }
        set(move.to(), pieceAfterMove);

        return new MoveExecution(move, moving, captured, move.from(), move.to(), pieceAfterMove);
    }

    /**
     * Откатывает ранее применённый ход.
     *
     * @param execution объект, полученный из {@link #applyMove(Move)}
     */
    public void undoMove(MoveExecution execution) {
        if (execution == null) {
            return;
        }

        // Восстанавливаем фигуры.
        set(execution.to(), execution.capturedPiece());
        set(execution.from(), execution.movingPiece());
    }
}
