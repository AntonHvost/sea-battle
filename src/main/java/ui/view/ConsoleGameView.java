package ui.view;

import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import domain.enums.CellAction;
import domain.model.Checkerboard;
import ui.GameViewInterface;
import util.ParseUtil;

import java.util.Scanner;

@Component
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ConsoleGameView implements GameViewInterface {
    private final BoardView boardView;

    @Override
    public void showConnectionInfo(String text) {
        System.out.println(text);
    }

    @Override
    public void showWaitingOpponent() {
        System.out.println("Ожидаем расстановку кораблей оппонента...");
    }

    @Override
    public void showWaitingForTurn() {
        System.out.println("Ожидание хода от оппонента...");
    }

    @Override
    public void showShotResult(String text) {
        System.out.println("Резултьтат: " + text);
    }

    @Override
    public void showOpponentShot(String username,
                                 String coordinates,
                                 CellAction result) {
            System.out.printf("%s выстрелил в %s: %s%n",
                    username,
                    coordinates,
                    result
            );
    }

    @Override
    public void showWinner(String username) {
        System.out.println("Победитель: " + username);
    }

    @Override
    public void showGameSaved() {
        System.out.println("Игра сохранена!");
    }

    @Override
    public void showDisconnected() {
        System.out.println("Вы отключены от игры");
    }

    @Override
    public void showObserverMode() {
        System.out.println("\n===GameOver===\n");
        System.out.println("Загружаем игру в режиме наблюдателя");
    }

    @Override
    public void renderBoard(
            Checkerboard player1Checkerboard,
            Checkerboard player2Checkerboard,
            String player1Name,
            String player2Name
    ) {
        boardView.printBoard(player1Checkerboard.getBoard(),player2Checkerboard.getBoard(),player1Name,player2Name);
    }

    @Override
    public void renderObserverBoard(
            Checkerboard player1Checkerboard,
            Checkerboard player2Checkerboard,
            String player1Name,
            String player2Name
    ) {
        boardView.printBoard(player1Checkerboard.getBoard(),player2Checkerboard.getBoard(),player1Name,player2Name);
    }

    @Override
    public int[] inputAndValidateShoot(Checkerboard enemyBoard, Scanner input) {
        while (true) {
            System.out.println("Введите координаты атаки: БУКВА ЧИСЛО (A 1)");
            int[] coords = ParseUtil.parseCoordinates(input.nextLine());
            if (coords == null) {
                System.out.println("Некорректные координаты.");
                continue;
            }

            CellAction cell = enemyBoard.getCell(coords[0], coords[1]);
            if (cell == CellAction.MISS || cell == CellAction.HIT || cell == CellAction.SUNK) {
                System.out.println("Вы уже стреляли в данную клетку.");
                continue;
            }

            return coords;
        }
    }

}
