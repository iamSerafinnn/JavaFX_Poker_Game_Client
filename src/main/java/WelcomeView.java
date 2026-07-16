import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

// FXML Controller Class: WelcomeView
// Controls the very first screen of the app, where the player can
// start a game, go to the menu, or exit
public class WelcomeView {

    // WelcomeView's Variables: FXML-injected controls
    // ____________________________________
    //Variables Used For The Welcome Screen
    @FXML AnchorPane welcomePane;
    @FXML private Button startButton;
    @FXML private Button exitButton;
    @FXML private Button menuButton;
    @FXML private TextField serverIpInput;
    @FXML private TextField serverPortInput;
    // ____________________________________


    // WelcomeView's Methods: Initialize()
    // ________________________________________________________________________

    // Initialize() - Wires up the Start, Exit, and Menu button click handlers
    @FXML
    public void initialize() {
        //When Start Button is clicked, connects to the Server on a background
        //thread (a blocking socket connect must never run on the JavaFX UI
        //thread), then switches to the game scene once connected
        startButton.setOnAction(event -> {
            String ip = serverIpInput.getText();
            int port = Integer.parseInt(serverPortInput.getText());
            Stage stage = (Stage) startButton.getScene().getWindow();

            new Thread(() -> {
                Client client = new Client();
                if (client.startClient(ip, port)) {
                    JavaFXTemplate.setClient(client);
                    Platform.runLater(() -> stage.setScene(JavaFXTemplate.getGameScene()));
                }
            }).start();
        });

        //When the exit button is clicked, it terminates the whole program
        exitButton.setOnAction(event -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ExitView.fxml"));
                Parent exitView = loader.load();

                ExitView exit = loader.getController();
                exit.load(new Player(), new Player(), new Dealer(), "/views/WelcomeView.fxml", "/views/WelcomeView.fxml", null);

                Stage stage = (Stage) exitButton.getScene().getWindow();
                stage.setScene(new Scene(exitView, 800, 600));
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        });

        // When the menu button is clicked, load the MenuView screen
        menuButton.setOnAction(event -> {
            try {
                //Loads the MenuView.fxml into menuView
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MenuView.fxml"));
                Parent MenuView = loader.load();

                //Pass the details of both player1 and player2 to MenuView
                MenuView menu = loader.getController();
                menu.loadMenu(new Player(), new Player(), new Dealer(), "/views/WelcomeView.fxml", null);

                //Set the new scene
                Stage stage = (Stage) menuButton.getScene().getWindow();
                stage.setScene(new Scene(MenuView, 800, 600));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ________________________________________________________________________
}
