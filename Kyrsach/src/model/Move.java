package model;

import java.io.Serializable;

/**
 * Класс представляет ход в игре
 */
public class Move implements Serializable {
    private static final long serialVersionUID = 1L;

    private int row;
    private int col;

    public Move(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public String toString() {
        return "Move[" + row + "," + col + "]";
    }
}