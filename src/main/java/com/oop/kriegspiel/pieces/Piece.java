package com.oop.kriegspiel.pieces;

import com.oop.kriegspiel.core.Board;

import java.util.List;

/**
 * Базовый класс шахматной фигуры.
 */
public abstract class Piece {

    /** Тип фигуры. */
    protected final PieceType type;

    /** Цвет фигуры. */
    protected final PlayerColor color;

    /** Текущая позиция на доске. */
    protected Position position;

    protected Piece(PieceType type, PlayerColor color, Position position) {
        this.type = type;
        this.color = color;
        this.position = position;
    }

    /**
     * Генерирует псевдолегальные цели (без учёта шаха своему королю).
     *
     * @param board доска
     * @return список клеток, куда фигура может пойти/побить
     */
    public abstract List<Position> pseudoLegalTargets(Board board);

    /**
     * Клетки, которые фигура атакует.
     *
     * <p>Для большинства фигур совпадает с {@link #pseudoLegalTargets(Board)},
     * но для пешки отличается: пешка атакует только по диагонали.</p>
     *
     * @param board доска
     * @return список атакуемых клеток
     */
    public List<Position> attackTargets(Board board) {
        return pseudoLegalTargets(board);
    }

    /**
     * Обновляет позицию фигуры (используется доской при выполнении хода).
     *
     * @param newPosition новая позиция
     */
    public void setPosition(Position newPosition) {
        this.position = newPosition;
    }

    /**
     * @return тип фигуры
     */
    public PieceType type() {
        return type;
    }

    /**
     * @return цвет фигуры
     */
    public PlayerColor color() {
        return color;
    }

    /**
     * @return текущая позиция
     */
    public Position position() {
        return position;
    }

    /**
     * Символ для отображения фигуры в UI.
     *
     * @return символ
     */
    public abstract String uiSymbol();
}
