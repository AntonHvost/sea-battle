package service;

import config.GameConstant;
import domain.enums.CellAction;
import domain.enums.Direction;
import domain.model.Checkerboard;
import domain.model.Ship;
import ioc.annotiation.Component;

import java.util.Random;

@Component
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
                .sorted((first, second) -> Integer.compare(
                        GameConstant.INITIAL_SHIP_SIZE.get(second.getKey()),
                        GameConstant.INITIAL_SHIP_SIZE.get(first.getKey())
                ))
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
                board.setCell(i,j, CellAction.SHIP);
            }
        }
        board.addShip(ship);
    }

    private boolean isPlacedShip(Integer row, Integer col, Integer size, Direction dir, Checkerboard board) {
        Integer endRow = dir == Direction.VERTICAL ? row + size - 1 : row;
        Integer endCol = dir == Direction.HORIZONTAL ? col + size - 1 : col;

        if(endRow >= GameConstant.BOARD_SIZE || endCol >= GameConstant.BOARD_SIZE) return false;

        for(int checkRow = row - 1; checkRow <= endRow + 1; checkRow++) {
            for(int checkCol = col - 1; checkCol <= endCol + 1; checkCol++) {
                if(checkRow >= 0
                        && checkRow < GameConstant.BOARD_SIZE
                        && checkCol >= 0
                        && checkCol < GameConstant.BOARD_SIZE
                        && board.getCell(checkRow, checkCol) != CellAction.EMPTY) {
                    return false;
                }
            }
        }

        return true;
    }
}
