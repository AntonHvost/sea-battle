package domain.model;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Player {
    private String username;
    private PlayerType type;
    private Checkerboard checkerboard;
    @Builder.Default
    private List<TurnAction> moveHistory = new ArrayList<>();
}
