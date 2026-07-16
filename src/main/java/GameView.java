import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;

// FXML Controller Class: GameView
// Betting phase screen: collects each player's Ante/Pair Plus wagers,
// sends them to the Server to be dealt and judged, and moves on to the
// HandView screen once the Server responds
public class GameView {
    //______________Variables Setup______________
    //BorderPane of the Game, Needed For FXML File
    @FXML private BorderPane gamePane;

    @FXML private Label phase;

    //First Game Phase: The Betting Phase
    //_____________________z_______________
    //FXML Deal Button and Dealer To Evaluate Inputs And Change To Next Phase
    @FXML private Button dealButton = new Button("Deal");
    @FXML private Button menuButton = new Button("Menu");

    //FXML Text Inputs and Labels for Player 1 Wagers
    @FXML private VBox player1Box;
    @FXML private TextField player1Ante;
    @FXML private TextField player1PairPlus;
    @FXML private Label player1Label;
    @FXML private Label player1LabelAnte;
    @FXML private Label player1LabelPairPlus;

    //FXML Text Inputs and Labels for Player 2 Wagers
    @FXML private VBox player2Box;
    @FXML private TextField player2Ante;
    @FXML private TextField player2PairPlus;
    @FXML private Label player2Label;
    @FXML private Label player2LabelAnte;
    @FXML private Label player2LabelPairPlus;

    //Player Variables
    private Player player1;
    private Player player2;

    //Dealer Variables
    private Dealer dealer;

    private boolean alreadyInitialize = false;

    //private Label outcome;
    //private Button resetButton;
    //private Button exitButton;
    //private Button changeThemeButton;
    //____________________________________


    // GameView's Methods: Initialize(), InitializeVariables(), LoadGame()
    // ________________________________________________________________________

    // Initialize() - Wires up the Deal and Menu button click handlers
    @FXML
    public void initialize() {
        // Deal: reads both players' bets, sends them to the Server, and once
        // the Server responds with dealt hands + results, moves to HandView
        dealButton.setOnAction(event -> {
            try {
                Stage stage = (Stage) gamePane.getScene().getWindow();
                if (!alreadyInitialize) {initializeVariables();}

                //Sets the ante and pair plus bets for player 1 from text to integer
                player1.setAnteBet(Integer.parseInt(player1Ante.getText()));
                player1.setPairPlusBet(Integer.parseInt(player1PairPlus.getText()));
                player1.setPlayBet();

                //Sets the ante and pair plus bets for player 2 from text to integer
                player2.setAnteBet(Integer.parseInt(player2Ante.getText()));
                player2.setPairPlusBet(Integer.parseInt(player2PairPlus.getText()));
                player2.setPlayBet();

                //Build the round request from both players' bets
                PokerInfo request = new PokerInfo();
                request.setGameState("BET_REQUEST");
                request.setPlayer1AnteBet(player1.getAnteBet());
                request.setPlayer1PairPlusBet(player1.getPairPlusBet());
                request.setPlayer2AnteBet(player2.getAnteBet());
                request.setPlayer2PairPlusBet(player2.getPairPlusBet());

                //Send the request and wait for the Server's response off the
                //JavaFX UI thread - a blocking network round-trip must never
                //run on the UI thread
                new Thread(() -> {
                    Client client = JavaFXTemplate.getClient();
                    client.sendData(request);
                    PokerInfo response = client.receivedData();

                    Platform.runLater(() -> {
                        try {
                            //Applying the hands the Server dealt onto the local Player/Dealer objects
                            player1.setHand(response.getPlayer1Hand());
                            player2.setHand(response.getPlayer2Hand());
                            dealer.setDealersHand(response.getDealerHand());

                            //Loads the HandView.fxml into handView
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/HandView.fxml"));
                            Parent handView = loader.load();

                            //Pass the details of both player1 and player2, plus the round result, to HandView
                            HandView hand = loader.getController();
                            hand.loadInfo(player1, player2, dealer, response);

                            //Set the new scene
                            stage.setScene(new Scene(handView, 800, 600));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }).start();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // Menu: loads the MenuView screen
        menuButton.setOnAction(event -> {
            try {
                //Loads the MenuView.fxml into menuView
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MenuView.fxml"));
                Parent MenuView = loader.load();

                //Pass the details of both player1 and player2 to MenuView
                MenuView menu = loader.getController();
                menu.loadMenu(player1, player2, dealer, "/views/GameView.fxml", null);

                //Set the new scene
                Stage stage = (Stage) menuButton.getScene().getWindow();
                stage.setScene(new Scene(MenuView, 800, 600));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // InitializeVariables() - Creates fresh Player/Dealer objects for a new game
    private void initializeVariables() {
        //Initializing The Players And The Dealer
        player1 = new Player();
        player2 = new Player();
        dealer = new Dealer();
    }

    // LoadGame() - Receives the players/dealer (and whether they're
    // already initialized) from whichever screen navigated here
    public void loadGame(Player p1, Player p2, Dealer d, boolean i) {
        player1 = p1; player2 = p2; dealer = d;
        alreadyInitialize = i;
    }
    //___________________________________________

    // ________________________________________________________________________
}

