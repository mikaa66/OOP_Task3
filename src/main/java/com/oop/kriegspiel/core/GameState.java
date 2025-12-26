package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.PlayerColor;

import java.time.Instant;

/**
 * Текущее состояние партии.
 */
public final class GameState {

    /** Доска (полное состояние; в Кригшпиле UI скрывает часть информации). */
    private final Board board;

    /** Чья очередь ходить. */
    private PlayerColor sideToMove;

    /** Время запуска партии (для таймера). */
    private final Instant startInstant;

    /** Текущий итог партии. */
    private GameOutcome outcome;

    public GameState(Board board, PlayerColor sideToMove, Instant startInstant) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.startInstant = startInstant;
        this.outcome = GameOutcome.ongoing();
    }

    /**
     * Создаёт стандартную стартовую позицию.
     *
     * @return состояние игры
     */
    public static GameState newStandardGame() {
        Board b = new Board();
        b.initializeStandard();
        return new GameState(b, PlayerColor.WHITE, Instant.now());
    }

    /**
     * @return доска
     */
    public Board board() {
        return board;
    }

    /**
     * @return цвет, который должен ходить
     */
    public PlayerColor sideToMove() {
        return sideToMove;
    }

    /**
     * Переключает очередь хода.
     */
    public void switchSideToMove() {
        sideToMove = sideToMove.opposite();
    }

    /**
     * @return время старта партии
     */
    public Instant startInstant() {
        return startInstant;
    }

    /**
     * @return результат партии
     */
    public GameOutcome outcome() {
        return outcome;
    }

    /**
     * Устанавливает итог партии.
     *
     * @param outcome итог
     */
    public void setOutcome(GameOutcome outcome) {
        this.outcome = outcome;
    }
}
