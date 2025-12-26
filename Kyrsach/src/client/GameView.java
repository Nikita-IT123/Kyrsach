package client;

import model.Game;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;

/**
 * Представление (View) в паттерне MVC
 * Отвечает за отображение пользовательского интерфейса
 */
public class GameView extends JFrame {
    private static final int TILE_SIZE = 80;
    private static final int BOARD_SIZE = 4;

    private JButton[][] tiles;
    private JLabel movesLabel;
    private JLabel timeLabel;
    private JLabel statusLabel;
    private JButton newGameButton;
    private JButton shuffleButton;
    private JButton saveButton;
    private JButton loadButton;
    private JPanel boardPanel;

    private GameController controller;

    public GameView(GameController controller) {
        this.controller = controller;
        initializeUI();
    }

    /**
     * Инициализирует пользовательский интерфейс
     */
    private void initializeUI() {
        setTitle("Пятнашки - Client-Server");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Создаем панель с игровым полем
        createBoardPanel();

        // Создаем панель с информацией
        createInfoPanel();

        // Создаем панель с кнопками управления
        createControlPanel();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * Создает панель с игровым полем
     */
    private void createBoardPanel() {
        boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(BOARD_SIZE, BOARD_SIZE, 2, 2));
        boardPanel.setBackground(Color.DARK_GRAY);
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tiles = new JButton[BOARD_SIZE][BOARD_SIZE];

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                final int row = i;
                final int col = j;

                JButton tile = new JButton();
                tile.setPreferredSize(new Dimension(TILE_SIZE, TILE_SIZE));
                tile.setFont(new Font("Arial", Font.BOLD, 24));
                tile.setFocusPainted(false);

                tile.addActionListener(e -> controller.handleTileClick(row, col));

                tiles[i][j] = tile;
                boardPanel.add(tile);
            }
        }

        add(boardPanel, BorderLayout.CENTER);
    }

    /**
     * Создает панель с информацией
     */
    private void createInfoPanel() {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(3, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        movesLabel = new JLabel("Ходов: 0", SwingConstants.CENTER);
        movesLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        timeLabel = new JLabel("Время: 0 сек", SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        statusLabel = new JLabel("Подключение к серверу...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        statusLabel.setForeground(Color.BLUE);

        infoPanel.add(movesLabel);
        infoPanel.add(timeLabel);
        infoPanel.add(statusLabel);

        add(infoPanel, BorderLayout.NORTH);
    }

    /**
     * Создает панель с кнопками управления
     */
    private void createControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        newGameButton = new JButton("Новая игра");
        newGameButton.addActionListener(e -> controller.newGame());

        shuffleButton = new JButton("Перемешать");
        shuffleButton.addActionListener(e -> controller.shuffle());

        saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> controller.saveGame());

        loadButton = new JButton("Загрузить");
        loadButton.addActionListener(e -> controller.loadGame());

        controlPanel.add(newGameButton);
        controlPanel.add(shuffleButton);
        controlPanel.add(saveButton);
        controlPanel.add(loadButton);

        add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Подсвечивает или снимает подсветку с пустой клетки
     */
    public void highlightEmptyTile(int row, int col, boolean highlight) {
        JButton tile = tiles[row][col];
        if (highlight) {
            tile.setBackground(new Color(100, 200, 100));
            tile.setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
        } else {
            tile.setBackground(new Color(50, 50, 50));
            tile.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        }
    }

    /**
     * Обновляет отображение игровой доски
     */
    public void updateBoard(int[][] board) {
        System.out.println("=== GameView: Обновление доски ===");
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                int value = board[i][j];
                JButton tile = tiles[i][j];

                System.out.println("Клетка [" + i + "," + j + "] = " + value);

                if (value == 0) {
                    // Пустая клетка теперь видима и кликабельна
                    tile.setText("");
                    tile.setBackground(new Color(50, 50, 50));
                    tile.setEnabled(true);
                    tile.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
                } else {
                    tile.setText(String.valueOf(value));
                    tile.setBackground(new Color(220, 230, 240));
                    tile.setForeground(Color.BLACK);
                    tile.setEnabled(true);
                    tile.setBorder(BorderFactory.createRaisedBevelBorder());
                }
            }
        }
        System.out.println("=== Обновление доски завершено ===");
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    /**
     * Обновляет счетчик ходов
     */
    public void updateMoves(int moves) {
        movesLabel.setText("Ходов: " + moves);
    }

    /**
     * Обновляет таймер
     */
    public void updateTime(long seconds) {
        timeLabel.setText("Время: " + seconds + " сек");
    }

    /**
     * Обновляет статус
     */
    public void updateStatus(String status) {
        statusLabel.setText(status);
    }

    /**
     * Показывает сообщение о победе
     */
    public void showWinDialog(int moves, long time) {
        String message = String.format(
                "Поздравляем! Вы решили головоломку!\n\n" +
                        "Ходов: %d\nВремя: %d сек",
                moves, time);

        JOptionPane.showMessageDialog(this, message,
                "Победа!", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Показывает ошибку
     */
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Показывает информационное сообщение
     */
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Информация", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Показывает диалог выбора сохраненной игры
     */
    public String showLoadDialog(List<String> savedGames) {
        if (savedGames == null || savedGames.isEmpty()) {
            showMessage("Нет сохраненных игр");
            return null;
        }

        String[] options = savedGames.toArray(new String[0]);
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Выберите сохраненную игру:",
                "Загрузить игру",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        return selected;
    }

    /**
     * Включает/выключает кнопки управления
     */
    public void setControlsEnabled(boolean enabled) {
        newGameButton.setEnabled(enabled);
        shuffleButton.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        loadButton.setEnabled(enabled);
    }
}