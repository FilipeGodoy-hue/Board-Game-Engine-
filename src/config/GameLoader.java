package config;

import exceptions.InvalidConfigurationException;
import player.Player;
import rules.AlignmentWinCondition;
import rules.WinCondition;
import java.util.Set;
import java.util.HashSet;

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
            JSONObject playersJson = json.getJSONObject("players");
            JSONArray symbols = playersJson.getJSONArray("symbols");
            int count = playersJson.getInt("count");

            if (count != symbols.length()) {
                throw new InvalidConfigurationException("Invalid configuration file: players count does not match the number of symbols");
            }
            if (count < 2) {
                throw new InvalidConfigurationException("Invalid configuration file: at least 2 players are required");
            }

            Set<Character> usedSymbols = new HashSet<>();
            Player[] players = new Player[count];

            for (int i = 0; i < count; i++) {
                char symbol = readSymbol(symbols, i);
                if (!usedSymbols.add(symbol)) {
                    throw new InvalidConfigurationException("Invalid configuration file: players cannot share the same symbol");
                }
                players[i] = new Player("Jogador " + (i + 1), symbol);
            }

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
            if (allowsMovement && count*piecesPerPlayer >= rows * columns) {
                throw new InvalidConfigurationException("Invalid configuration file: both players' pieces do not fit on the board");
            }

            return new Game(boardObj, players, winCondition, piecesPerPlayer, allowsMovement);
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