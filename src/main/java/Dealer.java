import java.util.ArrayList;

// Game Object Class: Dealer
public class Dealer {
    
    // Dealer's Variable: Deck and Hand
    // ____________________________________
    private Deck theDeck;
    private ArrayList<Card> dealersHand;
    // ____________________________________


    // Dealer's Methods: Constructor, DealHand(), SetDealersHand(),
    // GetDealersHand()
    // ________________________________________________________________________

    // Constructor: Initializes their deck and hand
    public Dealer() {
        theDeck = new Deck();
        dealersHand = new ArrayList<>();
    }

    // DealHand() - Dealer draws cards from the deck
    public ArrayList<Card> dealHand() {

        // Reshuffle if less than 34 cards left
        if(theDeck.size() <= 34) {
            theDeck.newDeck();
        }

        // Drawing cards
        ArrayList<Card> hand = new ArrayList<>();
        for(int i = 0; i < 3; i++) {
            hand.add(theDeck.remove(theDeck.size() - 1));
        }

        return hand;
    }

    // SetDealersHand() - Draws card from the deck and set
    // the dealers hand
    public void setDealersHand() {
        dealersHand = dealHand();
    }

    // GetDealersHand() - Retrieve dealers hand
    public ArrayList<Card> getDealersHand() {
        return dealersHand;
    }

    // SetDealersHand(hand) - Directly assigns a hand that was dealt
    // elsewhere (e.g. received from the Server over the network), without
    // drawing from this Dealer's own local Deck
    public void setDealersHand(ArrayList<Card> hand) {
        dealersHand = hand;
    }

    // HasQueenHigh() - Checks if the dealer's 3-card hand
    // qualifies to play a queen high house rule
    public boolean hasQueenHigh() {
        
        // Do nothing if the dealer's hand is empty
        if (dealersHand.isEmpty()) return false;

        // Get the highest card value in the dealer's hand
        int highestValue = 0;
        for (Card card : dealersHand) {
            highestValue = Math.max(highestValue, card.getValue());
        }

        // True if highest card value is queen or higher
        return highestValue >= 12;
    }

    // ________________________________________________________________________
}