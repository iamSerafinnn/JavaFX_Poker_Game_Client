import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.ArrayList;

// FXML Controller Class: OutcomeView
// Final screen of a round: displays the win/lose/tie result and
// winnings the Server already computed for each player against the dealer
public class OutcomeView {

    // OutcomeView's Variables: FXML-injected controls and round results
    // ____________________________________
    @FXML private Label outcomeLabel;
    @FXML private Label player1Summary;
    @FXML private Label player2Summary;
    @FXML private Label dealerSummary;
    @FXML private Label p1Winnings;
    @FXML private Label p2Winnings;
    @FXML private Button confirmButton;

    private Player player1;
    private Player player2;
    private Dealer dealer;

    // The Server's computed result for this round, carried here from
    // HandView via loadOutcome()
    private PokerInfo roundResult;

    private int player1Result;
    private int player2Result;
    private int player1Winnings;
    private int player2Winnings;
    private boolean qualified;
    // ____________________________________


    // OutcomeView's Methods: Initialize(), LoadOutcome(), GetDealerSummary(),
    // GetHandType(), GetPairType(), GetCardValue(), GetPlayerSummary()
    // ________________________________________________________________________

    // Initialize() - Wires up the Confirm button to return to the MenuView
    public void initialize() {
        confirmButton.setOnAction(event -> {
            try {
                //Loads the MenuView.fxml into menuView
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MenuView.fxml"));
                Parent MenuView = loader.load();

                //Pass the details of both player1 and player2 to MenuView
                MenuView menu = loader.getController();
                menu.loadMenu(player1, player2, dealer, "/views/OutcomeView.fxml", roundResult);

                //Set the new scene
                Stage stage = (Stage) confirmButton.getScene().getWindow();
                stage.setScene(new Scene(MenuView, 800, 600));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // LoadOutcome() - Reads the Server's already-computed round result
    // (dealer qualification, win/lose/tie, winnings) and populates all
    // the summary labels. No hand comparison or winnings math happens
    // here anymore - the Server is the authority for both.
    public void loadOutcome(Player player1, Player player2, Dealer dealer, PokerInfo result) {
        this.player1 = player1;
        this.player2 = player2;
        this.dealer = dealer;
        this.roundResult = result;

        //Result = 1 (Dealer Wins), Result = 2 (Player Wins), Result = 0 (Tie)
        //These all come straight from the Server's response - it already
        //checked dealer qualification and compared hands
        qualified = result.isDealerQualified();
        player1Result = result.getPlayer1Result();
        player2Result = result.getPlayer2Result();

        //The Server already calculated each player's winnings for this round
        player1Winnings = result.getPlayer1Winnings();
        player2Winnings = result.getPlayer2Winnings();

        //Updates the winnings of both players
        player1.updateWinnings(player1Winnings);
        player2.updateWinnings(player2Winnings);

        player1Summary.setText(getPlayerSummary("Player One", player1, player1Result, player1Winnings));
        player2Summary.setText(getPlayerSummary("Player Two", player2, player2Result, player2Winnings));
        dealerSummary.setText(getDealerSummary(dealer, qualified));

        // Style player 1's winnings label green for a gain, red for a loss
        if (player1Winnings == 0 || player1Winnings > 0) {
            p1Winnings.setText("+$" + player1Winnings);
            p1Winnings.setStyle("-fx-font-family: 'Times New Roman'; -fx-alignment: center;" +
                    "-fx-font-size: 30px; -fx-text-fill: darkgreen; -fx-background-color: gray;" +
                    "-fx-pref-width: 150px; -fx-min-width: 150px; -fx-max-width: 150px;\n" +
                    "-fx-pref-height: 100px; -fx-min-height: 100px; -fx-max-height: 100px;" +
                    "-fx-border-color: black; -fx-font-weight: bold;");
        } else {
            p1Winnings.setText("-$" + (-1)*player1Winnings);
            p1Winnings.setStyle("-fx-font-family: 'Times New Roman'; -fx-alignment: center;" +
                    "-fx-font-size: 30px; -fx-text-fill: red; -fx-background-color: darkgray;" +
                    "-fx-pref-width: 150px; -fx-min-width: 150px; -fx-max-width: 150px;\n" +
                    "-fx-pref-height: 100px; -fx-min-height: 100px; -fx-max-height: 100px;" +
                    "-fx-border-color: black");
        }

        // Style player 2's winnings label green for a gain, red for a loss
        if (player2Winnings == 0 || player2Winnings > 0) {
            p2Winnings.setText("+$" + player2Winnings);
            p2Winnings.setStyle("-fx-font-family: 'Times New Roman'; -fx-alignment: center;" +
                    "-fx-font-size: 30px; -fx-text-fill: darkgreen; -fx-background-color: gray;" +
                    "-fx-pref-width: 150px; -fx-min-width: 150px; -fx-max-width: 150px;\n" +
                    "-fx-pref-height: 100px; -fx-min-height: 100px; -fx-max-height: 100px;" +
                    "-fx-border-color: black; -fx-font-weight: bold;");
        } else {
            p2Winnings.setText("-$" + (-1)*player2Winnings);
            p2Winnings.setStyle("-fx-font-family: 'Times New Roman'; -fx-alignment: center;" +
                    "-fx-font-size: 30px; -fx-text-fill: red; -fx-background-color: darkgray;" +
                    "-fx-pref-width: 150px; -fx-min-width: 150px; -fx-max-width: 150px;\n" +
                    "-fx-pref-height: 100px; -fx-min-height: 100px; -fx-max-height: 100px;" +
                    "-fx-border-color: black; -fx-font-weight: bold;");
        }
    }

    // GetDealerSummary() - Builds the dealer's result text: whether they
    // qualified with Queen high or better, plus their hand type
    private String getDealerSummary(Dealer dealer, boolean qualified) {
        String summary = " Summary Details:\n";
        if (!qualified) {
            summary += " Dealer does not have at least queen high\n" +
                    " Ante wager is pushed. Dealer Unqualified\n";
        } else {
            summary += " Dealer has at least queen high\n" +
                    " Dealer has qualified\n";
        }
        summary += getHandType(dealer.getDealersHand());
        return summary;
    }

    // GetHandType() - Converts a ThreeCardLogic.evalHand() code into a
    // human-readable description of the dealer's hand
    private String getHandType(ArrayList<Card> hand) {
        int handType = ThreeCardLogic.evalHand(hand);
        switch (handType) {
            case 1:
                return " Dealer has a Straight Flush\n";
            case 2:
                return " Dealer has a Three of a Kind of" + getCardValue(hand.get(0).getValue()) + "\n";
            case 3:
                return " Dealer has a Straight\n";
            case 4:
                return " Dealer has a Flush\n";
            case 5:
                return " Dealer has a Pair of " + getPairType(hand) + "\n";
            default:
                return " Dealer has a High Card\n";
        }
    }

    // GetPairType() - Given a hand that contains a pair, returns the
    // pluralized rank name of the paired cards (e.g. "Queens")
    private String getPairType(ArrayList<Card> hand) {
        if (hand.get(0).getValue() == hand.get(1).getValue()) {
            return getCardValue(hand.get(0).getValue()) + "s";
        } else {
            return getCardValue(hand.get(1).getValue()) + "s";
        }
    }

    // GetCardValue() - Converts a numeric card value into its display
    // name (Jack, Queen, King, Ace) or the number itself otherwise
    private String getCardValue(int value) {
        switch (value) {
            case 11:
                return "Jack";
            case 12:
                return "Queen";
            case 13:
                return "King";
            case 14:
                return "Ace";
            default:
                return "" + value;
        }
    }

    // GetPlayerSummary() - Builds a player's result text: win/lose/tie
    // against the dealer, Pair Plus outcome, and running total winnings
    private String getPlayerSummary(String PlayerName, Player player, int result, int winnings) {
        String summary = " Summary Details:\n";
        if (result == 2) {
            summary += " " + PlayerName + " beats dealer!\n";
        } else if (result == 1) {
            summary += " " + PlayerName + " loses to dealer!\n";
        } else if (result == 0) {
            summary += " " + PlayerName + " ties with dealer!\n";
        }

        int pairPlusWinnings = ThreeCardLogic.evalPPWinnings(player.getHand(), player.getPairPlusBet());

        if (pairPlusWinnings == 0 || pairPlusWinnings < 0) {
            summary += " " + PlayerName + " loses Pair Plus!\n (-$" + (-1)*pairPlusWinnings + " Pair Plus)\n";
        } else {
            summary += " " + PlayerName + " Wins Pair Plus!\n (+$" + pairPlusWinnings + " Pair Plus)\n";
        }

        summary+= " Now has " + player.getTotalWinnings() + " winnings\n";

        return summary;
    }

    // ________________________________________________________________________
}

