package service;

import ioc.annotiation.Component;
import domain.enums.CellAction;
import domain.OpponentBoardView;
import domain.model.TurnAction;
import strategy.FinishingStrategy;
import strategy.ProbabilityStrategy;

@Component
public class BotService {
    private final ProbabilityStrategy huntingStrategy = new ProbabilityStrategy();
    private final FinishingStrategy targetingStrategy = new FinishingStrategy();

    public TurnAction nextShoot(OpponentBoardView board) {
        Integer[] target;

        if (board.hasDamagedShip()) {
            target = targetingStrategy.nextShoot(board);
            if (target != null) {
                return createTurnAction(target);
            }
        }

        target = huntingStrategy.nextShot(board);
        return createTurnAction(target);
    }

    private TurnAction createTurnAction(Integer[] target) {
        return new TurnAction(target[1], target[0], CellAction.EMPTY, null);
    }
}
