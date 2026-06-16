package ui;

import domain.enums.CellAction;
import domain.model.Checkerboard;

import java.util.Scanner;

public interface GameViewInterface {
    void showConnectionInfo(String text);

    void showWaitingOpponent();

    void showWaitingForTurn();

    void showShotResult(String text);

    void showOpponentShot(String username,
                          String coordinates,
                          CellAction result);

    void showWinner(String username);

    void showGameSaved();

    void showDisconnected();

    void showObserverMode();

    void renderBoard(
            Checkerboard player1Checkerboard,
            Checkerboard player2Checkerboard,
            String player1Name,
            String player2Name
    );

    void renderObserverBoard(
            Checkerboard player1Checkerboard,
            Checkerboard player2Checkerboard,
            String player1Name,
            String player2Name
    );

    int[] inputAndValidateShoot(Checkerboard board, Scanner input);
}
