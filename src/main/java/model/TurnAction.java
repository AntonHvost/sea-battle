package model;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class TurnAction {
    private String playerName;
    private Integer x;
    private Integer y;
    private String result;
    private LocalDateTime timestamp;

}
