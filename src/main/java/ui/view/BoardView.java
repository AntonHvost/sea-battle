package ui.view;

import config.GameConstant;
import ioc.annotiation.Component;
import domain.enums.CellAction;
import domain.model.Checkerboard;

@Component
public class BoardView {

    public void printBoard(Checkerboard myBoard, Checkerboard enemyBoard, String myNickname, String enemyNickname) {
        System.out.println("================================================================================");
        System.out.printf("  %-25s vs  %-25s%n", myNickname, enemyNickname);
        System.out.println("================================================================================");

        String colHeader = "A B C D E F G H I J K L M N O P";

        System.out.println(" ".repeat(3) + colHeader + " ".repeat(10) + colHeader);
        System.out.println(" ".repeat(2) + "-".repeat(32) + "   |   " + "-".repeat(39));

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            String myRow = boardFormater(row, myBoard, true);
            String rowEnemy = boardFormater(row, enemyBoard, false);

            String rowNumber = String.format("%2d", row + 1);
            System.out.printf("%s %s   |   %s %s%n", rowNumber, myRow, rowNumber, rowEnemy);
        }
        System.out.println("================================================================================");
        System.out.println(" Легенда:  ~ Вода   ■ Корабль   * Мимо   X Попадание/Убит");
        System.out.println("================================================================================");
    }

    private String boardFormater(int rowIndex, Checkerboard board, boolean showShips) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
            CellAction state = board.getCell(rowIndex, col);
            sb.append(getSymbol(state, showShips) + " ");
        }
        return sb.toString().trim();
    }

    private String getSymbol(CellAction state, boolean showShips) {
        switch (state) {
            case EMPTY:
                return GameConstant.SYMBOL_WATER;
            case HIT:
            case SUNK:
                return GameConstant.SYMBOL_HIT;
            case MISS:
                return GameConstant.SYMBOL_MISS;
            case SHIP:
                return showShips ? GameConstant.SYMBOL_SHIP : GameConstant.SYMBOL_WATER;
            default:
                return "?";
        }
    }
}
