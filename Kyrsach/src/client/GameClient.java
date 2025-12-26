package client;

import model.Game;
import model.Move;
import protocol.Message;
import protocol.MessageType;

import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Клиентская часть приложения (сетевое взаимодействие)
 */
public class GameClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5555;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private GameController controller;
    private boolean connected;
    private String sessionId;

    public GameClient(GameController controller) {
        this.controller = controller;
        this.connected = false;
    }

    /**
     * Подключается к серверу
     */
    public boolean connect() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            connected = true;

            // Запускаем поток для приема сообщений от сервера
            Thread listenerThread = new Thread(new ServerListener());
            listenerThread.setDaemon(true);
            listenerThread.start();

            System.out.println("Подключено к серверу " + SERVER_HOST + ":" + SERVER_PORT);
            return true;

        } catch (IOException e) {
            System.err.println("Ошибка подключения к серверу: " + e.getMessage());
            connected = false;
            return false;
        }
    }

    /**
     * Отключается от сервера
     */
    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("Отключено от сервера");
        } catch (IOException e) {
            System.err.println("Ошибка отключения: " + e.getMessage());
        }
    }

    /**
     * Отправляет сообщение на сервер
     */
    private void sendMessage(Message message) {
        if (!connected) {
            System.err.println("Нет подключения к серверу");
            return;
        }

        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Ошибка отправки сообщения: " + e.getMessage());
            connected = false;
        }
    }

    /**
     * Запрашивает новую игру
     */
    public void requestNewGame() {
        sendMessage(new Message(MessageType.NEW_GAME, null));
    }

    /**
     * Отправляет ход на сервер
     */
    public void sendMove(int row, int col) {
        sendMessage(new Message(MessageType.MOVE, new Move(row, col)));
    }

    /**
     * Запрашивает перемешивание
     */
    public void requestShuffle() {
        sendMessage(new Message(MessageType.SHUFFLE, null));
    }

    /**
     * Запрашивает сохранение игры
     */
    public void requestSaveGame() {
        sendMessage(new Message(MessageType.SAVE_GAME, null));
    }

    /**
     * Запрашивает загрузку игры
     */
    public void requestLoadGame(String sessionId) {
        sendMessage(new Message(MessageType.LOAD_GAME, sessionId));
    }

    /**
     * Запрашивает список сохраненных игр
     */
    public void requestSavedGamesList() {
        sendMessage(new Message(MessageType.GET_SAVED_GAMES, null));
    }

    public boolean isConnected() {
        return connected;
    }

    public String getSessionId() {
        return sessionId;
    }

    /**
     * Внутренний класс для прослушивания сообщений от сервера
     */
    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                while (connected) {
                    Message message = (Message) in.readObject();
                    handleServerMessage(message);
                }
            } catch (EOFException e) {
                System.out.println("Сервер закрыл соединение");
                connected = false;
            } catch (IOException | ClassNotFoundException e) {
                if (connected) {
                    System.err.println("Ошибка чтения от сервера: " + e.getMessage());
                    connected = false;
                }
            }
        }

        /**
         * Обрабатывает сообщения от сервера
         */
        private void handleServerMessage(Message message) {
            System.out.println("Получено от сервера: " + message);

            switch (message.getType()) {
                case SUCCESS:
                    if (sessionId == null) {
                        // Первое сообщение - это наш session ID
                        sessionId = (String) message.getData();
                        System.out.println("Получен Session ID: " + sessionId);
                    } else {
                        controller.showMessage("Успех: " + message.getData());
                    }
                    break;

                case GAME_STATE:
                    Game game = (Game) message.getData();
                    controller.updateGameState(game);
                    break;

                case MOVE_RESULT:
                    Game updatedGame = (Game) message.getData();
                    controller.updateGameState(updatedGame);
                    break;

                case GAME_WON:
                    Game wonGame = (Game) message.getData();
                    controller.updateGameState(wonGame);
                    controller.showWinMessage(wonGame);
                    break;

                case ERROR:
                    controller.showError((String) message.getData());
                    break;

                case SAVED_GAMES_LIST:
                    @SuppressWarnings("unchecked")
                    List<String> games = (List<String>) message.getData();
                    controller.showSavedGamesList(games);
                    break;

                default:
                    System.err.println("Неизвестный тип сообщения: " + message.getType());
            }
        }
    }
}