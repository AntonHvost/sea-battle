package ui.menu;

import domain.enums.CellAction;
import domain.model.*;
import facade.GameProcessingFacade;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import network.*;
import service.LogGameService;
import ui.GameViewInterface;
import ui.view.SetupBoardView;
import util.BoardUtil;
import util.ConsoleUtil;
import util.ParseUtil;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Scanner;

@Component
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MultiGameMenu {
    private final GameProcessingFacade gameProcessingFacade;
    private final LogGameService logGameService;
    private final SetupBoardView setupBoardView;
    private final GameViewInterface consoleGameView;

    public void startHost(Scanner input, Player localPlayer) {
        System.out.print("WebSocket порт (по умолчанию 8080): ");
        String portInput = input.nextLine().trim();
        int port = portInput.isEmpty() ? 8080 : Integer.parseInt(portInput);
        System.out.println("Ожидаем другого игрока (адрес подключения: ws://localhost:" + port + ")");

        SeaBattleWebSocketServer server = new SeaBattleWebSocketServer(port);
        server.start();
        MessageChannel channel = server.waitForChannel();

        try {
            run(input, channel, localPlayer, true);
        } finally {
            try {
                server.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void startClient(Scanner input, Player localPlayer) {
        System.out.print("URI сервера (по умолчанию ws://localhost:8080): ");
        String uriInput = input.nextLine().trim();
        URI uri = URI.create(uriInput.isEmpty() ? "ws://localhost:8080" : uriInput);

        SeaBattleWebSocketClient client = new SeaBattleWebSocketClient(uri);
        client.connect();
        MessageChannel channel = client.waitForChannel();

        String role = client.waitForRole();

        if("OBSERVER".equals(role)) {
            localPlayer.setType(PlayerType.OBSERVER);
            stream(channel);
        } else if("PLAYER".equals(role)) {
            try {
                localPlayer.setType(PlayerType.HUMAN);
                run(input, channel, localPlayer, false);
            } finally {
                client.close();
            }
        } else {
            client.close();
        }
    }

    private void run(Scanner input, MessageChannel channel, Player localPlayer, boolean host) {
        channel.send(WsMessage.placement(localPlayer.getUsername()));
        WsMessage placementMessage = waitFor(channel, WsMessageType.PLACEMENT);

        Player remotePlayer = Player.builder()
                .username(placementMessage.getUsername())
                .type(PlayerType.HUMAN)
                .checkerboard(new Checkerboard())
                .build();

        setupBoardView.setupBoard(localPlayer, input);

        channel.send(WsMessage.setup(localPlayer.getUsername(),
                BoardUtil.copyCells(BoardUtil.createPublicView(localPlayer.getCheckerboard()))));
        consoleGameView.showWaitingOpponent();
        ConsoleUtil.clearConsole();
        WsMessage setupMessage = waitFor(channel, WsMessageType.SETUP);

        GameState state = GameState.builder()
                .player1(localPlayer)
                .player2(remotePlayer)
                .curPlayer(host ? localPlayer : remotePlayer)
                .startTime(LocalDateTime.now())
                .build();

        if (host) {
            BoardUtil.replaceCells(remotePlayer.getCheckerboard(), setupMessage.getBoard());
            channel.send(WsMessage.start(localPlayer.getUsername()));
        } else {
            WsMessage startMessage = waitFor(channel, WsMessageType.START);
            state.setCurPlayer(startMessage.getUsername().equals(localPlayer.getUsername()) ? localPlayer : remotePlayer);
        }

        boolean myTurn = state.getCurPlayer() == localPlayer;
        consoleGameView.renderBoard(localPlayer.getCheckerboard(), remotePlayer.getCheckerboard(), localPlayer.getUsername(), remotePlayer.getUsername());

        while (!state.isGameOver()) {
            if (myTurn) {
                myTurn = processLocalShot(input, channel, state, localPlayer, remotePlayer);
            } else {
                consoleGameView.showWaitingForTurn();
                myTurn = processRemoteMessage(channel, state, localPlayer, remotePlayer);
            }
            processBroadcast(state, channel);
        }

        state.setEndTime(LocalDateTime.now());
        logGameService.save(state, "WEBSOCKET");

        consoleGameView.showWinner(state.getWinner().getUsername());
        consoleGameView.showGameSaved();
    }

    private void stream(MessageChannel channel) {
        Checkerboard board1 = new Checkerboard();
        Checkerboard board2 = new Checkerboard();

        String p1Name = null;
        String p2Name = null;

        consoleGameView.showObserverMode();

        while (true) {
            WsMessage stateMessage = channel.take();

            if(stateMessage.getType() == WsMessageType.DISCONNECT) {
                consoleGameView.showDisconnected();
                break;
            }

            if(stateMessage.getType() == WsMessageType.STATE_UPDATE) {
                if(stateMessage.getBoard() != null) {
                    BoardUtil.replaceCells(board1, stateMessage.getBoard());
                }
                if(stateMessage.getOpponentBoard() != null) {
                    BoardUtil.replaceCells(board2, stateMessage.getOpponentBoard());
                }

                consoleGameView.renderBoard(board1,board2, p1Name, p2Name);

                if(Boolean.TRUE.equals(stateMessage.getGameOver())) {
                    consoleGameView.showWinner(stateMessage.getWinnerName());
                    break;
                }
            }
        }

    }

    private boolean processLocalShot(
            Scanner input,
            MessageChannel channel,
            GameState state,
            Player localPlayer,
            Player remotePlayer
    ) {
        int[] coords = readShot(input, remotePlayer.getCheckerboard());
        channel.send(WsMessage.shot(localPlayer.getUsername(), coords[0], coords[1]));

        WsMessage resultMessage = waitFor(channel, WsMessageType.RESULT);
        BoardUtil.replaceCells(remotePlayer.getCheckerboard(), resultMessage.getBoard());

        TurnAction turn = new TurnAction(localPlayer.getUsername(), coords[1], coords[0], resultMessage.getResult(), LocalDateTime.now());
        state.addMove(turn);
        ConsoleUtil.clearConsole();

        consoleGameView.showShotResult(resultMessage.getResult().name());

        if (Boolean.TRUE.equals(resultMessage.getGameOver())) {
            finishGame(state, localPlayer, remotePlayer, resultMessage.getWinnerName());
            return false;
        }

        return resultMessage.getResult() != CellAction.MISS;
    }

    private boolean processRemoteMessage(
            MessageChannel channel,
            GameState state,
            Player localPlayer,
            Player remotePlayer
    ) {
        WsMessage message = channel.take();
        if (message.getType() == WsMessageType.DISCONNECT) {
            throw new RuntimeException(message.getText());
        }

        if (message.getType() != WsMessageType.SHOT) {
            return false;
        }

        state.setCurPlayer(remotePlayer);
        boolean remoteShootsAgain = gameProcessingFacade.processMove(state, message.getRow(), message.getCol(), remotePlayer);
        TurnAction move = state.getMoveHistory().get(state.getMoveHistory().size() - 1);

        channel.send(WsMessage.result(
                localPlayer.getUsername(),
                message.getRow(),
                message.getCol(),
                move.getResult(),
                BoardUtil.copyCells(BoardUtil.createPublicView(localPlayer.getCheckerboard())),
                BoardUtil.copyCells(BoardUtil.createPublicView(remotePlayer.getCheckerboard())),
                state.isGameOver(),
                state.getWinner() == null ? null : state.getWinner().getUsername()
        ));

        consoleGameView.showOpponentShot(
                remotePlayer.getUsername(),
                ParseUtil.formatCoordinates(message.getRow(), message.getCol()),
                move.getResult()
        );

        if (state.isGameOver()) {
            return false;
        }

        return !remoteShootsAgain;
    }

    private void finishGame(GameState state, Player localPlayer, Player remotePlayer, String winnerName) {
        state.setGameOver(true);
        if (localPlayer.getUsername().equals(winnerName)) {
            state.setWinner(localPlayer);
        } else {
            state.setWinner(remotePlayer);
        }
    }

    private void processBroadcast(GameState state, MessageChannel channel) {
        channel.send(WsMessage.stateUpdate(
                state.getCurPlayer().getUsername(),
                BoardUtil.copyCells(BoardUtil.createPublicView(state.getPlayer1().getCheckerboard())),
                BoardUtil.copyCells(BoardUtil.createPublicView(state.getPlayer2().getCheckerboard())),
                state.isGameOver(),
                state.getWinner() == null ? null : state.getWinner().getUsername()
        ));
    }

    private WsMessage waitFor(MessageChannel channel, WsMessageType expectedType) {
        while (true) {
            WsMessage message = channel.take();
            if (message.getType() == WsMessageType.DISCONNECT) {
                throw new RuntimeException("Соединение разорвано!");
            }
            if (message.getType() == expectedType) {
                return message;
            }
        }
    }

    private int[] readShot(Scanner input, Checkerboard enemyBoard) {
        return consoleGameView.inputAndValidateShoot(enemyBoard, input);
    }
}
