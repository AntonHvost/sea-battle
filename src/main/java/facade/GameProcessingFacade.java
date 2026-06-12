package facade;

import lombok.RequiredArgsConstructor;
import model.Checkerboard;
import model.Direction;
import model.GameState;
import model.Player;
import service.PlacementService;
import service.ShootingService;

@RequiredArgsConstructor
public class GameProcessingFacade {
    private final ShootingService shootingService = new ShootingService();
    private final PlacementService placementService = new PlacementService();

    public void placeAutoShips(Checkerboard board) {
        placementService.placeShipsAuto(board);
    }

    public boolean placeManualShips(Checkerboard board, int row, int col, int shipSize, Direction direction) {
        return placementService.placeShipsManual(board, row, col, shipSize, direction);
    }

    public boolean processMove(GameState state, int row, int col, Player player) {
        return shootingService.processMove(state, row, col, player);
    }

    public boolean processBotMove(GameState state, Player botPlayer) {
        return shootingService.processBotMove(state, botPlayer);
    }

}
