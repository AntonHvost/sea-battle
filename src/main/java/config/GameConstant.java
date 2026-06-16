package config;

import domain.enums.ShipType;

import java.nio.file.Path;
import java.util.Map;

public class GameConstant {
    public static final Integer BOARD_SIZE = 16;
    public static final String SYMBOL_WATER = "~";
    public static final String SYMBOL_SHIP  = "■"; // Корабль (отображается на своём поле)
    public static final String SYMBOL_MISS  = "*"; // Мимо
    public static final String SYMBOL_HIT   = "X"; // Ранил/убил
    public static final Map<ShipType, Integer> INITIAL_SHIP_SIZE = Map.of(
            ShipType.SIX_CELL, 6,
            ShipType.FIVE_CELL, 5,
            ShipType.FOUR_CELL, 4,
            ShipType.THREE_CELL, 3,
            ShipType.TWO_CELL, 2,
            ShipType.ONE_CELL, 1
    );
    public static final Map<ShipType, Integer> INITIAL_SHIP_COUNT = Map.of(
            ShipType.SIX_CELL, 1,
            ShipType.FIVE_CELL, 2,
            ShipType.FOUR_CELL, 3,
            ShipType.THREE_CELL, 4,
            ShipType.TWO_CELL, 5,
            ShipType.ONE_CELL, 6
    );
    public static final Path GAME_LOG_DIR = Path.of("games");
    public static final String SECRET_WORD = "Aboba";
}
