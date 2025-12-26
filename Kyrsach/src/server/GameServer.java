package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Серверное приложение для игры "Пятнашки"
 * Обрабатывает подключения клиентов в многопоточном режиме
 */
public class GameServer {
    private static final int PORT = 5555;
    private ServerSocket serverSocket;
    private GameStorage storage;
    private boolean running;

    public GameServer() {
        storage = new GameStorage();
        running = false;
    }

    /**
     * Запускает сервер
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("Сервер запущен на порту " + PORT);
            System.out.println("Ожидание подключений клиентов...");

            while (running) {
                try {
                    // Ожидаем подключения клиента
                    Socket clientSocket = serverSocket.accept();

                    // Создаем обработчик для клиента и запускаем в отдельном потоке
                    ClientHandler handler = new ClientHandler(clientSocket, storage);
                    Thread clientThread = new Thread(handler);
                    clientThread.start();

                } catch (IOException e) {
                    if (running) {
                        System.err.println("Ошибка принятия соединения: " + e.getMessage());
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Не удалось запустить сервер: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }

    /**
     * Останавливает сервер
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("Сервер остановлен");
            }
        } catch (IOException e) {
            System.err.println("Ошибка остановки сервера: " + e.getMessage());
        }
    }

    /**
     * Точка входа в серверное приложение
     */
    public static void main(String[] args) {
        GameServer server = new GameServer();

        // Добавляем обработчик завершения для корректной остановки сервера
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nПолучен сигнал завершения...");
            server.stop();
        }));

        server.start();
    }
}