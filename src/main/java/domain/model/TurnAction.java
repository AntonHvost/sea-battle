package domain.model;

import domain.enums.CellAction;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TurnAction {
    private String playerName;
    private Integer x;
    private Integer y;
    private CellAction result;
    private LocalDateTime timestamp;

    public TurnAction(Integer x, Integer y, CellAction result, LocalDateTime timestamp) {
        this.x = x;
        this.y = y;
        this.result = result;
        this.timestamp = timestamp;
    }

}
