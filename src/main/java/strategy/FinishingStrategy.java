package strategy;

import config.GameConstant;
import domain.enums.CellAction;
import domain.OpponentBoardView;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class FinishingStrategy {
    private static final int[][] ORTHOGONAL_DIRECTIONS = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
    };

    public Integer[] nextShoot(OpponentBoardView board) {
        List<List<Integer[]>> damagedGroups = findDamagedGroups(board);
        damagedGroups.sort(Comparator.comparingInt(List<Integer[]>::size).reversed());

        for (List<Integer[]> group : damagedGroups) {
            Integer[] target = chooseTargetForGroup(board, group);
            if (target != null) {
                return target;
            }
        }

        return null;
    }

    private List<List<Integer[]>> findDamagedGroups(OpponentBoardView board) {
        boolean[][] visited = new boolean[GameConstant.BOARD_SIZE][GameConstant.BOARD_SIZE];
        List<List<Integer[]>> groups = new ArrayList<>();

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
                if (visited[row][col] || board.getCell(row, col) != CellAction.HIT) {
                    continue;
                }

                groups.add(collectGroup(board, row, col, visited));
            }
        }

        return groups;
    }

    private List<Integer[]> collectGroup(
            OpponentBoardView board,
            int startRow,
            int startCol,
            boolean[][] visited
    ) {
        List<Integer[]> group = new ArrayList<>();
        Queue<Integer[]> queue = new ArrayDeque<>();

        visited[startRow][startCol] = true;
        queue.add(new Integer[]{startRow, startCol});

        while (!queue.isEmpty() ) {
            Integer[] current = queue.poll();
            group.add(current);

            for (int[] direction : ORTHOGONAL_DIRECTIONS) {
                int nextRow = current[0] + direction[0];
                int nextCol = current[1] + direction[1];

                if (!isInsideBoard(nextRow, nextCol)
                        || visited[nextRow][nextCol]
                        || board.getCell(nextRow, nextCol) != CellAction.HIT) {
                    continue;
                }

                visited[nextRow][nextCol] = true;
                queue.add(new Integer[]{nextRow, nextCol});
            }
        }

        return group;
    }

    private Integer[] chooseTargetForGroup(OpponentBoardView board, List<Integer[]> group) {
        if (group.size() == 1) {
            return chooseAroundSingleHit(board, group.get(0));
        }

        boolean sameRow = group.stream().allMatch(cell -> cell[0].equals(group.get(0)[0]));
        boolean sameCol = group.stream().allMatch(cell -> cell[1].equals(group.get(0)[1]));

        if (!sameRow && !sameCol) {
            throw new IllegalStateException("Повреждённые ячейки корабля располагаются не по прямой линии");
        }

        if (sameRow) {
            return chooseHorizontalEndpoint(board, group);
        }

        return chooseVerticalEndpoint(board, group);
    }

    private Integer[] chooseAroundSingleHit(OpponentBoardView board, Integer[] hit) {
        List<Integer[]> candidates = new ArrayList<>();

        for (int[] direction : ORTHOGONAL_DIRECTIONS) {
            int row = hit[0] + direction[0];
            int col = hit[1] + direction[1];

            if (isAvailable(board, row, col)) {
                candidates.add(new Integer[]{row, col});
            }
        }

        return chooseRandom(candidates);
    }

    private Integer[] chooseHorizontalEndpoint(OpponentBoardView board, List<Integer[]> group) {
        int row = group.get(0)[0];
        int minCol = group.stream().mapToInt(cell -> cell[1]).min().orElseThrow();
        int maxCol = group.stream().mapToInt(cell -> cell[1]).max().orElseThrow();

        List<Integer[]> candidates = new ArrayList<>();
        if (isAvailable(board, row, minCol - 1)) {
            candidates.add(new Integer[]{row, minCol - 1});
        }
        if (isAvailable(board, row, maxCol + 1)) {
            candidates.add(new Integer[]{row, maxCol + 1});
        }

        return chooseRandom(candidates);
    }

    private Integer[] chooseVerticalEndpoint(OpponentBoardView board, List<Integer[]> group) {
        int col = group.get(0)[1];
        int minRow = group.stream().mapToInt(cell -> cell[0]).min().orElseThrow();
        int maxRow = group.stream().mapToInt(cell -> cell[0]).max().orElseThrow();

        List<Integer[]> candidates = new ArrayList<>();
        if (isAvailable(board, minRow - 1, col)) {
            candidates.add(new Integer[]{minRow - 1, col});
        }
        if (isAvailable(board, maxRow + 1, col)) {
            candidates.add(new Integer[]{maxRow + 1, col});
        }

        return chooseRandom(candidates);
    }

    private Integer[] chooseRandom(List<Integer[]> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }

        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    private boolean isAvailable(OpponentBoardView board, int row, int col) {
        if (!isInsideBoard(row, col)) {
            return false;
        }

        CellAction state = board.getCell(row, col);
        return state == CellAction.EMPTY || state == CellAction.SHIP;
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0
                && row < GameConstant.BOARD_SIZE
                && col >= 0
                && col < GameConstant.BOARD_SIZE;
    }
}
