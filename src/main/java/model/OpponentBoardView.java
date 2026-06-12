package model;

public interface OpponentBoardView {
    CellAction getCell(int row, int col);
    boolean hasDamagedShip();
}
