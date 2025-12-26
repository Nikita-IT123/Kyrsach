package server;

import model.Game;
import model.Move;
import protocol.Message;
import protocol.MessageType;

import java.io.*;
import java.net.Socket;
import java.util.UUID;

/**
 * Класс обрабатывает запросы одного клиента в отдельном потоке
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private GameStorage storage;
    private Game currentGame;
    private String sessionId;
    private boolean running;

    public ClientHandler(Socket socket, GameStorage storage) {
        this.socket = socket;
        this.storage = storage;
        this.running = true;
        this.sessionId = UUID.randomUUID().toString();
    }

    @Override
    public void run() {
        try {
            // Создаем потоки ввода-вывода
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            System.out.println("Клиент подключен: " + socket.getInetAddress() +
                    " [SessionID: " + sessionId + "]");

            // Отправляем клиенту его session ID
            sendMessage(new Message(MessageType.SUCCESS, sessionId));

            // Обрабатываем сообщения от клиента
            while (running) {
                Message message = (Message) in.readObject();
                handleMessage(message);
            }

        } catch (EOFException e) {
            System.out.println("Клиент отключился: " + sessionId);
        } catch (Exception e) {
            System.err.println("Ошибка обработки клиента: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }

    /**
     * Обрабатывает сообщение от клиента
     */
    private void handleMessage(Message message) {
        try {
            System.out.println("Получено сообщение: " + message);

            switch (message.getType()) {
                case NEW_GAME:
                    handleNewGame();
                    break;

                case MOVE:
                    handleMove((Move) message.getData());
                    break;

                case SHUFFLE:
                    handleShuffle();
                    break;

                case SAVE_GAME:
                    handleSaveGame();
                    break;

                case LOAD_GAME:
                    handleLoadGame((String) message.getData());
                    break;

                case GET_SAVED_GAMES:
                    handleGetSavedGames();
                    break;

                default:
                    sendMessage(new Message(MessageType.ERROR,
                            "Неизвестный тип сообщения"));
            }
        } catch (Exception e) {
            System.err.println("Ошибка обработки сообщения: " + e.getMessage());
            e.printStackTrace();
            sendMessage(new Message(MessageType.ERROR, e.getMessage()));
        }
    }

    /**
     * Создает новую игру
     */
    private void handleNewGame() {
        currentGame = new Game();
        currentGame.shuffle();
        System.out.println("=== Создана новая игра ===");
        currentGame.printBoard();

        // ВАЖНО: создаем копию объекта для сериализации
        sendMessage(new Message(MessageType.GAME_STATE, cloneGame(currentGame), sessionId));
    }

    /**
     * Создает глубокую копию игры для отправки
     */
    private Game cloneGame(Game original) {
        try {
            // Используем сериализацию для создания полной копии
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            java.io.ObjectOutputStream oos = new java.io.ObjectOutputStream(bos);
            oos.writeObject(original);
            oos.flush();

            java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(bos.toByteArray());
            java.io.ObjectInputStream ois = new java.io.ObjectInputStream(bis);
            return (Game) ois.readObject();
        } catch (Exception e) {
            System.err.println("Ошибка клонирования игры: " + e.getMessage());
            // Если клонирование не удалось, возвращаем оригинал
            return original;
        }
    }

    /**
     * Обрабатывает ход игрока
     */
    private void handleMove(Move move) {
        System.out.println("=== ClientHandler: Обработка хода ===");
        if (currentGame == null) {
            System.out.println("ОШИБКА: Игра не начата");
            sendMessage(new Message(MessageType.ERROR, "Игра не начата"));
            return;
        }

        System.out.println("Состояние ДО хода:");
        currentGame.printBoard();

        boolean success = currentGame.makeMove(move.getRow(), move.getCol(), true);

        System.out.println("Результат хода: " + (success ? "УСПЕХ" : "НЕУДАЧА"));

        if (success) {
            System.out.println("Состояние ПОСЛЕ хода:");
            currentGame.printBoard();

            // Проверяем, не выиграл ли игрок
            if (currentGame.isSolved()) {
                System.out.println("ИГРА ВЫИГРАНА!");
                sendMessage(new Message(MessageType.GAME_WON, cloneGame(currentGame), sessionId));
            } else {
                System.out.println("Отправляем обновленное состояние клиенту");
                // ВАЖНО: отправляем копию
                Game gameCopy = cloneGame(currentGame);
                System.out.println("Проверка копии перед отправкой:");
                gameCopy.printBoard();
                sendMessage(new Message(MessageType.MOVE_RESULT, gameCopy, sessionId));
            }
        } else {
            System.out.println("Ход невозможен - отправляем ошибку");
            sendMessage(new Message(MessageType.ERROR, "Невозможный ход"));
        }
        System.out.println("=== Обработка хода завершена ===\n");
    }

    /**
     * Перемешивает игру
     */
    private void handleShuffle() {
        if (currentGame == null) {
            currentGame = new Game();
        }
        currentGame.shuffle();
        System.out.println("=== Игра перемешана ===");
        currentGame.printBoard();
        sendMessage(new Message(MessageType.GAME_STATE, cloneGame(currentGame), sessionId));
    }

    /**
     * Сохраняет текущую игру
     */
    private void handleSaveGame() {
        if (currentGame == null) {
            sendMessage(new Message(MessageType.ERROR, "Нет игры для сохранения"));
            return;
        }

        try {
            storage.saveGame(sessionId, currentGame);
            sendMessage(new Message(MessageType.SUCCESS,
                    "Игра сохранена [ID: " + sessionId + "]"));
        } catch (IOException e) {
            sendMessage(new Message(MessageType.ERROR,
                    "Ошибка сохранения: " + e.getMessage()));
        }
    }

    /**
     * Загружает сохраненную игру
     */
    private void handleLoadGame(String loadSessionId) {
        try {
            Game game = storage.loadGame(loadSessionId);
            if (game == null) {
                sendMessage(new Message(MessageType.ERROR,
                        "Сохранение не найдено"));
            } else {
                currentGame = game;
                sessionId = loadSessionId;
                System.out.println("=== Загружена игра ===");
                currentGame.printBoard();
                sendMessage(new Message(MessageType.GAME_STATE, cloneGame(currentGame), sessionId));
            }
        } catch (IOException | ClassNotFoundException e) {
            sendMessage(new Message(MessageType.ERROR,
                    "Ошибка загрузки: " + e.getMessage()));
        }
    }

    /**
     * Отправляет список сохраненных игр
     */
    private void handleGetSavedGames() {
        sendMessage(new Message(MessageType.SAVED_GAMES_LIST,
                storage.getSavedGamesList()));
    }

    /**
     * Отправляет сообщение клиенту
     */
    private void sendMessage(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Ошибка отправки сообщения: " + e.getMessage());
        }
    }

    /**
     * Закрывает соединение
     */
    private void closeConnection() {
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("Соединение закрыто: " + sessionId);
        } catch (IOException e) {
            System.err.println("Ошибка закрытия соединения: " + e.getMessage());
        }
    }
}