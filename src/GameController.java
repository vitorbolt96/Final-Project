
public class GameController implements GameControllerRM<ColorImage> {

    private Game game;

    public GameController(Game game) {
        this.game = game;
    }

    private void copyImage(ColorImage src, ColorImage dest, int startX, int startY) {
        for (int x = 0; x < src.getWidth(); x++) {
            for (int y = 0; y < src.getHeight(); y++) {
                dest.setColor(startX + x, startY + y, src.getColor(x, y));
            }
        }
    }

    private ColorImage drawSquare(Color color, char symbol) {
        ColorImage img = new ColorImage(35, 35);

        for (int x = 0; x < 35; x++) {
            for (int y = 0; y < 35; y++) {
                img.setColor(x, y, color);
            }
        }

        if (symbol != ' ') {
            img.drawText(12, 6, "" + symbol, 18, new Color(255, 255, 255));
        }

        return img;
    }

    private ColorImage drawBoard(char[][] matrix, boolean isPlayer) {
        ColorImage board = new ColorImage(385, 385);

        Color water = new Color(50, 130, 210);
        Color fog = new Color(25, 45, 80);
        Color bg = new Color(15, 60, 120);
        Color missed = new Color(200, 200, 200);
        Color hit = new Color(220, 40, 40);
        Color ship = new Color(30, 140, 70);
        Color text = new Color(255, 255, 255);

        for (int x = 0; x < 385; x++) {
            for (int y = 0; y < 385; y++) {
                board.setColor(x, y, bg);
            }
        }

        for (int col = 0; col < 10; col++) {
            char letter = (char) ('A' + col);
            board.drawText((col + 1) * 35 + 12, 8, "" + letter, 16, text);
        }

        for (int row = 0; row < 10; row++) {
            int num = row + 1;
            int xPos = 12;

            if (num == 10) {
                xPos = 4;
            }

            board.drawText(xPos, (row + 1) * 35 + 8, "" + num, 16, text);

            for (int col = 0; col < 10; col++) {
                char cell = matrix[row][col];
                Color c = fog;
                char symbol = ' ';

                if (isPlayer) {
                    c = water;
                }

                if (cell == '•') {
                    c = missed;
                    symbol = '•';
                } else if (cell == 'X') {
                    c = hit;
                    symbol = 'X';
                } else if (isPlayer && cell >= '1' && cell <= '5') {
                    c = ship;
                    symbol = cell;
                }

                ColorImage sq = drawSquare(c, symbol);
                copyImage(sq, board, (col + 1) * 35, (row + 1) * 35);
            }
        }

        return board;
    }

    public ColorImage getImage() {
        ColorImage playerBoard = drawBoard(game.getPlayerMatrix(), true);
        ColorImage oppBoard = drawBoard(game.getOpponentMatrix(), false);

        ColorImage result = new ColorImage(840, 435);
        Color bg = new Color(15, 60, 120);

        for (int x = 0; x < 840; x++) {
            for (int y = 0; y < 435; y++) {
                result.setColor(x, y, bg);
            }
        }

        copyImage(playerBoard, result, 25, 25);
        copyImage(oppBoard, result, 430, 25);

        return result;
    }

    public void commandHandler(String cmd) {
        if (cmd == null) {
            cmd = "";
        }

        cmd = cmd.trim();

        if (cmd.equalsIgnoreCase("random") || cmd.length() == 0) {
            game.randomPlay();

            if (!game.isOver()) {
                game.opponentPlay();
            }

            return;
        }

        if (cmd.equalsIgnoreCase("exit")) {
            game.save("lastGame.txt");
            return;
        }

        if (cmd.equalsIgnoreCase("new")) {
            this.game = game.createNewGame();
            return;
        }

        if (cmd.startsWith("save")) {
            String filename = "lastGame.txt";

            if (cmd.length() > 4) {
                filename = cmd.substring(4).trim();

                if (filename.length() == 0) {
                    filename = "lastGame.txt";
                }
            }

            game.save(filename);
            return;
        }

        if (cmd.startsWith("load")) {
            String filename = "lastGame.txt";

            if (cmd.length() > 4) {
                filename = cmd.substring(4).trim();

                if (filename.length() == 0) {
                    filename = "lastGame.txt";
                }
            }

            game.loadFrom(filename);
            return;
        }

        if (cmd.length() >= 2) {
            char firstChar = cmd.charAt(0);

            if ((firstChar >= 'a' && firstChar <= 'j')
                    || (firstChar >= 'A' && firstChar <= 'J')) {

                int col = 0;

                if (firstChar >= 'a' && firstChar <= 'j') {
                    col = firstChar - 'a';
                } else {
                    col = firstChar - 'A';
                }

                String numPart = cmd.substring(1);
                int row = -1;

                if (numPart.equals("1")) row = 0;
                else if (numPart.equals("2")) row = 1;
                else if (numPart.equals("3")) row = 2;
                else if (numPart.equals("4")) row = 3;
                else if (numPart.equals("5")) row = 4;
                else if (numPart.equals("6")) row = 5;
                else if (numPart.equals("7")) row = 6;
                else if (numPart.equals("8")) row = 7;
                else if (numPart.equals("9")) row = 8;
                else if (numPart.equals("10")) row = 9;

                if (row != -1) {
                    game.manualPlayAt(row, col);

                    if (!game.isOver()) {
                        game.opponentPlay();
                    }

                    return;
                }
            }
        }

        IO.println("Invalid command or coordinate ...");
    }
}
