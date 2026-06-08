package service;

import config.GameConstant;
import model.CellAction;
import model.Checkerboard;
import model.Direction;
import model.Ship;

import java.util.Random;

public class PlacementService {
    private final Random random = new Random();

    public boolean placeShipManual(Checkerboard board, Integer row, Integer col, Integer size, Direction dir) {
        if(isPlacedShip(row,col,size,dir,board)) {
            Ship ship = new Ship(size, dir, row, col);
            placeShip(board,ship,row,col,size,dir);
            return true;
        }
        return false;
    }

    private void placeShip(Checkerboard board, Ship ship, Integer row, Integer col, Integer size, Direction dir) {
        Integer endRow = dir == Direction.VERTICAL ? ship.getStartRow() + ship.getSize() - 1 : ship.getStartRow();
        Integer endCol = dir == Direction.HORIZONTAL ? ship.getStartCol() + ship.getSize() - 1 : ship.getStartCol();

        for(int i = ship.getStartRow(); i <= endRow; i++) {
            for(int j = ship.getStartCol(); j <= endCol; j++) {
                board.setCell(i,j,CellAction.SHIP);
            }
        }
        board.addShip(ship);
    }

    private boolean isPlacedShip(Integer row, Integer col, Integer size, Direction dir, Checkerboard board) {
        Integer endRow = dir == Direction.VERTICAL ? row + size - 1 : row;
        Integer endCol = dir == Direction.HORIZONTAL ? col + size - 1 : col;

        if(endRow >= GameConstant.BOARD_SIZE || endCol >= GameConstant.BOARD_SIZE) return false;

        for(int i = 0; i < GameConstant.BOARD_SIZE; i++) {
            for(int j = 0; j < GameConstant.BOARD_SIZE; j++) {
                if(i >= 0 && i < GameConstant.BOARD_SIZE && j >= 0 && j < size) {
                    if(board.getCell(row,col) != CellAction.EMPTY) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
