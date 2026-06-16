package domain.model;

import config.GameConstant;
import domain.enums.CellAction;
import domain.OpponentBoardView;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Checkerboard implements OpponentBoardView {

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

    @Override
    public CellAction getCell(int row, int col) {
        return board[row][col];
    }

    public void setCell(int row, int col, CellAction cellAction) {
        board[row][col] = cellAction;
    }

    public boolean isAliveShips() {
        return ships.stream().anyMatch(ship -> !ship.isSunk());
    }

    @Override
    public boolean hasDamagedShip() {
        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                if (board[row][col] == CellAction.HIT) {
                    return true;
                }
            }
        }

        return false;
    }

}
