package rules;
import board.Board;
import board.Position;
public class AlignmentWinCondition implements WinCondition {

    @Override
    public boolean isMet(Board board, char symbol) {
        int[][] directions = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };

        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Position pos = new Position(i, j);
                if (board.getPiece(pos) != symbol) {
                    continue;
                }
                for (int[] direction : directions) {
                    if (checkDirection(board, symbol, i, j, direction[0], direction[1])) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    private int quantity;

    public AlignmentWinCondition(int quantity) {
        this.quantity = quantity;
    }
    private boolean checkDirection(Board board, char symbol, int row, int col, int rowStep, int colStep) {
        for (int k = 0; k < quantity; k++){
            int currentRow = row + k*rowStep;
            int currentCol = col + k*colStep;

            if (currentRow < 0 || currentRow >= board.getRows() || currentCol < 0 || currentCol >= board.getColumns()) {
                return false;
            }
            Position pos = new Position(currentRow , currentCol);
            if (board.getPiece(pos) != symbol) {
                return false;
            }
        }
        return true;
    }
}
