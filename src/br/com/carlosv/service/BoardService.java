package br.com.carlosv.service;

import br.com.carlosv.model.Board;
import br.com.carlosv.model.GameStatus;
import br.com.carlosv.model.Space;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BoardService {

    private final static int BOARD_LIMIT = 9;

    private final Board board;

    public BoardService(final Map<String,String> gameConfig) {
        this.board = new Board(initBoard(gameConfig));
    }

    public List<List<Space>> getBoard(){
        return this.board.getBoard();
    }

    public void reset(){
        this.board.reset();
    }

    public boolean hasError(){
        return this.board.hasErrors();
    }

    public GameStatus getStatus(){
        return this.board.getStatus();
    }

    public boolean gameFinished(){
        return this.board.gameFinished();
    }

    private List<List<Space>> initBoard(Map<String, String> gameConfig) {
        List<List<Space>> rows = new ArrayList<>();
        for(int i = 0; i < BOARD_LIMIT; i++){
            rows.add(new ArrayList<>());
            for(int j = 0; j < BOARD_LIMIT; j++){
                var space = gameConfig.get("%s,%s".formatted(i,j));
                var expected = Integer.parseInt(space.split(",")[0]);
                var isFixed = Boolean.parseBoolean(space.split(",")[1]);
                var currentSpace = new Space(isFixed,expected);
                rows.get(i).add(currentSpace);
            }
        }
        return rows;
    }
}
