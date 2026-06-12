package model;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
public class GameState {
    private Player player1;
    private Player player2;

    private Player curPlayer;

    private Player winner;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Builder.Default
    private List<TurnAction> moveHistory = new ArrayList<>();

    private boolean gameOver;

    public Checkerboard getOpponentBoard(Player player) {
        return (player == player1) ? player2.getCheckerboard() : player1.getCheckerboard();
    }

    public void addMove(TurnAction turn) {
        moveHistory.add(turn);
    }

    public void switchPlayer() {
        this.curPlayer = (curPlayer == player1) ? player2 : player1;
    }
}
