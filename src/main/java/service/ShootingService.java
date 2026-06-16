package service;

import config.GameConstant;
import domain.enums.CellAction;
import domain.enums.Direction;
import domain.model.*;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor(onConstructor_ = @Inject)
@Component
public class ShootingService {
    private final LogGameService logGameService;
    private final BotService botService;

    public boolean processBotMove(GameState gameState, Player botPlayer) {
        Checkerboard targetBoard = gameState.getOpponentBoard(botPlayer);
        TurnAction botTurn = botService.nextShoot(targetBoard);

        return processMove(gameState, botTurn.getY(), botTurn.getX(), botPlayer);
    }

    public boolean processMove(GameState gameState, Integer targetRow, Integer targetCol, Player curPlayer) {
        Checkerboard targetBoard = gameState.getOpponentBoard(curPlayer);
        CellAction result = processShot(targetRow, targetCol, targetBoard);

        TurnAction turn = new TurnAction(curPlayer.getUsername(), targetCol, targetRow, result, LocalDateTime.now());
        gameState.addMove(turn);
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

        for(int row = ship.getStartRow() - 1; row <= endRow + 1; row++) {

            for(int col = ship.getStartCol() - 1; col <= endCol + 1; col++) {

                if(row >= 0 && row < GameConstant.BOARD_SIZE && col >= 0 && col < GameConstant.BOARD_SIZE) {

                    if(board.getCell(row,col) == CellAction.HIT) {

                        board.setCell(row,col,CellAction.SUNK);

                    } else if(board.getCell(row,col) == CellAction.EMPTY) {

                        board.setCell(row, col, CellAction.MISS);
                    }
                }
            }
        }
    }

}
