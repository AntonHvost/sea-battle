package model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Player {
    private String username;
    private PlayerType type;
    private Checkerboard checkerboard;
    private List<TurnAction> moveHistory;

    public Player(String username, PlayerType type,  Checkerboard checkerboard) {
        this.username = username;
        this.type = type;
        this.checkerboard = checkerboard;
        this.moveHistory = new ArrayList<>();
    }
}
