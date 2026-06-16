package domain.model;

import domain.enums.Direction;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
public class Ship {
    private Integer size;
    private Direction direction;
    private Integer startRow;
    private Integer startCol;
    private Integer hitScore = 0;


    public Ship(Integer size, Direction direction, Integer startRow, Integer startCol) {
        this.size = size;
        this.direction = direction;
        this.startRow = startRow;
        this.startCol = startCol;
    }

    public boolean isSunk() {
        return hitScore >= size;
    }
}
