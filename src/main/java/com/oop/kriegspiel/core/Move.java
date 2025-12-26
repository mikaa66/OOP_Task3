package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.PieceType;
import com.oop.kriegspiel.pieces.Position;

import java.util.Objects;

/**
 * Ход: из одной клетки в другую.
 */
public final class Move {

    /** Откуда идёт фигура. */
    private final Position from;

    /** Куда идёт фигура. */
    private final Position to;

    /** Тип превращения (только для пешки); может быть {@code null}. */
    private final PieceType promotion;

    /**
     * Создаёт обычный ход без превращения.
     *
     * @param from начальная клетка
     * @param to целевая клетка
     */
    public Move(Position from, Position to) {
        this(from, to, null);
    }

    /**
     * Создаёт ход.
     *
     * @param from начальная клетка
     * @param to целевая клетка
     * @param promotion тип превращения или {@code null}
     */
    public Move(Position from, Position to, PieceType promotion) {
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.promotion = promotion;
    }

    /**
     * @return начальная клетка
     */
    public Position from() {
        return from;
    }

    /**
     * @return целевая клетка
     */
    public Position to() {
        return to;
    }

    /**
     * @return тип превращения или {@code null}
     */
    public PieceType promotion() {
        return promotion;
    }

    @Override
    public String toString() {
        return from + " -> " + to + (promotion != null ? "=" + promotion : "");
    }
}
