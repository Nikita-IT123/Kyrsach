package test;

import model.Game;

/**
 * Простой тест для проверки работы модели Game
 */
public class TestGame {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТ МОДЕЛИ GAME ===\n");

        // Создаем игру
        Game game = new Game();
        System.out.println("1. Создана новая игра (решенное состояние):");
        game.printBoard();

        // Перемешиваем
        game.shuffle();
        System.out.println("2. После перемешивания:");
        game.printBoard();

        // Пытаемся сделать ход
        int emptyRow = game.getEmptyRow();
        int emptyCol = game.getEmptyCol();
        System.out.println("3. Пустая клетка находится на: [" + emptyRow + "," + emptyCol + "]\n");

        // Ищем соседнюю фишку
        int[][] board = game.getBoard();

        // Пробуем переместить фишку сверху
        if (emptyRow > 0) {
            int tileRow = emptyRow - 1;
            int tileCol = emptyCol;
            int tileValue = board[tileRow][tileCol];

            System.out.println("4. Пытаемся переместить фишку сверху:");
            System.out.println("   Фишка: [" + tileRow + "," + tileCol + "] со значением " + tileValue);

            boolean success = game.makeMove(tileRow, tileCol, true);
            System.out.println("   Результат: " + (success ? "УСПЕХ" : "НЕУДАЧА"));

            if (success) {
                System.out.println("\n5. После хода:");
                game.printBoard();
                System.out.println("   Новая позиция пустой клетки: [" + game.getEmptyRow() + "," + game.getEmptyCol() + "]");
                System.out.println("   Количество ходов: " + game.getMoves());
            }
        } else if (emptyRow < 3) {
            // Пробуем снизу
            int tileRow = emptyRow + 1;
            int tileCol = emptyCol;
            int tileValue = board[tileRow][tileCol];

            System.out.println("4. Пытаемся переместить фишку снизу:");
            System.out.println("   Фишка: [" + tileRow + "," + tileCol + "] со значением " + tileValue);

            boolean success = game.makeMove(tileRow, tileCol, true);
            System.out.println("   Результат: " + (success ? "УСПЕХ" : "НЕУДАЧА"));

            if (success) {
                System.out.println("\n5. После хода:");
                game.printBoard();
                System.out.println("   Новая позиция пустой клетки: [" + game.getEmptyRow() + "," + game.getEmptyCol() + "]");
                System.out.println("   Количество ходов: " + game.getMoves());
            }
        }

        // Пробуем невалидный ход
        System.out.println("\n6. Пытаемся сделать невалидный ход (дальняя фишка [0,0]):");
        boolean invalidMove = game.makeMove(0, 0, true);
        System.out.println("   Результат: " + (invalidMove ? "УСПЕХ (БАГ!)" : "НЕУДАЧА (правильно)"));

        System.out.println("\n=== ТЕСТ ЗАВЕРШЕН ===");
    }
}