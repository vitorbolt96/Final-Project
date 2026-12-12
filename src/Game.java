import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Game implements GameRM<Game> {

	public final static char WATER_CHAR = ' ';
	public final static char HIT_CHAR = 'X';
	public final static char MISS_CHAR = '•';

	private char[][] playerMatrix;
	private char[][] opponentMatrix;

	public Game() {
		playerMatrix = copyMatrix(Params.DEFAULT_PLAYER_MATRIX);
		opponentMatrix = copyMatrix(Params.DEFAULT_OPPONENT_MATRIX);
	}

	public Game(char[][] player, char[][] opponent) {
		playerMatrix = copyMatrix(player);
		opponentMatrix = copyMatrix(opponent);
	}

	public char[][] getPlayerMatrix() {
		return copyMatrix(playerMatrix);
	}

	public char[][] getOpponentMatrix() {
		return copyMatrix(opponentMatrix);
	}

	public String toString() {
		return matrixToString("Player: ", playerMatrix) + matrixToString("Opponent: ", opponentMatrix);
	}

	public static String matrixToString(String title, char[][] matrix){
		String result = title + " \n   A B C D E F G H I J\n";

		for (int i = 0; i < 10; i++) {
			int numLinha = i + 1;
			if (numLinha < 10)
				result += " ";
			result += numLinha + " |";
			for (int j = 0; j < 10; j++) {
				result += matrix[i][j] + "|";
			}
			result += "\n";
		}
		return result;
	}

	public void manualPlayAt(int row, int col) {
		if(row < 0 || row > 10 || col < 0 || col > 10){
			IO.println("Coordenada fora do tabuleiro.");
			return;
		}
		if(opponentMatrix[row][col] == 'X' || opponentMatrix[row][col] == '•'){
			IO.println("Posição já jogada.");
			return;
		}
		if(opponentMatrix[row][col] == ' '){
			opponentMatrix[row][col] = '•';
			IO.println("Tiro na água!");
		}
		if(opponentMatrix[row][col] >= '1' && opponentMatrix[row][col] <= '5'){
			char boatType = opponentMatrix[row][col];
			opponentMatrix[row][col] = 'X';
			IO.println("O barco de " + boatType + " de comprimento foi atingido!");
		}
		// Criar verificacao de se o barco afundou
	}

	public void randomPlay() {
		int row = (int) (Math.random() * 10);
		int col = (int) (Math.random() * 10);

		while(opponentMatrix[row][col] == '•' || opponentMatrix[row][col] == 'X'){
			row = (int) (Math.random() * 10);
			col = (int) (Math.random() * 10);
		}
		manualPlayAt(row, col);
	}

	public void opponentPlay(){
		int row = (int) (Math.random() * 10);
		int col = (int) (Math.random() * 10);

		while(playerMatrix[row][col] == '•' || playerMatrix[row][col] == 'X'){
			row = (int) (Math.random() * 10);
			col = (int) (Math.random() * 10);
		}
		char letterCol = (char) ('A' + col);
		int numberRow = row + 1;

		if(playerMatrix[row][col] == ' '){
			playerMatrix[row][col] = '•';
			IO.println("O oponente jogou em " + letterCol + numberRow + " e acertou a água!");
		}
		if (playerMatrix[row][col] >= '1' && playerMatrix[row][col] <= '5'){
			char shipType = playerMatrix[row][col];
			playerMatrix[row][col] = 'X';
			IO.println("O oponente jogou em " + letterCol + numberRow + " e acertou um barco de " + shipType + " comprimento!");
		}
	}

	public boolean playerWon() {
		return !hasShips(opponentMatrix);
	}

	public boolean opponentWon() {
		return !hasShips(playerMatrix);
	}

	public boolean isOver() {
		return playerWon() || opponentWon();
	}

	public void save(String filename) {
		if (filename == null) {
			filename = "lastGame.txt";
		}

		try {
			PrintWriter writer = new PrintWriter(new File(filename));

			for (int i = 0; i < 10; i++) {
				for (int j = 0; j < 10; j++) {
					writer.print(playerMatrix[i][j]);
				}
				writer.println();
			}

			writer.println("-------------------");

			for (int i = 0; i < 10; i++) {
				for (int j = 0; j < 10; j++) {
					writer.print(opponentMatrix[i][j]);
				}
				writer.println();
			}

			writer.close();

		} catch (FileNotFoundException e) {
			IO.println("Erro ao escrever no ficheiro " + filename);
		}
	}

	public void loadFrom(String filename) {
		if(filename == null){
			filename = "lastGame.txt";
		}
		try {
			Scanner scanner = new Scanner(new File(filename));

			for(int i = 0; i < 10; i++){
				if(scanner.hasNextLine()){
					String line = scanner.nextLine();
					for(int j = 0; j < 10 && j < line.length(); j++){
					playerMatrix[i][j] = line.charAt(j);
					}
				}
			}
			if(scanner.hasNextLine()){
				scanner.nextLine();
			}

			for(int i = 0; i < 10; i++){
				if(scanner.hasNextLine()){
					String line = scanner.nextLine();
					for(int j = 0; j < 10 && j < line.length(); j++){
						opponentMatrix[i][j] = line.charAt(j);
					}
				}
			}

		} catch (FileNotFoundException e){
			IO.println("Erro ao carregar o ficheiro " + filename);
		}
	}

	private static char[][] generateRandomBoard() {
		char[][] board = new char[10][10];

		for (int i = 0; i < 10; i++) {
			for (int j = 0; j < 10; j++) {
				board[i][j] = ' ';
			}
		}

		int[] shipSizes = {5, 4, 3, 2, 2, 1, 1, 1, 1};

		for (int size : shipSizes) {
			boolean placed = false;

			while (!placed) {
				int row = (int) (Math.random() * 10);
				int col = (int) (Math.random() * 10);

				boolean isHorizontal = false;
				if (Math.random() < 0.5) {
					isHorizontal = true;
				}

				boolean canPlace = true;

				for (int k = 0; k < size; k++) {
					int r = row;
					int c = col;

					if (isHorizontal) {
						c = col + k;
					} else {
						r = row + k;
					}

					if (r < 0 || r >= 10 || c < 0 || c >= 10) {
						canPlace = false;
					} else {

						for (int i = r - 1; i <= r + 1; i++) {
							for (int j = c - 1; j <= c + 1; j++) {
								if (i >= 0 && i < 10 && j >= 0 && j < 10) {
									if (board[i][j] != ' ') {
										canPlace = false;
									}
								}
							}
						}
					}
				}

				if (canPlace) {
					char shipChar = (char) ('0' + size);

					for (int k = 0; k < size; k++) {
						int r = row;
						int c = col;

						if (isHorizontal) {
							c = col + k;
						} else {
							r = row + k;
						}

						board[r][c] = shipChar;
					}

					placed = true;
				}
			}
		}

		return board;
	}

	public Game createNewGame() {
		char[][] pBoard = generateRandomBoard();
		char[][] oBoard = generateRandomBoard();

		return new Game(pBoard, oBoard);
	}

	static char[][] copyMatrix(char[][] matrix) {
		char[][] copy = new char[10][10];
		for (int i = 0; i < 10; i++) {
			for (int j = 0; j < 10; j++) {
				copy[i][j] = matrix[i][j];
			}
		}
		return copy;
	}

	static boolean hasShips(char[][] matrix){
		for(int i = 0; i < 10; i++){
			for(int j = 0; j < 10; j++){
				if(matrix[i][j] >= '1' && matrix[i][j] <= '5')
					return true;
			}
		}
		return false;
	}

	static void main() {
		Game test = new Game();
		System.out.println(test.toString());

	}
}