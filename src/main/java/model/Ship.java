package model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Ship {
    private Integer size;
    private Direction direction;
    private Integer startRow;
    private Integer startCol;
    private Integer hitScore = 0;

    public boolean isSunk() {
        return hitScore >= size;
    }
}
