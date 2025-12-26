package com.oop.kriegspiel.ui;

import com.oop.kriegspiel.core.GameEngine;
import com.oop.kriegspiel.core.GameOutcome;
import com.oop.kriegspiel.core.Move;
import com.oop.kriegspiel.core.TurnResult;
import com.oop.kriegspiel.pieces.Piece;
import com.oop.kriegspiel.pieces.PlayerColor;
import com.oop.kriegspiel.pieces.Position;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Swing-интерфейс для интерактивного режима Кригшпиля.
 */
public final class KriegspielSwingApp {

    /** Движок игры. */
    private final GameEngine engine;

    /** Цвет игрока-человека. */
    private final PlayerColor humanColor;

    /** Ориентация доски в UI (чтобы у игрока его фигуры были "внизу"). */
    private final PlayerColor boardOrientation;

    /** Основное окно. */
    private JFrame frame;

    /** Метка таймера. */
    private JLabel timeLabel;

    /** Метка состояния/чья очередь. */
    private JLabel statusLabel;

    /** Текстовая область сообщений "от рефери". */
    private JTextArea logArea;

    /** Кнопки клеток. */
    private final JButton[][] cells = new JButton[8][8];

    /** Выбранная клетка "откуда". */
    private Position selectedFrom;

    /** Подсвеченные клетки. */
    private final Set<Position> highlighted = new HashSet<>();

    /**
     * @param engine движок игры
     * @param humanColor цвет игрока-человека
     */
    public KriegspielSwingApp(GameEngine engine, PlayerColor humanColor) {
        this.engine = engine;
        this.humanColor = humanColor;
        this.boardOrientation = humanColor;
    }

    /** Создаёт окно и показывает UI. */
    public void start() {
        SwingUtilities.invokeLater(this::buildAndShow);
    }

    private void buildAndShow() {
        frame = new JFrame("Кригшпиль (шахматы)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(8, 8, 8, 8));

        statusLabel = new JLabel();
        timeLabel = new JLabel();
        top.add(statusLabel, BorderLayout.WEST);
        top.add(timeLabel, BorderLayout.EAST);

        JPanel boardPanel = new JPanel(new GridLayout(8, 8));
        boardPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        for (int uiRow = 0; uiRow < 8; uiRow++) {
            for (int uiCol = 0; uiCol < 8; uiCol++) {
                JButton btn = new JButton();
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFocusPainted(false);
                btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 22f));
                btn.addActionListener(this::onCellClick);
                cells[uiRow][uiCol] = btn;
                boardPanel.add(btn);
            }
        }

        logArea = new JTextArea(8, 30);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new EmptyBorder(8, 8, 8, 8));

        frame.add(top, BorderLayout.NORTH);
        frame.add(boardPanel, BorderLayout.CENTER);
        frame.add(scroll, BorderLayout.SOUTH);

        // Таймер UI: обновляет время и следит за тайм-аутом.
        Timer uiTimer = new Timer(500, e -> {
            engine.tickTimer();
            refresh();
            if (engine.state().outcome().type() != GameOutcome.Type.ONGOING) {
                showGameOver(engine.state().outcome());
            }
        });
        uiTimer.start();

        refresh();
        log("Вы играете за: " + (humanColor == PlayerColor.WHITE ? "БЕЛЫХ" : "ЧЁРНЫХ"));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void onCellClick(ActionEvent e) {
        if (engine.state().outcome().type() != GameOutcome.Type.ONGOING) {
            return;
        }

        // Находим, какая кнопка нажата.
        JButton src = (JButton) e.getSource();
        int uiRow = -1;
        int uiCol = -1;
        outer:
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (cells[r][c] == src) {
                    uiRow = r;
                    uiCol = c;
                    break outer;
                }
            }
        }
        if (uiRow < 0) {
            return;
        }

        Position boardPos = uiToBoard(uiRow, uiCol);

        if (engine.state().sideToMove() != humanColor) {
            log("Сейчас ход соперника...");
            return;
        }

        if (selectedFrom == null) {
            Piece p = engine.state().board().get(boardPos);
            if (p == null || p.color() != humanColor) {
                log("Выберите свою фигуру.");
                return;
            }
            selectedFrom = boardPos;
            highlighted.clear();
            List<Position> hintTargets = engine.hintTargets(selectedFrom, humanColor);
            highlighted.addAll(hintTargets);
            refresh();
            return;
        }

        // Второй клик: пытаемся сделать ход.
        Move move = new Move(selectedFrom, boardPos, null);
        TurnResult human = engine.tryHumanMove(move);
        log(human.message());

        selectedFrom = null;
        highlighted.clear();
        refresh();

        if (!human.success()) {
            return;
        }

        if (engine.state().outcome().type() != GameOutcome.Type.ONGOING) {
            showGameOver(engine.state().outcome());
            return;
        }

        // Ход бота.
        TurnResult bot = engine.playBotMove();
        log(bot.message());
        refresh();

        if (engine.state().outcome().type() != GameOutcome.Type.ONGOING) {
            showGameOver(engine.state().outcome());
        }
    }

    private void refresh() {
        statusLabel.setText("Ход: " + engine.state().sideToMove());
        timeLabel.setText("Осталось: " + formatSeconds(engine.remainingSeconds()));

        for (int uiRow = 0; uiRow < 8; uiRow++) {
            for (int uiCol = 0; uiCol < 8; uiCol++) {
                Position pos = uiToBoard(uiRow, uiCol);
                JButton btn = cells[uiRow][uiCol];

                boolean dark = (uiRow + uiCol) % 2 == 1;
                Color base = dark ? new Color(165, 117, 80) : new Color(240, 217, 181);
                Color hi = new Color(255, 241, 118);
                Color sel = new Color(129, 212, 250);

                if (pos.equals(selectedFrom)) {
                    btn.setBackground(sel);
                } else if (highlighted.contains(pos)) {
                    btn.setBackground(hi);
                } else {
                    btn.setBackground(base);
                }

                Piece piece = engine.state().board().get(pos);
                // Кригшпиль: чужие фигуры скрыты.
                if (piece != null && piece.color() == humanColor) {
                    btn.setText(piece.uiSymbol());
                } else {
                    btn.setText("");
                }
            }
        }
    }

    private Position uiToBoard(int uiRow, int uiCol) {
        // Если игрок играет белыми: его фигуры на нижней стороне (row=0 внизу). UI сверху показывает row=7.
        // Если игрок играет чёрными: доску разворачиваем.
        if (boardOrientation == PlayerColor.WHITE) {
            int boardRow = 7 - uiRow;
            int boardCol = uiCol;
            return new Position(boardRow, boardCol);
        }
        // BLACK: поворот на 180 градусов.
        int boardRow = uiRow;
        int boardCol = 7 - uiCol;
        return new Position(boardRow, boardCol);
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showGameOver(GameOutcome outcome) {
        String text = "Игра окончена: " + outcome.type() + "\n" + outcome.reason();
        JOptionPane.showMessageDialog(frame, text, "Конец игры", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String formatSeconds(long seconds) {
        long m = seconds / 60;
        long s = seconds % 60;
        return String.format("%02d:%02d", m, s);
    }
}
