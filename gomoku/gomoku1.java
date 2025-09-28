import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class gomoku1 extends JFrame {

    //介面設定
    private static final int BOARD_SIZE = 15; // 邊界 
    private static final int CELL_SIZE = 40; // 格子大小
    private static final int PANEL_SIZE = CELL_SIZE * BOARD_SIZE; // 面板大小

    private static final Color BOARD_COLOR = new Color(115, 163, 135); // 棋盤顏色
    private static final Color LINE_COLOR = new Color(145, 133, 55); // 線顏色
    private static final Color BLACK_COLOR = Color.black; // 黑棋顏色
    private static final Color WHITE_COLOR = Color.white; // 白棋顏色

    private JPanel gamePanel; // 遊戲面板
    private JLabel statusBar; // 狀態欄

    private boolean isBlackTurn; // 紀錄黑棋还是白棋下子
    private boolean isGameOver; //遊戲結束判定
    private int[][] board; // 棋盤組數

    // 增加下棋前的預覽效果
    private int previewRow = -1;
    private int previewCol = -1;

    public gomoku1() {
        setTitle("五子棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        gamePanel = new JPanel() { // 建立一個JPanel的匿名內部類別
            @Override
            protected void paintComponent(Graphics g) { // 覆寫paintComponent方法
                super.paintComponent(g); // 呼叫父類別的paintComponent方法，以確保正確的繪製

                // 繪製棋盤
                g.setColor(BOARD_COLOR);  // 設定棋盤的顏色
                g.fillRect(0, 0, PANEL_SIZE, PANEL_SIZE); // 繪製一個填滿指定顏色的矩形，用來表示整個棋盤的區域

                // 繪製格線
                g.setColor(LINE_COLOR); // 設定線的顏色
                for (int i = 0; i < BOARD_SIZE; i++) {
                    g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, PANEL_SIZE - 1); // 繪製垂直線
                    g.drawLine(0, i * CELL_SIZE, PANEL_SIZE - 1, i * CELL_SIZE); // 繪製水平線
                }

                // 繪製旗子
                for (int i = 0; i < BOARD_SIZE; i++) {
                    for (int j = 0; j < BOARD_SIZE; j++) {
                        int x = j * CELL_SIZE; // 計算旗子的x座標
                        int y = i * CELL_SIZE; // 計算旗子的y座標

                        if (board[i][j] != 0) { // 如果該位置有棋子
                            g.setColor(board[i][j] == 1 ? BLACK_COLOR : WHITE_COLOR);  // 根據棋子類型設定顏色
                            g.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);  // 繪製圓形棋子
                        }
                    }
                }

                // 繪製預覽棋子
                if (previewRow != -1 && previewCol != -1) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // 設定透明度
                    g2d.setColor(isBlackTurn ? BLACK_COLOR : WHITE_COLOR);
                    int x = previewCol * CELL_SIZE;
                    int y = previewRow * CELL_SIZE;
                    g2d.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                    g2d.dispose();
                }
            }
        };
        gamePanel.setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE)); // 設定遊戲面板的首選尺寸
        gamePanel.setBackground(BOARD_COLOR); // 設定遊戲面板的背景顏色
        gamePanel.addMouseListener(new gomoku1MouseListener()); // 設定遊戲面板的滑鼠監聽器
        gamePanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (isGameOver) return;

                int x = e.getX() / CELL_SIZE;
                int y = e.getY() / CELL_SIZE;

                if (x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE && board[y][x] == 0) {
                    previewRow = y;
                    previewCol = x;
                } else {
                    previewRow = -1;
                    previewCol = -1;
                }

                gamePanel.repaint();
            }
        });

        statusBar = new JLabel(); // 建立狀態列的JLabe
        statusBar.setPreferredSize(new Dimension(PANEL_SIZE, 30)); // 設定狀態列的首選尺寸

        add(gamePanel, BorderLayout.CENTER); // 將遊戲面板加入視窗的中央位置
        add(statusBar, BorderLayout.SOUTH); // 將狀態列加入視窗的南邊位置

        initializeGame(); // 初始化遊戲

        pack(); // 調整視窗大小以符合內容的大小
        setLocationRelativeTo(null); // 設定視窗位置為置中
        setVisible(true);  // 顯示視窗
    }

    private void initializeGame() {
        isBlackTurn = true;
        isGameOver = false;
        board = new int[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = 0;
            }
        }

        repaint(); // 重新繪製遊戲面板，觸發paintComponent方法的呼叫，更新遊戲畫面
        updateStatusBar(); // 更新狀態列的內容，根據遊戲狀態更新顯示的訊息
    }

    private void updateStatusBar() {
        if (isGameOver) {
            JDialog dialog = createDialog("Game Over");
            Timer timer = new Timer(1000, e -> dialog.dispose());
            timer.setRepeats(false);
            timer.start();
            dialog.setVisible(true);
        } else {
            String turn = isBlackTurn ? "Black's Turn" : "White's Turn";
            JDialog dialog = createDialog(turn);
            Timer timer = new Timer(1000, e -> dialog.dispose());
            timer.setRepeats(false);
            timer.start();
            dialog.setVisible(true);
        }
    }

    private JDialog createDialog(String message) {
        JDialog dialog = new JDialog(this, "Notification", false); // 非模態對話框
        dialog.setUndecorated(true);
        dialog.setLayout(new BorderLayout());

        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 14)); // 調整字體大小
        messageLabel.setOpaque(true);
        messageLabel.setBackground(Color.WHITE);
        messageLabel.setForeground(Color.BLACK);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15)); // 調整內邊距

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3, true)); // 增加圓角效果
        panel.add(messageLabel, BorderLayout.CENTER);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setSize(200, 80); // 調整對話框大小

        int parentWidth = getWidth();
        int parentX = getX();
        int parentY = getY();
        dialog.setLocation(parentX + (parentWidth - dialog.getWidth()) / 2, parentY + 50);

        return dialog;
    }

    // 在遊戲結束時顯示對話框，提示玩家選擇
    private void showGameOverDialog() {
        String winner = isBlackTurn ? "White Wins!" : "Black Wins!"; // 因為 isBlackTurn 已經切換

        JDialog dialog = new JDialog(this, "Game Over", true);
        dialog.setLayout(new BorderLayout());

        JLabel messageLabel = new JLabel(winner, SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 18));
        messageLabel.setOpaque(true);
        messageLabel.setBackground(Color.WHITE);
        messageLabel.setForeground(Color.BLACK);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton replayButton = new JButton("Play Again");
        replayButton.setFont(new Font("Arial", Font.PLAIN, 14));
        replayButton.addActionListener(e -> {
            dialog.dispose();
            initializeGame();
        });

        JButton exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.PLAIN, 14));
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(replayButton);
        buttonPanel.add(exitButton);

        dialog.add(messageLabel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void checkWin(int row, int col) {
        int count = 1;

        // 水平方向
        for (int i = col - 1; i >= 0; i--) {
            if (board[row][i] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }
        for (int i = col + 1; i < BOARD_SIZE; i++) {
            if (board[row][i] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }

        if (count >= 5) {
            isGameOver = true;
            showGameOverDialog();
            return;
        }

        // 垂直方向
        count = 1;
        for (int i = row - 1; i >= 0; i--) {
            if (board[i][col] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }
        for (int i = row + 1; i < BOARD_SIZE; i++) {
            if (board[i][col] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }

        if (count >= 5) {
            isGameOver = true;
            showGameOverDialog();
            return;
        }

        // 左上到右下斜方向
        count = 1;
        for (int i = row - 1, j = col - 1; i >= 0 && j >= 0; i--, j--) {
            if (board[i][j] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }
        for (int i = row + 1, j = col + 1; i < BOARD_SIZE && j < BOARD_SIZE; i++, j++) {
            if (board[i][j] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }

        if (count >= 5) {
            isGameOver = true;
            showGameOverDialog();
            return;
        }

        // 右上到左下斜方向
        count = 1;
        for (int i = row - 1, j = col + 1; i >= 0 && j < BOARD_SIZE; i--, j++) {
            if (board[i][j] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }
        for (int i = row + 1, j = col - 1; i < BOARD_SIZE && j >= 0; i++, j--) {
            if (board[i][j] == board[row][col]) {
                count++;
            } else {
                break;
            }
        }

        if (count >= 5) {
            isGameOver = true;
            showGameOverDialog();
        }
    }

    private class gomoku1MouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (isGameOver) {
                return;
            }

            int mouseX = e.getX();
            int mouseY = e.getY();

            int col = mouseX / CELL_SIZE;
            int row = mouseY / CELL_SIZE;

            if (col >= 0 && col < BOARD_SIZE && row >= 0 && row < BOARD_SIZE && board[row][col] == 0) {
                board[row][col] = isBlackTurn ? 1 : 2; // 黑棋为1，白棋为2
                isBlackTurn = !isBlackTurn;
                repaint();

                checkWin(row, col);
                if (isGameOver) {
                    updateStatusBar();
                } else {
                    updateStatusBar();
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new gomoku1();
        });
    }

    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
        if (b) {
            JDialog dialog = createDialog("Black's Turn");
            Timer timer = new Timer(1000, e -> dialog.dispose());
            timer.setRepeats(false);
            timer.start();
            dialog.setVisible(true);
        }
    }
}
