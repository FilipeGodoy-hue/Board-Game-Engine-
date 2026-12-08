import javax.swing.*;
import config.GameLoader;
import java.awt.*;
import engine.Game;
import exceptions.InvalidConfigurationException;
import java.io.IOException;
import board.Position;

public class GuiMain {

        private static Position selectedPosition = null;

        public static void main(String[] args) {
            String[] options = {"Tic-Tac-Toe", "Picaria"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Escolha o jogo:",
                    "Board Game Engine",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            String path;
            if (choice == 0) {
                path = "games/tic_tac_toe.json";
            } else if (choice == 1) {
                path = "games/picaria.json";
            } else {
                return;
            }

            try {
                Game game = new GameLoader().load(path);
                buildWindow(game);
            } catch (IOException | InvalidConfigurationException e) {
                JOptionPane.showMessageDialog(null, "Erro ao carregar jogo: " + e.getMessage());
            }
        }

        private static void buildWindow(Game game) {
            JFrame frame = new JFrame("Board Game Engine");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            int rows = game.getBoard().getRows();
            int columns = game.getBoard().getColumns();

            JPanel boardPanel = new JPanel(new GridLayout(rows, columns));
            JButton[][] buttons = new JButton[rows][columns];

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < columns; j++) {
                    JButton button = new JButton("");
                    button.setFont(new Font("Arial", Font.PLAIN, 20));
                    button.setPreferredSize(new Dimension(60, 60));

                    int row = i;
                    int column = j;
                    button.addActionListener(e -> handleClick(game, buttons, button, row, column));

                    buttons[i][j] = button;
                    boardPanel.add(button);
                }
            }

            frame.add(boardPanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }
    private static void disableAllButtons(JButton[][] buttons) {
        for (JButton[] row : buttons) {
            for (JButton button : row) {
                button.setEnabled(false);
            }
        }
    }
    private static void handleClick(Game game, JButton[][] buttons, JButton button, int row, int column) {
        try {
            Position pos = new Position(row, column);
            char symbol = game.getCurrentPlayer().getSymbol();

            if (game.isMovementPhase()) {
                if (selectedPosition == null) {
                    selectedPosition = pos;
                    return;
                } else {
                    game.moveAt(selectedPosition, pos);
                    buttons[selectedPosition.getRow()][selectedPosition.getColumn()].setText("");
                    button.setText(String.valueOf(symbol));
                    selectedPosition = null;
                }
            } else {
                game.placeAt(pos);
                button.setText(String.valueOf(symbol));
            }

            if (game.isWin()) {
                JOptionPane.showMessageDialog(null, symbol + " venceu!");
                disableAllButtons(buttons);
                return;
            }
            if (game.isDraw()) {
                JOptionPane.showMessageDialog(null, "Empate!");
                disableAllButtons(buttons);
                return;
            }
            game.advanceTurn();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            selectedPosition = null;
        }
    }
    }
