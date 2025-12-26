package com.oop.kriegspiel.pieces;

import java.util.Objects;

/**
 * Координата клетки на доске.
 *
 * <p>Хранится в виде (row, col) с нулевыми индексами:
 * row=0 соответствует 1-й горизонтали, col=0 соответствует файлу 'a'.</p>
 */
public final class Position {

    /** Строка (0..7). */
    private final int row;

    /** Столбец (0..7). */
    private final int col;

    /**
     * Создаёт позицию по координатам.
     *
     * @param row строка (0..7)
     * @param col столбец (0..7)
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Создаёт позицию из шахматной нотации, например {@code e2}.
     *
     * @param notation нотация вида [a-h][1-8]
     * @throws IllegalArgumentException если формат неверный
     */
    public Position(String notation) {
        Objects.requireNonNull(notation, "notation");
        String n = notation.trim().toLowerCase();
        if (n.length() != 2) {
            throw new IllegalArgumentException("Invalid notation: " + notation);
        }
        char file = n.charAt(0);
        char rank = n.charAt(1);
        this.col = file - 'a';
        this.row = rank - '1';
        if (!isValid()) {
            throw new IllegalArgumentException("Invalid notation: " + notation);
        }
    }

    /**
     * Проверяет, что позиция находится на доске 8x8.
     *
     * @return {@code true}, если позиция валидна
     */
    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    /**
     * Возвращает позицию со смещением.
     *
     * @param dRow смещение по строке
     * @param dCol смещение по столбцу
     * @return новая позиция
     */
    public Position add(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    /**
     * Преобразует позицию в нотацию, например {@code e2}.
     *
     * @return строка нотации
     */
    public String toNotation() {
        return "" + (char) ('a' + col) + (row + 1);
    }

    @Override
    public String toString() {
        return toNotation();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position position = (Position) o;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    /**
     * Строка позиции.
     *
     * @return row (0..7)
     */
    public int row() {
        return row;
    }

    /**
     * Столбец позиции.
     *
     * @return col (0..7)
     */
    public int col() {
        return col;
    }
}
