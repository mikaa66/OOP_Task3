package com.oop.kriegspiel.bots;

import com.oop.kriegspiel.core.ChessRules;
import com.oop.kriegspiel.core.GameState;
import com.oop.kriegspiel.core.Move;
import com.oop.kriegspiel.pieces.PlayerColor;

import java.util.List;
import java.util.Random;

/**
 * Простой бот: выбирает случайный легальный ход.
 */
public final class RandomBot implements Bot {

    /** Генератор случайных чисел. */
    private final Random random = new Random();

    @Override
    public Move chooseMove(GameState state, PlayerColor color, ChessRules rules) {
        List<Move> moves = rules.legalMoves(state, color);
        if (moves.isEmpty()) {
            return null;
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
