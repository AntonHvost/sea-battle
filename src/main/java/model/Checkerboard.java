package model;

import config.GameConstant;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Checkerboard {

    private CellAction[][] board;
    private List<Ship> ships;
    public Checkerboard() {
        this.board = new CellAction[GameConstant.BOARD_SIZE][GameConstant.BOARD_SIZE];
        this.ships = new ArrayList<>();
        for (int i = 0; i < GameConstant.BOARD_SIZE; i++) {
            for (int j = 0; j < GameConstant.BOARD_SIZE; j++) {
                board[i][j] =  CellAction.EMPTY;
            }
        }
    }

    public void addShip(Ship ship) {
        this.ships.add(ship);
    }

    public CellAction getCell(int row, int col) {
        return board[row][col];
    }

    public void setCell(int row, int col, CellAction cellAction) {
        board[row][col] = cellAction;
    }

    public boolean isAliveShips() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
    }


}
