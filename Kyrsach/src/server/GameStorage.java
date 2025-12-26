package server;

import model.Game;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс для сохранения и загрузки игр в файловой системе
 */
public class GameStorage {
    private static final String SAVE_DIR = "saved_games";

    /**
     * Конструктор создает директорию для сохранений, если её нет
     */
    public GameStorage() {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Сохраняет игру в файл
     * @param sessionId идентификатор сессии
     * @param game игра для сохранения
     * @throws IOException если произошла ошибка записи
     */
    public void saveGame(String sessionId, Game game) throws IOException {
        String filename = SAVE_DIR + File.separator + sessionId + ".dat";

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(game);
        }
    }

    /**
     * Загружает игру из файла
     * @param sessionId идентификатор сессии
     * @return загруженная игра или null если файл не найден
     * @throws IOException если произошла ошибка чтения
     * @throws ClassNotFoundException если класс не найден при десериализации
     */
    public Game loadGame(String sessionId) throws IOException, ClassNotFoundException {
        String filename = SAVE_DIR + File.separator + sessionId + ".dat";
        File file = new File(filename);

        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            return (Game) ois.readObject();
        }
    }

    /**
     * Получает список всех сохраненных игр
     * @return список идентификаторов сессий
     */
    public List<String> getSavedGamesList() {
        List<String> games = new ArrayList<>();
        File dir = new File(SAVE_DIR);

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".dat"));
            if (files != null) {
                for (File file : files) {
                    String name = file.getName();
                    // Убираем расширение .dat
                    String sessionId = name.substring(0, name.length() - 4);
                    games.add(sessionId);
                }
            }
        }

        return games;
    }

    /**
     * Удаляет сохраненную игру
     * @param sessionId идентификатор сессии
     * @return true если игра удалена, false иначе
     */
    public boolean deleteGame(String sessionId) {
        String filename = SAVE_DIR + File.separator + sessionId + ".dat";
        File file = new File(filename);
        return file.exists() && file.delete();
    }
}