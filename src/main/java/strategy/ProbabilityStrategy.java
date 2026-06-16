package strategy;

import config.GameConstant;
import domain.enums.CellAction;
import domain.OpponentBoardView;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class ProbabilityStrategy {
    public Integer[] nextShot(OpponentBoardView board) {
        int size = GameConstant.BOARD_SIZE;

        int[][] score = new int[size][size];

        for (Integer shipSize : getAliveShipSizes(board)) {
            evaluateHorizontal(board, score, shipSize);
            evaluateVertical(board, score, shipSize);
        }

        return findBest(score, board);
    }

    private void evaluateHorizontal(
            OpponentBoardView board,
            int[][] score,
            int shipSize
    ) {
        int size = GameConstant.BOARD_SIZE;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col <= size - shipSize; col++) {
                boolean valid = true;

                for (int offset = 0; offset < shipSize; offset++) {
                    if (!canContainShip(board.getCell(row, col + offset))) {
                        valid = false;
                        break;
                    }
                }

                if (!valid) {
                    continue;
                }

                for (int offset = 0; offset < shipSize; offset++) {
                    score[row][col + offset]++;
                }
            }
        }
    }

    private void evaluateVertical(
            OpponentBoardView board,
            int[][] score,
            int shipSize
    ) {
        int size = GameConstant.BOARD_SIZE;

        for (int row = 0; row <= size - shipSize; row++) {
            for (int col = 0; col < size; col++) {
                boolean valid = true;

                for (int offset = 0; offset < shipSize; offset++) {
                    if (!canContainShip(board.getCell(row + offset, col))) {
                        valid = false;
                        break;
                    }
                }

                if (!valid) {
                    continue;
                }

                for (int offset = 0; offset < shipSize; offset++) {
                    score[row + offset][col]++;
                }
            }
        }
    }

    private Integer[] findBest(
            int[][] score,
            OpponentBoardView board
    ) {
        int best = -1;

        List<Integer[]> bestCells = new ArrayList<>();

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                if (!isUnknown(board.getCell(row, col))) {
                    continue;
                }

                if (score[row][col] > best) {
                    best = score[row][col];
                    bestCells.clear();
                    bestCells.add(new Integer[]{row,col});
                } else if (score[row][col] == best) {
                    bestCells.add(new Integer[]{row,col});
                }
            }
        }

        return bestCells.get(ThreadLocalRandom.current().nextInt(bestCells.size()));
    }

    private List<Integer> getAliveShipSizes(OpponentBoardView board) {
        List<Integer> shipSizes = new ArrayList<>();

        GameConstant.INITIAL_SHIP_COUNT.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    Integer shipSize = GameConstant.INITIAL_SHIP_SIZE.get(entry.getKey());
                    for (int shipNumber = 0; shipNumber < entry.getValue(); shipNumber++) {
                        shipSizes.add(shipSize);
                    }
                });

        for (Integer sunkShipSize : findSunkShipSizes(board)) {
            shipSizes.remove(sunkShipSize);
        }

        return shipSizes;
    }

    private List<Integer> findSunkShipSizes(OpponentBoardView board) {
        boolean[][] visited = new boolean[GameConstant.BOARD_SIZE][GameConstant.BOARD_SIZE];
        List<Integer> sunkShipSizes = new ArrayList<>();

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                if (visited[row][col] || board.getCell(row, col) != CellAction.SUNK) {
                    continue;
                }

                sunkShipSizes.add(countSunkCells(board, row, col, visited));
            }
        }

        return sunkShipSizes;
    }

    private int countSunkCells(
            OpponentBoardView board,
            int startRow,
            int startCol,
            boolean[][] visited
    ) {
        int sunkCells = 0;
        Queue<Integer[]> queue = new ArrayDeque<>();

        visited[startRow][startCol] = true;
        queue.add(new Integer[]{startRow, startCol});

        while (!queue.isEmpty()) {
            Integer[] current = queue.poll();
            sunkCells++;

            addSunkNeighbor(board, current[0] - 1, current[1], visited, queue);
            addSunkNeighbor(board, current[0] + 1, current[1], visited, queue);
            addSunkNeighbor(board, current[0], current[1] - 1, visited, queue);
            addSunkNeighbor(board, current[0], current[1] + 1, visited, queue);
        }

        return sunkCells;
    }

    private void addSunkNeighbor(
            OpponentBoardView board,
            int row,
            int col,
            boolean[][] visited,
            Queue<Integer[]> queue
    ) {
        if (row < 0
                || row >= GameConstant.BOARD_SIZE
                || col < 0
                || col >= GameConstant.BOARD_SIZE
                || visited[row][col]
                || board.getCell(row, col) != CellAction.SUNK) {
            return;
        }

        visited[row][col] = true;
        queue.add(new Integer[]{row, col});
    }

    private boolean canContainShip(CellAction state) {
        return state == CellAction.EMPTY || state == CellAction.SHIP;
    }

    private boolean isUnknown(CellAction state) {
        return state == CellAction.EMPTY || state == CellAction.SHIP;
    }
}
