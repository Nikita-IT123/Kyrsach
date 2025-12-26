package client;

import model.Game;

import javax.swing.*;
import java.util.List;

/**
 * Контроллер (Controller) в паттерне MVC
 * Связывает представление (View) и модель (Model через сетевое взаимодействие)
 */
public class GameController {
    private GameView view;
    private GameClient client;
    private Game currentGame;
    private Timer timeUpdateTimer;
    private boolean emptyTileSelected;
    private int selectedEmptyRow;
    private int selectedEmptyCol;

    public GameController() {
        client = new GameClient(this);
        view = new GameView(this);
        emptyTileSelected = false;

        // Таймер для обновления времени каждую секунду
        timeUpdateTimer = new Timer(1000, e -> updateTimeDisplay());
    }

    /**
     * Запускает приложение
     */
    public void start() {
        view.setVisible(true);

        // Подключаемся к серверу
        if (client.connect()) {
            view.updateStatus("Подключено к серверу");
            view.setControlsEnabled(true);
            // Автоматически создаем новую игру
            newGame();
        } else {
            view.showError("Не удалось подключиться к серверу.\n" +
                    "Убедитесь, что сервер запущен на localhost:5555");
            view.updateStatus("Ошибка подключения");
            view.setControlsEnabled(false);
        }

        // Добавляем обработчик закрытия окна
        view.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cleanup();
            }
        });
    }

    /**
     * Обрабатывает нажатие на клетку
     */
    public void handleTileClick(int row, int col) {
        if (currentGame == null) {
            System.out.println("Игра не начата!");
            return;
        }

        int[][] board = currentGame.getBoard();

        // Если кликнули на пустую клетку
        if (board[row][col] == 0) {
            if (!emptyTileSelected) {
                // Выбираем пустую клетку
                emptyTileSelected = true;
                selectedEmptyRow = row;
                selectedEmptyCol = col;
                view.highlightEmptyTile(row, col, true);
                view.updateStatus("Выберите соседнюю фишку для обмена");
                System.out.println("Выбрана пустая клетка [" + row + "," + col + "]");
            } else {
                // Отменяем выбор
                emptyTileSelected = false;
                view.highlightEmptyTile(selectedEmptyRow, selectedEmptyCol, false);
                view.updateStatus("Подключено к серверу");
                System.out.println("Выбор отменен");
            }
        } else {
            // Кликнули на фишку с цифрой
            if (emptyTileSelected) {
                // Проверяем, что фишка рядом с выбранной пустой клеткой
                int rowDiff = Math.abs(row - selectedEmptyRow);
                int colDiff = Math.abs(col - selectedEmptyCol);

                if ((rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)) {
                    // Отправляем ход на сервер
                    System.out.println("Обмениваем пустую клетку [" + selectedEmptyRow + "," + selectedEmptyCol + "] с фишкой [" + row + "," + col + "]");
                    client.sendMove(row, col);
                    emptyTileSelected = false;
                    view.highlightEmptyTile(selectedEmptyRow, selectedEmptyCol, false);
                } else {
                    view.showMessage("Выберите фишку, соседнюю с пустой клеткой!");
                    System.out.println("Фишка [" + row + "," + col + "] не рядом с пустой клеткой");
                }
            } else {
                // Пытаемся переместить фишку напрямую (классический способ)
                System.out.println("Попытка прямого хода: клик на фишку [" + row + "," + col + "]");
                client.sendMove(row, col);
            }
        }
    }

    /**
     * Создает новую игру
     */
    public void newGame() {
        client.requestNewGame();
        timeUpdateTimer.start();
    }

    /**
     * Перемешивает игру
     */
    public void shuffle() {
        client.requestShuffle();
        timeUpdateTimer.restart();
    }

    /**
     * Сохраняет игру
     */
    public void saveGame() {
        if (currentGame == null) {
            view.showMessage("Нет игры для сохранения");
            return;
        }
        client.requestSaveGame();
    }

    /**
     * Загружает игру
     */
    public void loadGame() {
        client.requestSavedGamesList();
    }

    /**
     * Обновляет состояние игры (вызывается клиентом при получении данных от сервера)
     */
    public void updateGameState(Game game) {
        System.out.println("=== GameController: Получено новое состояние игры ===");
        System.out.println("Ходов: " + game.getMoves());
        System.out.println("Пустая клетка: [" + game.getEmptyRow() + "," + game.getEmptyCol() + "]");

        this.currentGame = game;

        // Сбрасываем выбор пустой клетки при обновлении
        emptyTileSelected = false;

        // Обновляем представление
        SwingUtilities.invokeLater(() -> {
            System.out.println("GameController: Обновляем UI в EDT потоке");
            int[][] board = game.getBoard();
            System.out.println("Доска для отображения:");
            for (int i = 0; i < 4; i++) {
                System.out.print("  ");
                for (int j = 0; j < 4; j++) {
                    System.out.print(String.format("%3d ", board[i][j]));
                }
                System.out.println();
            }

            view.updateBoard(board);
            view.updateMoves(game.getMoves());
            view.updateTime(game.getElapsedTime());
            view.updateStatus("Подключено к серверу");
        });
    }

    /**
     * Показывает сообщение о победе
     */
    public void showWinMessage(Game game) {
        timeUpdateTimer.stop();

        SwingUtilities.invokeLater(() -> {
            view.showWinDialog(game.getMoves(), game.getElapsedTime());
        });
    }

    /**
     * Показывает список сохраненных игр
     */
    public void showSavedGamesList(List<String> games) {
        SwingUtilities.invokeLater(() -> {
            String selected = view.showLoadDialog(games);
            if (selected != null) {
                client.requestLoadGame(selected);
                timeUpdateTimer.restart();
            }
        });
    }

    /**
     * Показывает ошибку
     */
    public void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            view.showError(message);
        });
    }

    /**
     * Показывает сообщение
     */
    public void showMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            view.showMessage(message);
        });
    }

    /**
     * Обновляет отображение времени
     */
    private void updateTimeDisplay() {
        if (currentGame != null) {
            view.updateTime(currentGame.getElapsedTime());
        }
    }

    /**
     * Очистка ресурсов при закрытии
     */
    private void cleanup() {
        timeUpdateTimer.stop();
        client.disconnect();
    }

    /**
     * Точка входа в клиентское приложение
     */
    public static void main(String[] args) {
        // Устанавливаем look and feel системы
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запускаем приложение в потоке Swing
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController();
            controller.start();
        });
    }
}