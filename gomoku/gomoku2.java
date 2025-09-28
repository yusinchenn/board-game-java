import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class gomoku2 extends Application {

    private static final int BOARD_SIZE = 15;
    private static final int CELL_SIZE = 40;
    private static final int PANEL_SIZE = BOARD_SIZE * CELL_SIZE;

    private int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
    private boolean isBlackTurn = true;
    private boolean isGameOver = false;

    private Label statusBar = new Label("輪到黑棋下子");

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        Canvas canvas = new Canvas(PANEL_SIZE, PANEL_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        drawBoard(gc);

        canvas.setOnMouseClicked(e -> {
            if (isGameOver) return;

            int col = (int)(e.getX() / CELL_SIZE);
            int row = (int)(e.getY() / CELL_SIZE);

            if (col >= 0 && col < BOARD_SIZE && row >= 0 && row < BOARD_SIZE && board[row][col] == 0) {
                board[row][col] = isBlackTurn ? 1 : 2;
                drawBoard(gc);
                checkWin(row, col);

                if (isGameOver) {
                    statusBar.setText((isBlackTurn ? "黑棋" : "白棋") + "獲勝！");
                } else {
                    isBlackTurn = !isBlackTurn;
                    statusBar.setText("輪到" + (isBlackTurn ? "黑棋" : "白棋") + "下子");
                }
            }
        });

        root.setCenter(canvas);
        root.setBottom(statusBar);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("五子棋 (JavaFX)");
        primaryStage.show();
    }

    private void drawBoard(GraphicsContext gc) {
        // 背景
        gc.setFill(Color.BEIGE);
        gc.fillRect(0, 0, PANEL_SIZE, PANEL_SIZE);

        // 格線
        gc.setStroke(Color.BROWN);
        for (int i = 0; i < BOARD_SIZE; i++) {
            gc.strokeLine(i * CELL_SIZE, 0, i * CELL_SIZE, PANEL_SIZE);
            gc.strokeLine(0, i * CELL_SIZE, PANEL_SIZE, i * CELL_SIZE);
        }

        // 棋子
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] != 0) {
                    gc.setFill(board[i][j] == 1 ? Color.BLACK : Color.WHITE);
                    gc.fillOval(j * CELL_SIZE + 5, i * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                }
            }
        }
    }

    private void checkWin(int row, int col) {
        int player = board[row][col];
        if (checkDirection(row, col, 1, 0, player) || // 水平
            checkDirection(row, col, 0, 1, player) || // 垂直
            checkDirection(row, col, 1, 1, player) || // 左上到右下
            checkDirection(row, col, 1, -1, player))  // 右上到左下
        {
            isGameOver = true;
        }
    }

    private boolean checkDirection(int row, int col, int dRow, int dCol, int player) {
        int count = 1;
        count += countStones(row, col, dRow, dCol, player);
        count += countStones(row, col, -dRow, -dCol, player);
        return count >= 5;
    }

    private int countStones(int row, int col, int dRow, int dCol, int player) {
        int cnt = 0;
        int r = row + dRow, c = col + dCol;
        while (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == player) {
            cnt++;
            r += dRow;
            c += dCol;
        }
        return cnt;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
