package com.oop.kriegspiel.core;

import com.oop.kriegspiel.pieces.PlayerColor;

/**
 * Итог партии.
 */
public final class GameOutcome {

    /** Тип результата. */
    public enum Type {
        /** Игра продолжается. */
        ONGOING,
        /** Белые победили. */
        WHITE_WINS,
        /** Чёрные победили. */
        BLACK_WINS,
        /** Ничья. */
        DRAW
    }

    /** Тип результата. */
    private final Type type;

    /** Причина окончания (для вывода пользователю). */
    private final String reason;

    private GameOutcome(Type type, String reason) {
        this.type = type;
        this.reason = reason;
    }

    /**
     * @return текущий статус: игра продолжается
     */
    public static GameOutcome ongoing() {
        return new GameOutcome(Type.ONGOING, "");
    }

    /**
     * Создаёт результат: победа указанного цвета.
     *
     * @param winner победитель
     * @param reason причина
     * @return результат
     */
    public static GameOutcome win(PlayerColor winner, String reason) {
        return new GameOutcome(winner == PlayerColor.WHITE ? Type.WHITE_WINS : Type.BLACK_WINS, reason);
    }

    /**
     * Создаёт результат: ничья.
     *
     * @param reason причина
     * @return результат
     */
    public static GameOutcome draw(String reason) {
        return new GameOutcome(Type.DRAW, reason);
    }

    /**
     * @return тип результата
     */
    public Type type() {
        return type;
    }

    /**
     * @return причина окончания
     */
    public String reason() {
        return reason;
    }

    /**
     * @return true, если игра уже завершена
     */
    public boolean isFinished() {
        return type != Type.ONGOING;
    }

    /**
     * @return true, если игра продолжается
     */
    public boolean isOngoing() {
        return type == Type.ONGOING;
    }
}
