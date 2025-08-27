package br.com.carlosv.ui.custom.screen;

import br.com.carlosv.model.Space;
import br.com.carlosv.service.BoardService;
import br.com.carlosv.service.EventEnum;
import br.com.carlosv.service.NotifierService;
import br.com.carlosv.ui.custom.button.FinishGameButton;
import br.com.carlosv.ui.custom.button.GameStatusButton;
import br.com.carlosv.ui.custom.button.ResetButton;
import br.com.carlosv.ui.custom.frame.MainFrame;
import br.com.carlosv.ui.custom.input.NumberText;
import br.com.carlosv.ui.custom.panel.MainPanel;
import br.com.carlosv.ui.custom.panel.SudokuPanel;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static javax.swing.JOptionPane.YES_NO_OPTION;

public class MainScreen {

    private final static Dimension dimension = new Dimension(600,600);
    private final BoardService boardService;
    private final NotifierService notifierService;
    private JButton finishGameButton;
    private JButton gameStatusButton;
    private JButton resetButton;

    public MainScreen(final Map<String,String> gameConfig) {
        this.boardService = new BoardService(gameConfig);
        this.notifierService = new NotifierService();
    }

    public void buildMainScreen(){
        JPanel mainPanel = new MainPanel(dimension);
        JFrame mainFrame = new MainFrame(dimension,mainPanel);
        for(int r = 0; r < 9; r+=3){
            var endRow = r + 2;
            for(int c = 0; c < 9; c+=3){
                var endColumn = c + 2;
                var spaces = getSpacesFromSector(boardService.getBoard(),c,r,endColumn,endRow);
                mainPanel.add(generateSection(spaces));
            }
        }
        addResetButton(mainPanel);
        addGameStatusButton(mainPanel);
        addFinishGameButton(mainPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private JPanel generateSection(final List<Space> spaces){
        List<NumberText> fields = new ArrayList<>(spaces.stream().map(NumberText::new).toList());
        fields.forEach(t -> notifierService.subscriber(EventEnum.CLEAR_SPACE,t));
        return new SudokuPanel(fields);
    }

    private List<Space> getSpacesFromSector(final List<List<Space>> spaces, final int initCol, final int initRow, final int endCol, final int endRow){
        List<Space> spaceSector = new ArrayList<>();
        for(int r = initRow; r <= endRow; r++){
            for(int c = initCol; c <= endCol; c++){
                spaceSector.add(spaces.get(c).get(r));
            }
        }
        return spaceSector;
    }

    private void addResetButton(JPanel mainPanel) {
        resetButton = new ResetButton(e -> {
            var dialogResult = JOptionPane.showConfirmDialog(
                    null,
                    "Are you sure you want to reset the game?",
                    "Reset Game",
                    YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if(dialogResult == 0) {
                boardService.reset();
                notifierService.notify((EventEnum.CLEAR_SPACE));
            }
        });
        mainPanel.add(resetButton);
    }

    private void addGameStatusButton(JPanel mainPanel) {
        gameStatusButton = new GameStatusButton(e -> {
            var hasError = boardService.hasError();
            var gameStatus = boardService.getStatus();
            var message = switch(gameStatus){
                case NON_STARTED -> "The game has not been initiated";
                case INCOMPLETE -> "The game is incomplete";
                case COMPLETE -> "The game is complete";
            };
            message += hasError ? " and has errors." : ".";
            JOptionPane.showMessageDialog(null, message);
        });;
        mainPanel.add(gameStatusButton);
    }

    private void addFinishGameButton(JPanel mainPanel) {
        finishGameButton = new FinishGameButton(e -> {
            if(boardService.gameFinished()){
                JOptionPane.showMessageDialog(null, "Congratulation, you have cleared the game.");
                resetButton.setEnabled(false);
                gameStatusButton.setEnabled(false);
                finishGameButton.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(null,"Your game has inconsistencies, please check again.");
            }
        });
        mainPanel.add(finishGameButton);
    }
}
