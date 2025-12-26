package com.oop.kriegspiel.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Читает настройки приложения из {@code app.properties} (в {@code src/main/resources}).
 */
public final class AppConfig {

    /** Путь к файлу настроек внутри classpath. */
    private static final String RESOURCE_PATH = "/app.properties";

    /** Загруженные свойства. */
    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    /**
     * Загружает настройки из ресурсов.
     *
     * Если файл не найден или содержит ошибочные значения, используются значения по умолчанию.
     *
     * @return объект конфигурации
     */
    public static AppConfig load() {
        Properties p = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream(RESOURCE_PATH)) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException ignored) {
            // Будут использованы значения по умолчанию.
        }
        return new AppConfig(p);
    }

    /**
     * Таймаут партии в секундах.
     *
     * @return число секунд до окончания таймера
     */
    public int timeoutSeconds() {
        return getInt("game.timeoutSeconds", 300);
    }

    /**
     * Задержка между ходами в режиме наблюдателя.
     *
     * @return задержка в миллисекундах
     */
    public int observerThinkDelayMs() {
        return getInt("observer.thinkDelayMs", 700);
    }

    /**
     * Максимум полуходов (plies) в режиме наблюдателя.
     *
     * @return предел полуходов
     */
    public int observerMaxPlies() {
        return getInt("observer.maxPlies", 500);
    }

    private int getInt(String key, int defaultValue) {
        String raw = properties.getProperty(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
