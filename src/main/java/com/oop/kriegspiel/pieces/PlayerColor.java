package com.oop.kriegspiel.pieces;

/**
 * Цвет стороны: белые или чёрные.
 */
public enum PlayerColor {
    /** Белые. */
    WHITE,
    /** Чёрные. */
    BLACK;

    /**
     * Возвращает противоположный цвет.
     *
     * @return противоположный цвет
     */
    public PlayerColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
