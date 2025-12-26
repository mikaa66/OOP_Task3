package com.oop.kriegspiel.app;

import com.oop.kriegspiel.bots.RandomBot;
import com.oop.kriegspiel.config.AppConfig;
import com.oop.kriegspiel.core.BoardTextRenderer;
import com.oop.kriegspiel.core.GameEngine;
import com.oop.kriegspiel.core.TurnResult;

/**
 * Режим наблюдателя: бот против бота в консоли.
 */
public final class ObserverRunner {

    private ObserverRunner() {
    }

    /**
     * Запускает игру бот vs бот.
     *
     * @param config настройки
     */
    public static void run(AppConfig config) {
        GameEngine engine = GameEngine.botVsBot(config, new RandomBot(), new RandomBot());

        System.out.println("=== РЕЖИМ НАБЛЮДАТЕЛЯ (бот vs бот) ===");
        System.out.println("Таймер: " + config.timeoutSeconds() + " сек");
        System.out.println();
        System.out.println(BoardTextRenderer.renderFull(engine.state().board()));

        int plies = 0;
        while (engine.state().outcome().isOngoing()) {
            if (plies++ >= config.observerMaxPlies()) {
                System.out.println("Достигнут предел ходов (observer.maxPlies). Ничья.");
                break;
            }

            TurnResult step = engine.playBotMove();
            System.out.println(step.message());
            System.out.println(BoardTextRenderer.renderFull(engine.state().board()));

            try {
                Thread.sleep(config.observerThinkDelayMs());
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("=== ИТОГ ===");
        System.out.println(engine.state().outcome().type() + (engine.state().outcome().reason().isBlank() ? "" : ": " + engine.state().outcome().reason()));
    }
}
