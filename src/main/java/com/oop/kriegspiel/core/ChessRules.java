package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила шахмат, используемые как "рефери" в Кригшпиле.
 *
 * Неполные правила: нет рокировки и взятия на проходе. Пешка превращается в ферзя.
 */
public final class ChessRules {

    /**
     * Возвращает список всех легальных ходов заданного цвета.
     *
     * @param state состояние
     * @param color цвет
     * @return список легальных ходов
     */
    public List<Move> legalMoves(GameState state, PlayerColor color) {
        List<Move> legal = new ArrayList<>();
        Board board = state.board();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position from = new Position(row, col);
                Piece piece = board.get(from);
                if (piece == null || piece.color() != color) {
                    continue;
                }

                for (Position to : piece.pseudoLegalTargets(board)) {
                    Move move = new Move(from, to, null);
                    if (isMoveLegal(board, move, color)) {
                        // Автопревращение: если пешка дошла до последней линии.
                        if (piece.type() == PieceType.PAWN && isPromotionRank(to, color)) {
                            legal.add(new Move(from, to, PieceType.QUEEN));
                        } else {
                            legal.add(move);
                        }
                    }
                }
            }
        }

        return legal;
    }

    /**
     * Проверяет легальность хода в текущем положении.
     *
     * @param board доска
     * @param move ход
     * @param movingColor цвет ходящей стороны
     * @return true если ход легален
     */
    public boolean isMoveLegal(Board board, Move move, PlayerColor movingColor) {
        Piece piece = board.get(move.from());
        if (piece == null || piece.color() != movingColor) {
            return false;
        }

        // Проверка: цель в списке псевдолегальных.
        boolean matches = false;
        for (Position target : piece.pseudoLegalTargets(board)) {
            if (target.equals(move.to())) {
                matches = true;
                break;
            }
        }
        if (!matches) {
            return false;
        }

        Piece targetPiece = board.get(move.to());
        if (targetPiece != null && targetPiece.color() == movingColor) {
            return false;
        }

        // Временно применяем ход и проверяем шах своему королю.
        MoveExecution exec = board.applyMove(normalizePromotion(board, move, piece));
        boolean ok = !isInCheck(board, movingColor);
        board.undoMove(exec);

        return ok;
    }

    /**
     * Проверяет, находится ли король заданного цвета под шахом.
     *
     * @param board доска
     * @param kingColor цвет короля
     * @return true если шах
     */
    public boolean isInCheck(Board board, PlayerColor kingColor) {
        Position kingPos = findKing(board, kingColor);
        if (kingPos == null) {
            // На всякий случай: если короля нет, считаем это "шах".
            return true;
        }
        return isSquareAttacked(board, kingPos, kingColor.opposite());
    }

    /**
     * Ищет позицию короля заданного цвета.
     *
     * @param board доска
     * @param color цвет
     * @return позиция короля или null
     */
    public Position findKing(Board board, PlayerColor color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece p = board.get(pos);
                if (p != null && p.type() == PieceType.KING && p.color() == color) {
                    return pos;
                }
            }
        }
        return null;
    }

    /**
     * Проверяет, атакована ли клетка.
     *
     * @param board доска
     * @param square клетка
     * @param byColor атакующий цвет
     * @return true если атакована
     */
    public boolean isSquareAttacked(Board board, Position square, PlayerColor byColor) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece p = board.get(pos);
                if (p == null || p.color() != byColor) {
                    continue;
                }
                for (Position attacked : p.attackTargets(board)) {
                    if (attacked.equals(square)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isPromotionRank(Position pos, PlayerColor pawnColor) {
        return pawnColor == PlayerColor.WHITE ? pos.row() == 7 : pos.row() == 0;
    }

    private Move normalizePromotion(Board board, Move move, Piece movingPiece) {
        if (movingPiece.type() != PieceType.PAWN) {
            return move;
        }
        if (!isPromotionRank(move.to(), movingPiece.color())) {
            return new Move(move.from(), move.to(), null);
        }
        // Даже если клиент не указал promotion, по умолчанию ферзь.
        return new Move(move.from(), move.to(), move.promotion() != null ? move.promotion() : PieceType.QUEEN);
    }
}
