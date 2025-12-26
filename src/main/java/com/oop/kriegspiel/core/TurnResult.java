package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.PlayerColor;

/**
 * Результат попытки сделать ход (человеком или ботом).
 */
public final class TurnResult {

    /** Успех выполнения хода. */
    private final boolean success;

    /** Сообщение "от рефери" (для UI/консоли). */
    private final String message;

    /** Кто сделал ход. */
    private final PlayerColor actor;

    /** Какой ход был сделан (null, если ход не выполнен). */
    private final Move move;

    /** Текущий итог партии после обработки хода. */
    private final GameOutcome outcome;

    public TurnResult(boolean success, String message, PlayerColor actor, Move move, GameOutcome outcome) {
        this.success = success;
        this.message = message;
        this.actor = actor;
        this.move = move;
        this.outcome = outcome;
    }

    /**
     * @return true, если ход успешно применён
     */
    public boolean success() {
        return success;
    }

    /**
     * @return текст для отображения
     */
    public String message() {
        return message;
    }

    /**
     * @return сторона, которая делала ход
     */
    public PlayerColor actor() {
        return actor;
    }

    /**
     * @return ход или null
     */
    public Move move() {
        return move;
    }

    /**
     * @return состояние результата
     */
    public GameOutcome outcome() {
        return outcome;
    }
}
