package network;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import domain.enums.CellAction;

@Getter
@Setter
@NoArgsConstructor
public class WsMessage {
    private WsMessageType type;
    private String username;
    private Integer row;
    private Integer col;
    private CellAction result;
    private CellAction[][] board;
    private CellAction[][] opponentBoard;
    private Boolean gameOver;
    private String winnerName;
    private String text;

    public static WsMessage placement(String username) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.PLACEMENT);
        message.setUsername(username);
        return message;
    }

    public static WsMessage setup(String username, CellAction[][] board) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.SETUP);
        message.setUsername(username);
        message.setBoard(board);
        return message;
    }

    public static WsMessage start(String username) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.START);
        message.setUsername(username);
        return message;
    }

    public static WsMessage shot(String username, int row, int col) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.SHOT);
        message.setUsername(username);
        message.setRow(row);
        message.setCol(col);
        return message;
    }

    public static WsMessage result(String username,
                                   int row,
                                   int col,
                                   CellAction result,
                                   CellAction[][] board,
                                   CellAction[][] opponentBoard,
                                   boolean gameOver,
                                   String winnerName) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.RESULT);
        message.setUsername(username);
        message.setRow(row);
        message.setCol(col);
        message.setResult(result);
        message.setBoard(board);
        message.setOpponentBoard(opponentBoard);
        message.setGameOver(gameOver);
        message.setWinnerName(winnerName);
        return message;
    }

    public static WsMessage stateUpdate(String username, CellAction[][] board,
                                          CellAction[][] opponentBoard,
                                          boolean gameOver, String winnerName) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.STATE_UPDATE);
        message.setUsername(username);
        message.setBoard(board);
        message.setOpponentBoard(opponentBoard);
        message.setGameOver(gameOver);
        message.setWinnerName(winnerName);
        return message;
    }

    public static WsMessage disconnect(String text) {
        WsMessage message = new WsMessage();
        message.setType(WsMessageType.DISCONNECT);
        message.setText(text);
        return message;
    }
}
