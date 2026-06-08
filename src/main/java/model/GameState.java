package model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class GameState {
    private Player player1;
    private Player player2;

    private Player curPlayer;

    private Player winner;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private List<TurnAction> moveHistory;

    private boolean gameOver;

    public Checkerboard getOpponentBoard(Player player) {
        return (player == player1) ? player2.getCheckerboard() : player1.getCheckerboard();
    }

    public void switchPlayer() {
        this.curPlayer = (curPlayer == player1) ? player2 : player1;
    }
}
