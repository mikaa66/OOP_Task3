package com.oop.kriegspiel.bots;

import com.oop.kriegspiel.core.ChessRules;
import com.oop.kriegspiel.core.GameState;
import com.oop.kriegspiel.core.Move;
import com.oop.kriegspiel.pieces.PlayerColor;

/**
 * Интерфейс бота, который выбирает следующий ход.
 */
public interface Bot {

    /**
     * Выбирает ход для заданного цвета.
     *
     * @param state текущее состояние
     * @param color цвет, который должен походить
     * @param rules рефери (для генерации легальных ходов)
     * @return выбранный ход или null, если ходов нет
     */
    Move chooseMove(GameState state, PlayerColor color, ChessRules rules);
}
