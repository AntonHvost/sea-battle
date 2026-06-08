package service;

import config.GameConstant;
import model.*;

import java.time.LocalDateTime;

public class GameService {
    private final PlacementService placementService = new PlacementService();
    private final LogGameService logGameService = new LogGameService();
    private final BotService botService = new BotService();

    public boolean processMove(GameState gameState, Integer targetRow, Integer targetCol, Player curPlayer) {
        Checkerboard targetBoard = gameState.getOpponentBoard(curPlayer);
        CellAction result = processShot(targetRow, targetCol, targetBoard);

        TurnAction turn = new TurnAction(curPlayer.getUsername(), targetCol, targetRow, result.name(), LocalDateTime.now());
        gameState.getMoveHistory().add(turn);
        if(result == CellAction.MISS) {
            gameState.switchPlayer();
            return false;
        }

        if(!targetBoard.isAliveShips()) {
            gameState.setWinner(curPlayer);
            gameState.setGameOver(true);
        }

        return true;
    }

    private CellAction processShot(int row, int col, Checkerboard board) {
        if(board.getCell(row, col) == CellAction.SHIP) {
            board.setCell(row, col, CellAction.HIT);
            for(Ship ship : board.getShips()) {
                Integer hitscore = ship.getHitScore();
                if(isPartOfShip(row, col, ship)) {
                    ship.setHitScore(++hitscore);
                    if(isShipSunk(ship)){
                        markShipAsSunk(ship, board);
                        return CellAction.SUNK;
                    }
                    return CellAction.HIT;
                }
            }
        } else if(board.getCell(row, col) == CellAction.EMPTY) {
            board.setCell(row, col, CellAction.MISS);
            return CellAction.MISS;
        }
        return board.getCell(row, col);
    }

    private boolean isPartOfShip(int row, int col, Ship ship) {
        Integer endRow = ship.getDirection() == Direction.VERTICAL ? ship.getStartRow() + ship.getSize() - 1: ship.getStartRow();
        Integer endCol = ship.getDirection() == Direction.HORIZONTAL ? ship.getStartCol() + ship.getSize() - 1: ship.getStartCol();
        return row >= ship.getStartRow() && row <= endRow && col >= ship.getStartCol() && col <= endCol;
    }

    private boolean isShipSunk(Ship ship) {
        return ship.getHitScore() >= ship.getSize();
    }

    private void markShipAsSunk(Ship ship, Checkerboard board) {
        Integer endRow = ship.getDirection() == Direction.VERTICAL ? ship.getStartRow() + ship.getSize() - 1: ship.getStartRow();
        Integer endCol = ship.getDirection() == Direction.HORIZONTAL ? ship.getStartCol() + ship.getSize() - 1: ship.getStartCol();

        for(int i = ship.getStartRow() - 1; i < endRow + 1; i++) {
            for(int j = ship.getStartCol() - 1; j < endCol + 1; j++) {
                if(i >= 0 && i <= GameConstant.BOARD_SIZE && j >= 0 && j <= GameConstant.BOARD_SIZE) {
                    if(board.getCell(i,j) == CellAction.HIT) {
                        board.setCell(i,j,CellAction.SUNK);
                    } else if(board.getCell(i,j) == CellAction.EMPTY) {
                        board.setCell(i, j, CellAction.MISS);
                    }
                }
            }
        }
    }

}
