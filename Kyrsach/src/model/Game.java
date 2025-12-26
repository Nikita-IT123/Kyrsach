package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Модель игры "Пятнашки"
 * Реализует бизнес-логику игры
 */
public class Game implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int SIZE = 4;

    private int[][] board;
    private int emptyRow;
    private int emptyCol;
    private int moves;
    private long startTime;

    /**
     * Конструктор создает новую игру
     */
    public Game() {
        board = new int[SIZE][SIZE];
        initializeBoard();
        startTime = System.currentTimeMillis();
        moves = 0;
    }

    /**
     * Инициализирует доску в решенном состоянии
     */
    private void initializeBoard() {
        int value = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = value++;
            }
        }
        board[SIZE - 1][SIZE - 1] = 0; // Пустая клетка
        emptyRow = SIZE - 1;
        emptyCol = SIZE - 1;
    }

    /**
     * Перемешивает доску случайным образом (с гарантией решаемости)
     */
    public void shuffle() {
        Random random = new Random();
        // Делаем 1000 случайных ходов для перемешивания
        for (int i = 0; i < 1000; i++) {
            List<int[]> possibleMoves = getPossibleMovesForShuffle();
            if (!possibleMoves.isEmpty()) {
                int[] move = possibleMoves.get(random.nextInt(possibleMoves.size()));
                // При перемешивании просто меняем фишки местами без проверки
                int targetRow = move[0];
                int targetCol = move[1];
                board[emptyRow][emptyCol] = board[targetRow][targetCol];
                board[targetRow][targetCol] = 0;
                emptyRow = targetRow;
                emptyCol = targetCol;
            }
        }
        moves = 0; // Сбрасываем счетчик ходов после перемешивания
        startTime = System.currentTimeMillis();
    }

    /**
     * Получает список фишек, соседних с пустой клеткой (для перемешивания)
     */
    private List<int[]> getPossibleMovesForShuffle() {
        List<int[]> moves = new ArrayList<>();
        // Вверх
        if (emptyRow > 0) {
            moves.add(new int[]{emptyRow - 1, emptyCol});
        }
        // Вниз
        if (emptyRow < SIZE - 1) {
            moves.add(new int[]{emptyRow + 1, emptyCol});
        }
        // Влево
        if (emptyCol > 0) {
            moves.add(new int[]{emptyRow, emptyCol - 1});
        }
        // Вправо
        if (emptyCol < SIZE - 1) {
            moves.add(new int[]{emptyRow, emptyCol + 1});
        }
        return moves;
    }

    /**
     * Выполняет ход
     * @param row строка фишки, которую нужно переместить на пустое место
     * @param col столбец фишки, которую нужно переместить на пустое место
     * @param countMove учитывать ли ход в счетчике
     * @return true если ход возможен, false иначе
     */
    public boolean makeMove(int row, int col, boolean countMove) {
        System.out.println("Попытка хода: фишка [" + row + "," + col + "], значение=" + board[row][col]);
        System.out.println("Пустая клетка находится на [" + emptyRow + "," + emptyCol + "]");

        // Проверяем валидность хода
        if (!isValidMove(row, col)) {
            System.out.println("Ход невозможен!");
            return false;
        }

        // Перемещаем фишку на пустое место
        board[emptyRow][emptyCol] = board[row][col];
        board[row][col] = 0;

        // Обновляем позицию пустой клетки
        emptyRow = row;
        emptyCol = col;

        if (countMove) {
            moves++;
        }

        System.out.println("Ход выполнен! Новая позиция пустой клетки: [" + emptyRow + "," + emptyCol + "]");
        return true;
    }

    /**
     * Проверяет, возможен ли ход
     * Фишка может быть перемещена, если она находится рядом с пустой клеткой
     */
    public boolean isValidMove(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            System.out.println("Координаты вне границ");
            return false;
        }

        // Нельзя "переместить" пустую клетку саму на себя
        if (board[row][col] == 0) {
            System.out.println("Это пустая клетка - нельзя переместить");
            return false;
        }

        // Фишка должна быть соседней с пустой клеткой
        int rowDiff = Math.abs(row - emptyRow);
        int colDiff = Math.abs(col - emptyCol);

        boolean isAdjacent = (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
        System.out.println("Проверка соседства: rowDiff=" + rowDiff + ", colDiff=" + colDiff + ", isAdjacent=" + isAdjacent);

        return isAdjacent;
    }

    /**
     * Проверяет, решена ли головоломка
     */
    public boolean isSolved() {
        int value = 1;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (i == SIZE - 1 && j == SIZE - 1) {
                    return board[i][j] == 0;
                }
                if (board[i][j] != value++) {
                    return false;
                }
            }
        }
        return true;
    }

    // Геттеры
    public int[][] getBoard() {
        // Возвращаем копию доски для инкапсуляции
        int[][] copy = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, SIZE);
        }
        return copy;
    }

    public int getSize() {
        return SIZE;
    }

    public int getMoves() {
        return moves;
    }

    public long getElapsedTime() {
        return (System.currentTimeMillis() - startTime) / 1000;
    }

    public int getEmptyRow() {
        return emptyRow;
    }

    public int getEmptyCol() {
        return emptyCol;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Ходов: ").append(moves).append(", Пустая клетка: [")
                .append(emptyRow).append(",").append(emptyCol).append("]\n");
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                sb.append(String.format("%3d ", board[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * Выводит текущее состояние доски в консоль (для отладки)
     */
    public void printBoard() {
        System.out.println("=== Состояние доски ===");
        System.out.println(this.toString());
        System.out.println("=====================");
    }
}