package domain;

import domain.enums.CellAction;

public interface OpponentBoardView {
    CellAction getCell(int row, int col);
    boolean hasDamagedShip();
}
