import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

// FXML Controller Class: ExitView
// Confirmation screen shown when the player tries to exit; lets them
// quit the program entirely or return to whichever screen they came from
public class ExitView {

    // ExitView's Variables: FXML-injected controls and carried-over game state
    // ____________________________________
    //Variables Used For The Welcome Screen
    @FXML private Button exitButton;
    @FXML private Button returnButton;

    private Player player1;
    private Player player2;
    private Dealer dealer;
    private String previousView;
    private String prevPrevView;

    // The most recent round's Server result, carried along so returning to
    // HandView/OutcomeView/MenuView can redisplay it correctly
    private PokerInfo roundResult;
    // ____________________________________


    // ExitView's Methods: Initialize(), LoadReturnPhase(), Load()
    // ________________________________________________________________________

    // Initialize() - Wires up the Exit (quit program) and Return (go back) buttons
    @FXML
    public void initialize() {
        exitButton.setOnAction(event -> {
            try {
                //Initializing the stage
                Stage stage = (Stage) exitButton.getScene().getWindow();
                //Closing the stage
                stage.close();
                //Terminating the program
                System.exit(0);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        returnButton.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(previousView));
                Parent loadView = loader.load();

                loadReturnPhase(previousView, loadView, loader);

                Stage stage = (Stage) exitButton.getScene().getWindow();
                stage.setScene(new Scene(loadView, 800, 600));

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // LoadReturnPhase() - Restores player/dealer state into whichever
    // screen (Game, Hand, Outcome, or Menu) the player is returning to
    private void loadReturnPhase(String pv, Parent loadView, FXMLLoader loader) {
        if (pv == "/views/GameView.fxml") {
            GameView view = loader.getController();
            view.loadGame(player1, player2, dealer, false);
        } else if (pv == "/views/HandView.fxml") {
            HandView view= loader.getController();
            view.loadInfo(player1, player2, dealer, roundResult);
        } else if (pv == "/views/OutcomeView.fxml") {
            OutcomeView view = loader.getController();
            view.loadOutcome(player1, player2, dealer, roundResult);
        } else if (pv == "/views/MenuView.fxml") {
            MenuView view = loader.getController();
            view.loadMenu(player1, player2, dealer, prevPrevView, roundResult);
        }
    }

    // Load() - Passes in both players, the dealer, the previous/
    // previous-previous view paths, and the most recent round result (if
    // any) so the return button knows where to go and what to redisplay
    public void load(Player p1, Player p2, Dealer d, String pV, String ppV, PokerInfo result) {
        player1 = p1; player2 = p2; dealer = d;
        previousView = pV; prevPrevView = ppV;
        roundResult = result;
    }

    // ________________________________________________________________________
}
