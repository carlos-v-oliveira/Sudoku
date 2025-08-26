import br.com.carlosv.model.Board;
import br.com.carlosv.model.GameStatus;
import br.com.carlosv.model.Space;
import br.com.carlosv.util.BoardTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class Main {

    private final static Scanner scanner = new Scanner(System.in);

    private static Board board = null;

    private final static int BOARD_LIMIT = 9;

    public static void main(String[] args) {
        final var initialPosition = Stream.of(args)
                    .collect(Collectors.toMap(
                            k -> k.split(";")[0],
                            v -> v.split(";")[1]
                    ));
        var option = -1;
        while (true){
            System.out.println("Choose one of the following options: ");
            System.out.println("1 - Start new game");
            System.out.println("2 - Insert a number");
            System.out.println("3 - Remove a number");
            System.out.println("4 - Check game status");
            System.out.println("5 - Reset game");
            System.out.println("6 - Exit");

            option = scanner.nextInt();

            switch(option){
                case 1 -> startGame(initialPosition);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showGameStatus();
                case 5 -> reset();
                case 6 -> System.exit(0);
                default -> System.out.println("Please select a valid option!");
            }
        }
    }

    private static void startGame(Map<String, String> initialPosition) {
        if(nonNull(board)){
            System.out.println("Game already started!");
            return;
        }
        List<List<Space>> rows = new ArrayList<>();
        for(int i = 0; i < BOARD_LIMIT; i++){
            rows.add(new ArrayList<>());
            for(int j = 0; j < BOARD_LIMIT; j++){
                var space = initialPosition.get("%s,%s".formatted(i,j));
                var expected = Integer.parseInt(space.split(",")[0]);
                var isFixed = Boolean.parseBoolean(space.split(",")[1]);
                var currentSpace = new Space(isFixed,expected);
                rows.get(i).add(currentSpace);
            }
        }
        board = new Board(rows);
        System.out.println("Board created.");
        showCurrentGame();
    }

    private static void inputNumber() {
        if(isNull(board)){
            System.out.println("Game has not been started!");
            return;
        }
        System.out.println("Insert the row where the value will be inserted: ");
        var row = runUntilValid(0,8);
        System.out.println("Insert the column where the value will be inserted: ");
        var col = runUntilValid(0,8);
        System.out.printf("Insert the value to be inserted in the position [%s,%s]: ", row, col);
        var number = runUntilValid(1,9);
        if(!board.changeValue(col, row, number)){
            System.out.printf("The position [%s,%s] has a fixed value. \n", row,col);
        } else {
            showCurrentGame();
            if(board.getStatus() == GameStatus.COMPLETE && !board.hasErrors()) {
                System.out.println("Game cleared! Congratulations!");
                board = null;
            } else if (board.getStatus() == GameStatus.COMPLETE) {
                showGameStatus();
            }
        }
    }

    private static void removeNumber() {
        if(isNull(board)){
            System.out.println("Game has not been started!");
            return;
        }
        System.out.println("Insert the row where the value will be removed: ");
        var row = runUntilValid(0,8);
        System.out.println("Insert the column where the value will be removed: ");
        var col = runUntilValid(0,8);
        if(!board.clearValue(col,row)){
            System.out.printf("The position [%s,%s] has a fixed value. \n", row,col);
        }
        showCurrentGame();
    }

    private static void showCurrentGame() {
        if(isNull(board)){
            System.out.println("Game has not been started!");
            return;
        }
        var args = new Object[81];
        var argPos = 0;
        for(int i = 0; i < BOARD_LIMIT;i++){
            for(var col : board.getBoard()){
               args[argPos++] = " "+ (isNull(col.get(i).getActual())? " " : col.get(i).getActual());
            }
        }
        System.out.println("Current game: ");
        System.out.printf((BoardTemplate.BOARD_TEMPLATE) + "\n", args);
    }

    private static void showGameStatus() {
        if(isNull(board)){
            System.out.println("Game has not been started!");
            return;
        }
        System.out.println("Game is "+ board.getStatus().getLabel());
        if(board.hasErrors()) System.out.println("Game has errors!");
    }

    private static void reset() {
        if(isNull(board)){
            System.out.println("Game has not been started!");
            showCurrentGame();
            return;
        }
        System.out.println("Are you sure? (y/n)");
        var selected = scanner.next();
        while (!selected.equalsIgnoreCase("y") && !selected.equalsIgnoreCase("n")){
            System.out.println("Please type y or n");
            selected = scanner.next();
        }

        if(selected.equalsIgnoreCase("y")) board.reset();

    }

    private static int runUntilValid(final int min, final int max){
        Optional<Integer> current;
        while (true) {
            System.out.printf("Insert a number between %s and %s: ", min, max);

            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                current = Optional.of(value);

                if (value >= min && value <= max) {
                    return current.get();
                } else {
                    System.out.println("Please insert a valid number.");
                }
            } else {
                System.out.println("Invalid input, please insert a number.");
                scanner.next();
            }
        }
    }
}