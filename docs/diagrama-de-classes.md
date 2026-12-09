# Diagrama de classes

Diagrama da versão atual do projeto. O GitHub desenha o bloco abaixo sozinho; a mesma figura está em `diagrama-de-classes.png`, para quem abrir o arquivo fora do GitHub.

```mermaid
classDiagram
    direction TB

    class Main {
        +main(args) void
    }

    class GuiMain {
        -selectedPosition : Position
        +main(args) void
        -buildWindow(game) void
        -handleClick(game, buttons, button, row, column) void
        -disableAllButtons(buttons) void
    }

    class GameLoader {
        +load(filePath) Game
        -readSymbol(symbols, index) char
    }

    class Game {
        -board : Board
        -players : Player[]
        -currentPlayerIndex : int
        -scanner : Scanner
        -winCondition : WinCondition
        -piecesPerPlayer : int
        -allowsMovement : boolean
        +play() void
        +getBoard() Board
        +getCurrentPlayer() Player
        +isMovementPhase() boolean
        +placeAt(pos) void
        +moveAt(from, to) void
        +isWin() boolean
        +isDraw() boolean
        +advanceTurn() void
        -switchTurn() void
        -readPosition() Position
    }

    class Board {
        -grid : char[][]
        -rows : int
        -columns : int
        +getRows() int
        +getColumns() int
        +isValidPosition(pos) boolean
        +isEmpty(pos) boolean
        +placePiece(pos, symbol) void
        +movePiece(from, to, symbol) void
        +getPiece(pos) char
        +countPieces(symbol) int
        +isFull() boolean
        +print() void
    }

    class Position {
        -row : int
        -column : int
        +getRow() int
        +getColumn() int
        +toString() String
    }

    class Player {
        -name : String
        -symbol : char
        +getName() String
        +getSymbol() char
    }

    class WinCondition {
        <<interface>>
        +isMet(board, symbol) boolean
    }

    class AlignmentWinCondition {
        -quantity : int
        +AlignmentWinCondition(quantity)
        +isMet(board, symbol) boolean
        -checkDirection(board, symbol, row, col, rowStep, colStep) boolean
    }

    class InvalidMoveException
    class InvalidPositionException
    class InvalidConfigurationException

    Exception <|-- InvalidMoveException
    Exception <|-- InvalidPositionException
    Exception <|-- InvalidConfigurationException

    WinCondition <|.. AlignmentWinCondition

    Game *-- Board
    Game *-- "2..*" Player
    Game --> WinCondition
    Board ..> Position
    GuiMain --> Position
    AlignmentWinCondition ..> Board

    Main ..> GameLoader : usa
    Main ..> Game : joga
    GuiMain ..> GameLoader : usa
    GuiMain ..> Game : chama os passos do turno
    GameLoader ..> Game : cria
    GameLoader ..> InvalidConfigurationException : lança
    Board ..> InvalidMoveException : lança
    Board ..> InvalidPositionException : lança
```

## Como ler

Setas tracejadas indicam dependência: uma classe usa a outra sem guardá-la como atributo. O losango preenchido indica composição: o `Game` guarda o `Board` e os jogadores (dois ou mais, conforme o JSON). A seta cheia do `Game` para `WinCondition` é uma associação: o jogo guarda uma regra de vitória, mas só conhece a interface, não a implementação.

As exceções `InvalidMoveException` e `InvalidPositionException` também são capturadas pelo `Game`, que mostra a mensagem e repete a jogada. A `InvalidConfigurationException` é capturada em `Main` e `GuiMain`. Essas setas de captura foram omitidas para o desenho não ficar poluído.

## O que mudou desde a versão anterior

- `GuiMain` é novo: a interface gráfica em Swing. Ela usa o mesmo `GameLoader` e o mesmo `Game` do terminal, e chama os passos do turno (`placeAt`, `moveAt`, `isWin`, `isDraw`, `advanceTurn`) em vez do `play()`.
- `Game` agora recebe um array de jogadores e passa a vez com `% players.length`, então aceita mais de dois jogadores. Ganhou os métodos públicos usados pela interface gráfica.
- `AlignmentWinCondition` recebe `quantity` e confere `quantity` peças seguidas em quatro direções (horizontal, vertical e as duas diagonais), em qualquer tamanho de tabuleiro.
- `GameLoader` lê `players.count` e `winCondition.quantity`, e usa um `HashSet` para detectar símbolos repetidos. O `HashSet` é usado só dentro do método, por isso não aparece no diagrama.