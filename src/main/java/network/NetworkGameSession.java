package network;

import facade.GameProcessingFacade;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import model.CellAction;
import model.Checkerboard;
import model.GameState;
import model.Player;
import model.PlayerType;
import model.TurnAction;
import service.LogGameService;
import ui.assets.BoardView;
import ui.assets.SetupBoardPart;
import util.BoardUtil;
import util.ParseUtil;
import util.RenderGameUtil;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Scanner;

@Component
@RequiredArgsConstructor(onConstructor_ =  @Inject)
public class NetworkGameSession {
    private final GameProcessingFacade gameProcessingFacade;
    private final LogGameService logGameService;
    private final SetupBoardPart setupBoardPart;
    private final BoardView boardView;

    public void startHost(Scanner input, Player localPlayer) {
        System.out.print("WebSocket port (default 8080): ");
        String portInput = input.nextLine().trim();
        int port = portInput.isEmpty() ? 8080 : Integer.parseInt(portInput);

        SeaBattleWebSocketServer server = new SeaBattleWebSocketServer(port);
        server.start();
        System.out.println("Waiting for another player on ws://localhost:" + port);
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
        System.out.print("Server URI (default ws://localhost:8080): ");
        String uriInput = input.nextLine().trim();
        URI uri = URI.create(uriInput.isEmpty() ? "ws://localhost:8080" : uriInput);

        SeaBattleWebSocketClient client = new SeaBattleWebSocketClient(uri);
        client.connect();
        MessageChannel channel = client.waitForChannel();

        String role = client.waitForRole();
        System.out.println("Connected to " + uri);
        System.out.println("Role: " + role);

        if("OBSERVER".equals(role)) {
            System.out.println("Setting up observer");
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

        setupBoardPart.setupBoard(localPlayer, input);

        channel.send(WsMessage.setup(localPlayer.getUsername(), BoardUtil.copyCells(BoardUtil.createPublicView(localPlayer.getCheckerboard()))));
        System.out.println("Ждём расстановку кораблей оппонента...");
        RenderGameUtil.clearConsole();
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
        while (!state.isGameOver()) {
             boardView.printBoard(localPlayer.getCheckerboard(), remotePlayer.getCheckerboard(), localPlayer.getUsername(), remotePlayer.getUsername());

            if (myTurn) {
                myTurn = processLocalShot(input, channel, state, localPlayer, remotePlayer);
            } else {
                System.out.println("Ожидание хода оппонента...");
                myTurn = processRemoteMessage(channel, state, localPlayer, remotePlayer);
            }
            processBroadcast(state, channel);
        }

        state.setEndTime(LocalDateTime.now());
        logGameService.save(state, "WEBSOCKET");
        System.out.println("Победитель: " + state.getWinner().getUsername());
        System.out.println("Игра сохранена.");
    }

    private void stream(MessageChannel channel) {
        Checkerboard board1 = new Checkerboard();
        Checkerboard board2 = new Checkerboard();

        String p1Name = null;
        String p2Name = null;



        System.out.println("Режим наблюдателя: загрузка текущей игры...");

        while (true) {
            WsMessage stateMessage = channel.take();

            if(stateMessage.getType() == WsMessageType.DISCONNECT) {
                System.out.println("Вы отключены от игры");
                break;
            }

            if(stateMessage.getType() == WsMessageType.STATE_UPDATE) {
                if(stateMessage.getBoard() != null) {
                    BoardUtil.replaceCells(board1, stateMessage.getBoard());
                }
                if(stateMessage.getOpponentBoard() != null) {
                    BoardUtil.replaceCells(board2, stateMessage.getOpponentBoard());
                }
                boardView.printBoard(board1, board2, p1Name, p2Name);

                if(Boolean.TRUE.equals(stateMessage.getGameOver())) {
                    System.out.println("\n===GameOver===\n");
                    System.out.println("Winner: " + stateMessage.getWinnerName());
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
        RenderGameUtil.clearConsole();
        System.out.println("Результат: " + resultMessage.getResult());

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
        System.out.printf("%s выстрелил в %s: %s%n",
                remotePlayer.getUsername(),
                ParseUtil.formatCoordinates(message.getRow(), message.getCol()),
                move.getResult());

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

    private void processBroadcast(GameState state, MessageChannel channel) {
        channel.send(WsMessage.stateUpdate(
                state.getCurPlayer().getUsername(),
                BoardUtil.copyCells(BoardUtil.createPublicView(state.getPlayer1().getCheckerboard())),
                BoardUtil.copyCells(BoardUtil.createPublicView(state.getPlayer2().getCheckerboard())),
                state.isGameOver(),
                state.getWinner() == null ? null : state.getWinner().getUsername()
        ));
    }
}
