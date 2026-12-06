package config;

import exceptions.InvalidConfigurationException;
import player.Player;
import rules.AlignmentWinCondition;
import rules.WinCondition;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import board.Board;
import engine.Game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GameLoader {

    public Game load(String filePath) throws IOException, InvalidConfigurationException {
        String text = Files.readString(Path.of(filePath));
        try{
            JSONObject json = new JSONObject(text);
            String name = json.getString("game");
            JSONObject board = json.getJSONObject("board");
            int rows = board.getInt("rows");
            int columns = board.getInt("columns");

            if (rows <=0 || columns <=0 ) {
                throw new InvalidConfigurationException("Invalid board: rows and columns must be greater than 0.");
            }

            Board boardObj = new Board(rows, columns ); 
            JSONArray symbols = json.getJSONObject("players").getJSONArray("symbols");
            char s1 = readSymbol(symbols, 0);
            char s2 = readSymbol(symbols, 1);

            if (s1==s2) {
                throw new InvalidConfigurationException("Invalid configuration file: Both of the players cannot have the same character");
            }

            Player p1 = new Player("Jogador 1", s1);
            Player p2 = new Player("Jogador 2", s2);
            JSONObject rules = json.getJSONObject("rules");
            JSONObject winConditionJson = rules.getJSONObject("winCondition");
            String type = rules.getJSONObject("winCondition").getString("type");
            int quantity = winConditionJson.getInt("quantity");

            if (quantity <= 0){
                throw new InvalidConfigurationException("Invalid configuration file: WinCondition quantity must be greater than 0.");
            }

            WinCondition winCondition;
            switch (type) {
            case "ALIGNMENT":
                winCondition = new AlignmentWinCondition(quantity);
                break;
            default:
                throw new InvalidConfigurationException("Unknown win condition type: " + type);
            }
            int piecesPerPlayer = rules.optInt("piecesPerPlayer", -1);
            boolean allowsMovement = rules.getBoolean("allowsMovement");
            if (allowsMovement && piecesPerPlayer <=0) {
                throw new InvalidConfigurationException("Invalid configuration file: piecesPerPlayer must be greater than 0 when movement is allowed");
            }
            if (allowsMovement && 2*piecesPerPlayer >= rows * columns) {
                throw new InvalidConfigurationException("Invalid configuration file: both players' pieces do not fit on the board");
            }

            return new Game(boardObj, p1, p2, winCondition, piecesPerPlayer, allowsMovement);
        }catch(JSONException e){
            throw new InvalidConfigurationException("Invalid configuration file: " + e.getMessage());
        }
    }
        private char readSymbol(JSONArray symbols, int index) throws InvalidConfigurationException {
                String s = symbols.getString(index);
                if (s.length() != 1) {
                    throw new InvalidConfigurationException("Invalid configuration file: All symbols need to have 1 character");
                }
                return s.charAt(0);
        }
}