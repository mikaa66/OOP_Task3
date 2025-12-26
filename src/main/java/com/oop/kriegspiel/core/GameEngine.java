package com.oop.kriegspiel.core;

import com.oop.kriegspiel.bots.Bot;
import com.oop.kriegspiel.config.AppConfig;
import com.oop.kriegspiel.pieces.Piece;
import com.oop.kriegspiel.pieces.PlayerColor;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Движок партии: хранит состояние, применяет правила и запускает ботов.
 */
public final class GameEngine {

    /** Режим запуска (нужен для поведения таймера по ТЗ). */
    public enum Mode {
        /** Игрок против бота. */
        HUMAN_VS_BOT,
        /** Бот против бота (наблюдатель). */
        BOT_VS_BOT
    }

    /** Настройки приложения. */
    private final AppConfig config;

    /** Правила (рефери). */
    private final ChessRules rules = new ChessRules();

    /** Подсказки для UI в Кригшпиле. */
    private final KriegspielHints hints = new KriegspielHints();

    /** Состояние игры. */
    private final GameState state;

    /** Бот белых (null если белыми играет человек). */
    private final Bot whiteBot;

    /** Бот чёрных (null если чёрными играет человек). */
    private final Bot blackBot;

    /** Режим работы. */
    private final Mode mode;

    /** Цвет человека, если есть (null в режиме наблюдателя). */
    private final PlayerColor humanColor;

    private GameEngine(AppConfig config, Mode mode, PlayerColor humanColor, Bot whiteBot, Bot blackBot) {
        this.config = config;
        this.mode = mode;
        this.humanColor = humanColor;
        this.whiteBot = whiteBot;
        this.blackBot = blackBot;
        this.state = GameState.newStandardGame();
    }

    /**
     * Создаёт движок для режима "человек против бота".
     *
     * @param config настройки
     * @param humanColor цвет игрока
     * @param bot бот для стороны соперника
     * @return движок
     */
    public static GameEngine humanVsBot(AppConfig config, PlayerColor humanColor, Bot bot) {
        Bot white = (humanColor == PlayerColor.WHITE) ? null : bot;
        Bot black = (humanColor == PlayerColor.BLACK) ? null : bot;
        return new GameEngine(config, Mode.HUMAN_VS_BOT, humanColor, white, black);
    }

    /**
     * Создаёт движок для режима "бот против бота".
     *
     * @param config настройки
     * @param whiteBot бот белых
     * @param blackBot бот чёрных
     * @return движок
     */
    public static GameEngine botVsBot(AppConfig config, Bot whiteBot, Bot blackBot) {
        return new GameEngine(config, Mode.BOT_VS_BOT, null, whiteBot, blackBot);
    }

    /**
     * @return текущее состояние партии
     */
    public GameState state() {
        return state;
    }

    /**
     * @return подсказки для UI
     */
    public KriegspielHints hints() {
        return hints;
    }

    /**
     * Сколько секунд осталось до таймаута.
     *
     * @return число секунд, не меньше 0
     */
    public long remainingSeconds() {
        long timeout = config.timeoutSeconds();
        long elapsed = Duration.between(state.startInstant(), Instant.now()).toSeconds();
        long remaining = timeout - elapsed;
        return Math.max(0, remaining);
    }

    /**
     * Проверяет таймер и (если нужно) завершает игру согласно ТЗ.
     */
    public void tickTimer() {
        if (!state.outcome().isOngoing()) {
            return;
        }
        if (remainingSeconds() > 0) {
            return;
        }

        if (mode == Mode.BOT_VS_BOT) {
            state.setOutcome(GameOutcome.draw("Таймаут: ничья"));
        } else {
            // В одиночной игре по ТЗ: проигрыш.
            PlayerColor winner = humanColor.opposite();
            state.setOutcome(GameOutcome.win(winner, "Таймаут: игрок проиграл"));
        }
    }

    /**
     * Делает ход человека. Если ход незаконен, возвращает {@code success=false}.
     *
     * @param move ход
     * @return результат
     */
    public TurnResult tryHumanMove(Move move) {
        tickTimer();
        if (!state.outcome().isOngoing()) {
            return new TurnResult(false, "Игра уже окончена: " + state.outcome().reason(), humanColor, null, state.outcome());
        }
        if (humanColor == null) {
            return new TurnResult(false, "В этом режиме человек не ходит.", null, null, state.outcome());
        }
        if (state.sideToMove() != humanColor) {
            return new TurnResult(false, "Сейчас ходит соперник.", humanColor, null, state.outcome());
        }
        return applyMoveInternal(move, humanColor);
    }

    /**
     * Делает один полуход бота, если сейчас ход бота.
     *
     * @return результат
     */
    public TurnResult playBotMove() {
        tickTimer();
        if (!state.outcome().isOngoing()) {
            return new TurnResult(false, "Игра уже окончена: " + state.outcome().reason(), state.sideToMove(), null, state.outcome());
        }

        PlayerColor side = state.sideToMove();
        Bot bot = (side == PlayerColor.WHITE) ? whiteBot : blackBot;
        if (bot == null) {
            return new TurnResult(false, "Сейчас ходит человек.", side, null, state.outcome());
        }

        List<Move> legal = rules.legalMoves(state, side);
        if (legal.isEmpty()) {
            updateOutcomeIfTerminal();
            return new TurnResult(false, "Ходов нет.", side, null, state.outcome());
        }

        Move chosen = bot.chooseMove(state, side, rules);
        if (chosen == null) {
            // Если бот по какой-то причине не выбрал ход, берём первый.
            chosen = legal.get(0);
        }
        return applyMoveInternal(chosen, side);
    }

    /**
     * Возвращает подсказочные клетки ("куда можно попробовать") для выбранной фигуры.
     *
     * @param from откуда
     * @param viewer цвет игрока (наблюдателя)
     * @return список клеток
     */
    public List<com.oop.kriegspiel.pieces.Position> hintTargets(com.oop.kriegspiel.pieces.Position from, PlayerColor viewer) {
        return hints.hintTargets(state.board(), from, viewer);
    }

    private TurnResult applyMoveInternal(Move move, PlayerColor actor) {
        tickTimer();
        if (!state.outcome().isOngoing()) {
            return new TurnResult(false, "Игра уже окончена: " + state.outcome().reason(), actor, null, state.outcome());
        }

        if (move == null) {
            return new TurnResult(false, "Пустой ход.", actor, null, state.outcome());
        }

        if (!rules.isMoveLegal(state.board(), move, actor)) {
            return new TurnResult(false, "Нелегальный ход: " + move, actor, null, state.outcome());
        }

        MoveExecution exec = state.board().applyMove(move);
        Piece captured = exec.capturedPiece();

        StringBuilder msg = new StringBuilder();
        msg.append(actor).append(" ходит ").append(move.from()).append(" -> ").append(move.to());
        if (captured != null) {
            msg.append(" | ВЗЯТИЕ на ").append(move.to());
        }

        // Переключаем очередь хода.
        state.switchSideToMove();

        // Сообщаем шах стороне, которая теперь должна ходить.
        PlayerColor nowToMove = state.sideToMove();
        if (rules.isInCheck(state.board(), nowToMove)) {
            msg.append(" | ШАХ ").append(nowToMove);
        }

        updateOutcomeIfTerminal();
        tickTimer();

        return new TurnResult(true, msg.toString(), actor, move, state.outcome());
    }

    private void updateOutcomeIfTerminal() {
        if (!state.outcome().isOngoing()) {
            return;
        }

        PlayerColor side = state.sideToMove();
        List<Move> legal = rules.legalMoves(state, side);
        if (!legal.isEmpty()) {
            return;
        }

        if (rules.isInCheck(state.board(), side)) {
            state.setOutcome(GameOutcome.win(side.opposite(), "Мат"));
        } else {
            state.setOutcome(GameOutcome.draw("Пат"));
        }
    }
}
