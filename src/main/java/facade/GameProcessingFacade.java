package facade;

import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import model.Checkerboard;
import model.Direction;
import model.GameState;
import model.Player;
import service.PlacementService;
import service.ShootingService;

@RequiredArgsConstructor(onConstructor_ =  @Inject)
@Component
public class GameProcessingFacade {
    private final ShootingService shootingService;
    private final PlacementService placementService;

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
