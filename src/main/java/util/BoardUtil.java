package util;

import config.GameConstant;
import domain.enums.CellAction;
import domain.model.Checkerboard;

public final class BoardUtil {
    private BoardUtil() {
    }

    public static Checkerboard createPublicView(Checkerboard source) {
        Checkerboard view = new Checkerboard();
        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                CellAction cell = source.getCell(row, col);
                view.setCell(row, col, cell == CellAction.SHIP ? CellAction.EMPTY : cell);
            }
        }
        return view;
    }

    public static CellAction[][] copyCells(Checkerboard source) {
        CellAction[][] copy = new CellAction[GameConstant.BOARD_SIZE][GameConstant.BOARD_SIZE];
        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                copy[row][col] = source.getCell(row, col);
            }
        }
        return copy;
    }

    public static void replaceCells(Checkerboard target, CellAction[][] source) {
        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                target.setCell(row, col, source[row][col]);
            }
        }
    }
}
