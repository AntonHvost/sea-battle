package ui;

import config.GameConstant;
import model.Checkerboard;
import model.Player;
import service.GameService;
import model.CellAction;

import java.util.Scanner;

public class GameMenu {
    public void initializeGame(Player myPlayer, Player enemyPlayer) {
        final GameService gameService = new GameService();
        final Checkerboard checkerboard = new Checkerboard();
        final Scanner input = new Scanner(System.in);

        boolean isRunning = true;

        while(isRunning) {
            printBoard(myPlayer.getCheckerboard(),enemyPlayer.getCheckerboard(),myPlayer.getUsername(),enemyPlayer.getUsername());
            System.out.println("Введите команду:");

        }
    }

    private void printBoard(Checkerboard myBoard, Checkerboard enemyBoard, String myNickname, String enemyNickname) {
        System.out.println("================================================================================");
        System.out.printf("  %-25s vs  %-25s%n", myNickname, enemyNickname);
        System.out.println("================================================================================");

        String colHeader = "A B C D E F G H I J K L M N O P";

        System.out.println(colHeader + "       " + colHeader);
        System.out.println("-".repeat(19) + "   |   " + "-".repeat(39));

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            String myRow = boardFormater(row, myBoard, true);
            String rowEnemy = boardFormater(row, enemyBoard, false);

            String rowNumber = String.format("%2d", row + 1);
            System.out.printf("%s %s   |   %s %s%n", rowNumber, myRow, rowNumber, rowEnemy);
        }
        System.out.println("================================================================================");
        System.out.println(" Легенд:  ~ Вода   ■ Корабль   • Мимо   ✖ Попадание/Убит");
        System.out.println("================================================================================");
    }

    private String boardFormater(int rowIndex, Checkerboard board, boolean showShips) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
            CellAction state = board.getCell(rowIndex, col);
            sb.append(getSymbol(state, showShips));
        }
        return sb.toString().trim();
    }

    private String getSymbol(CellAction state, boolean showShips) {
        switch (state) {
            case EMPTY:
                return GameConstant.SYMBOL_WATER;
            case HIT:
                return GameConstant.SYMBOL_HIT;
            case MISS:
                return GameConstant.SYMBOL_MISS;
            case SHIP:
                return showShips ? GameConstant.SYMBOL_SHIP : GameConstant.SYMBOL_WATER;
            default:
                return "?";
        }
    }

    private static void clearConsole() {
        try {
            if(System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.println("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 20; i++) System.out.println();
        }
    }
}
