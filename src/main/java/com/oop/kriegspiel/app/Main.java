package com.oop.kriegspiel.app;

import com.oop.kriegspiel.config.AppConfig;
import com.oop.kriegspiel.core.GameEngine;
import com.oop.kriegspiel.pieces.PlayerColor;
import com.oop.kriegspiel.ui.KriegspielSwingApp;

import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.Scanner;

/**
 * Точка входа.
 *
 *
 *
 * @code Хочу играть! [white|black|белые|черные] — интерактивный режим
 * {@code Я наблюдатель} — неинтерактивный режим (бот vs бот)
 *
 */
public final class Main {

    public static void main(String[] args) {
        AppConfig config = AppConfig.load();

        Scanner sc = new Scanner(System.in);
        System.out.println("Введите команду:\n" +
                "  Хочу играть! [white|black|белые|черные]\n" +
                "  Я наблюдатель");

        String line = sc.nextLine().trim();
        if (line.equalsIgnoreCase("Я наблюдатель")) {
            runObserver(config);
            return;
        }

        if (line.toLowerCase(Locale.ROOT).startsWith("хочу играть!")) {
            PlayerColor human = parseColorOrRandom(line);
            runInteractive(config, human);
            return;
        }

        System.out.println("Не понимаю команду. Пример: 'Хочу играть! white' или 'Я наблюдатель'.");
    }

    private static void runInteractive(AppConfig config, PlayerColor humanColor) {
        GameEngine engine = GameEngine.humanVsBot(config, humanColor, new com.oop.kriegspiel.bots.RandomBot());

        SwingUtilities.invokeLater(() -> {
            KriegspielSwingApp app = new KriegspielSwingApp(engine, humanColor);
            app.start();
        });
    }

    private static void runObserver(AppConfig config) {
        ObserverRunner.run(config);
    }

    private static PlayerColor parseColorOrRandom(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length < 3) {
            return Math.random() < 0.5 ? PlayerColor.WHITE : PlayerColor.BLACK;
        }
        String raw = parts[2].toLowerCase(Locale.ROOT);
        return switch (raw) {
            case "w", "white", "белые", "белый", "б" -> PlayerColor.WHITE;
            case "b", "black", "черные", "чёрные", "черный", "ч" -> PlayerColor.BLACK;
            default -> Math.random() < 0.5 ? PlayerColor.WHITE : PlayerColor.BLACK;
        };
    }
}
