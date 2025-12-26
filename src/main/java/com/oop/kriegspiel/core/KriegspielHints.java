package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Подсказки для игрока в Кригшпиле.
 *
 * Подсказки не раскрывают скрытые фигуры соперника: чужие фигуры считаются
 * "пустыми клетками" и не блокируют линии.
 */
public final class KriegspielHints {

    /**
     * Возвращает список клеток, куда игрок может попытаться сходить выбранной фигурой.
     *
     * @param board полная доска
     * @param from откуда
     * @param viewer цвет игрока
     * @return клетки назначения
     */
    public List<Position> hintTargets(Board board, Position from, PlayerColor viewer) {
        Piece piece = board.get(from);
        if (piece == null || piece.color() != viewer) {
            return List.of();
        }

        return switch (piece.type()) {
            case PAWN -> pawnHints(board, from, viewer);
            case KNIGHT -> jumpHints(board, from, viewer, new int[][]{
                    {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
                    {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
            });
            case KING -> jumpHints(board, from, viewer, new int[][]{
                    {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                    {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            });
            case ROOK -> rayHints(board, from, viewer, new int[][]{
                    {1, 0}, {-1, 0}, {0, 1}, {0, -1}
            });
            case BISHOP -> rayHints(board, from, viewer, new int[][]{
                    {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            });
            case QUEEN -> rayHints(board, from, viewer, new int[][]{
                    {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                    {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            });
        };
    }

    private List<Position> pawnHints(Board board, Position from, PlayerColor viewer) {
        List<Position> out = new ArrayList<>();
        int dir = viewer == PlayerColor.WHITE ? 1 : -1;
        int startRow = viewer == PlayerColor.WHITE ? 1 : 6;

        Position one = new Position(from.row() + dir, from.col());
        if (one.isValid() && visibleEmpty(board, one, viewer)) {
            out.add(one);
            Position two = new Position(from.row() + 2 * dir, from.col());
            if (from.row() == startRow && two.isValid() && visibleEmpty(board, two, viewer)) {
                out.add(two);
            }
        } else if (one.isValid()) {
            // В Кригшпиле пешка может попытаться пойти вперёд даже если там скрытая фигура.
            // Мы не проверяем наличие чужой фигуры.
            out.add(one);
        }

        // Диагонали (возможные взятия)
        Position d1 = new Position(from.row() + dir, from.col() + 1);
        Position d2 = new Position(from.row() + dir, from.col() - 1);
        if (d1.isValid() && !visibleOwn(board, d1, viewer)) out.add(d1);
        if (d2.isValid() && !visibleOwn(board, d2, viewer)) out.add(d2);

        return out;
    }

    private List<Position> rayHints(Board board, Position from, PlayerColor viewer, int[][] dirs) {
        List<Position> out = new ArrayList<>();
        for (int[] d : dirs) {
            int r = from.row();
            int c = from.col();
            while (true) {
                r += d[0];
                c += d[1];
                Position p = new Position(r, c);
                if (!p.isValid()) break;

                if (visibleOwn(board, p, viewer)) {
                    break; // свои фигуры блокируют
                }
                out.add(p);
            }
        }
        return out;
    }

    private List<Position> jumpHints(Board board, Position from, PlayerColor viewer, int[][] deltas) {
        List<Position> out = new ArrayList<>();
        for (int[] d : deltas) {
            Position p = new Position(from.row() + d[0], from.col() + d[1]);
            if (p.isValid() && !visibleOwn(board, p, viewer)) {
                out.add(p);
            }
        }
        return out;
    }

    private boolean visibleOwn(Board board, Position pos, PlayerColor viewer) {
        Piece p = board.get(pos);
        return p != null && p.color() == viewer;
    }

    private boolean visibleEmpty(Board board, Position pos, PlayerColor viewer) {
        // Чужие фигуры считаем "невидимыми", то есть не препятствуют подсказкам.
        return !visibleOwn(board, pos, viewer);
    }
}
