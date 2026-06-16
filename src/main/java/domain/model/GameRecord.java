package domain.model;

import domain.enums.CellAction;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameRecord {
    private String id;
    private String mode;
    private String player1Name;
    private String player2Name;
    private String winnerName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private CellAction[][] player1Board;
    private CellAction[][] player2Board;
    private List<TurnAction> moveHistory = new ArrayList<>();
}
