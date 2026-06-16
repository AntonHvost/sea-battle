package util;

import config.GameConstant;
import domain.enums.Direction;
import domain.enums.ShipType;

import java.util.Map;

public final class ParseUtil {

    private ParseUtil() {
        throw new AssertionError("Класс ParseUtil не может быть создан!");
    }

    public static int[] parseCoordinates(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length < 2 || parts[0].isEmpty()) {
            return null;
        }

        try {
            int col = parts[0].charAt(0) - 'A';
            int row = Integer.parseInt(parts[1]) - 1;

            if (row >= 0 && row < GameConstant.BOARD_SIZE && col >= 0 && col < GameConstant.BOARD_SIZE) {
                return new int[]{row, col};
            }
        } catch (NumberFormatException e) {
            return null;
        }

        return null;
    }

    public static Direction parseDirection(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length < 3) {
            return null;
        }

        if (parts[2].equals("H") || parts[2].equals("Г")) {
            return Direction.HORIZONTAL;
        }
        if (parts[2].equals("V") || parts[2].equals("В")) {
            return Direction.VERTICAL;
        }

        return null;
    }

    public static ShipType parseShipType(Integer size) {
        if(size.equals(null)) {
            return null;
        }

        return GameConstant.INITIAL_SHIP_SIZE.entrySet().stream()
                .filter(value -> value.getValue().equals(size))
                .map(Map.Entry::getKey)
                .findFirst().orElse(null);
    }

    public static String formatCoordinates(int row, int col) {
        return (char) ('A' + col) + " " + (row + 1);
    }
}
