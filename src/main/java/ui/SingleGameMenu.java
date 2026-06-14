package ui;

import facade.GameProcessingFacade;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import model.GameState;
import model.Player;
import model.PlayerType;
import model.TurnAction;
import service.LogGameService;
import ui.assets.BoardView;
import ui.assets.SetupBoardPart;
import util.ParseUtil;

import java.time.LocalDateTime;
import java.util.Scanner;

import static util.RenderGameUtil.*;

@Component
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SingleGameMenu {
    private final Scanner input = new Scanner(System.in);
    private final GameProcessingFacade gameProcessingFacade;
    private final LogGameService logGameService;
    private final SetupBoardPart setupBoardPart;
    private final BoardView boardView;

    public void initializeGame(Player myPlayer, Player botPlayer) {
        gameProcessingFacade.placeAutoShips(botPlayer.getCheckerboard());
        boardView.printBoard(myPlayer.getCheckerboard(), botPlayer.getCheckerboard(), myPlayer.getUsername(), botPlayer.getUsername());
        setupBoardPart.setupBoard(myPlayer, input);

        GameState state = GameState.builder()
                .player1(myPlayer)
                .player2(botPlayer)
                .curPlayer(myPlayer)
                .startTime(LocalDateTime.now())
                .build();

        startSingleMode(state);
    }

    public void startSingleMode(GameState state) {
        Player myPlayer = state.getPlayer1();
        Player enemyPlayer = state.getPlayer2();

        while (!state.isGameOver()) {
            Player curPlayer = state.getCurPlayer();

            clearConsole();
            boardView.printBoard(myPlayer.getCheckerboard(), enemyPlayer.getCheckerboard(), myPlayer.getUsername(), enemyPlayer.getUsername());

            if (curPlayer.getType() == PlayerType.HUMAN) {
                processHumanTurn(state, curPlayer);
            } else {
                processBotTurn(state, curPlayer);
            }
        }

        if (state.getWinner() != null) {
            state.setEndTime(LocalDateTime.now());
            logGameService.save(state, "BOT");
            System.out.println("Победитель: " + state.getWinner().getUsername());
            System.out.println("Игра сохранена");
        }
    }

    private void processHumanTurn(GameState state, Player curPlayer) {
        System.out.println("Введите координаты атаки формата: БУКВА ЧИСЛО (A 1)");

        String command = input.nextLine().trim().toUpperCase();
        int[] coords = ParseUtil.parseCoordinates(command);
        if (coords == null) {
            System.out.println("Некорректные координаты!");
            waitForEnter(input);
            return;
        }

        boolean playAgain = gameProcessingFacade.processMove(state, coords[0], coords[1], curPlayer);
        if (!playAgain) {
            waitForEnter(input);
        }
    }

    private void processBotTurn(GameState state, Player curPlayer) {
        System.out.println("Играет бот...");

        try {
            boolean playAgain = gameProcessingFacade.processBotMove(state, curPlayer);
            TurnAction botMove = state.getMoveHistory().get(state.getMoveHistory().size() - 1);
            char col = (char) ('A' + botMove.getX());

            System.out.printf("Бот атакует %c %d: %s%n", col, botMove.getY() + 1, botMove.getResult());
            Thread.sleep(playAgain ? 700 : 1000);
        } catch (IllegalStateException e) {
            state.setGameOver(true);
            System.out.println("Бот обнаружил неправильное размещение кораблей: " + e.getMessage());
            waitForEnter(input);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
