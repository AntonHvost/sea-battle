package service;

import config.GameConstant;
import model.*;

import java.util.Map;
import java.util.Random;

import static util.RenderGameUtil.clearConsole;
import static util.RenderGameUtil.printBoard;

public class PlacementService {
    private final Random random = new Random();

    public boolean placeShipsManual(Checkerboard board, Integer row, Integer col, Integer size, Direction dir) {
        if(isPlacedShip(row,col,size,dir,board)) {
            Ship ship = new Ship(size, dir, row, col);
            placeShip(board,ship,dir);
            return true;
        }
        return false;
    }

    public void placeShipsAuto(Checkerboard board) {
        GameConstant.INITIAL_SHIP_COUNT.entrySet().stream()
                .sorted(Map.Entry.<ShipType, Integer>comparingByKey().reversed())
                .forEach(entry -> {
                    int shipSize = GameConstant.INITIAL_SHIP_SIZE.get(entry.getKey());
                    int shipCount = entry.getValue();
                    for (int i = 0; i < shipCount; i++) {
                        boolean placed = false;
                        int attempts = 0;
                        while (!placed && attempts < 1000) {
                            int row = random.nextInt(GameConstant.BOARD_SIZE);
                            int col = random.nextInt(GameConstant.BOARD_SIZE);
                            Direction dir = random.nextBoolean() ? Direction.VERTICAL : Direction.HORIZONTAL;
                            if(isPlacedShip(row,col,shipSize,dir,board)) {
                                placeShip(board, new Ship(shipSize, dir,row,col),dir);
                                placed = true;
                            }
                            attempts++;
                        }
                        if (!placed) {
                            throw new RuntimeException("Не удалось разместить корабль размера " + shipSize + ". Попробуйте очистить поле.");
                        }
                    }
                });
    }

    private void placeShip(Checkerboard board, Ship ship, Direction dir) {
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
