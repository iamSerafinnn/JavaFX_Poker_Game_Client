import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Parent;
import javafx.util.Duration;
import javafx.scene.layout.StackPane;

// Application Entry Class: JavaFXTemplate
// The JavaFX Application subclass that boots the client: builds the
// welcome/game scenes, sets up the options menu bar, and exposes the
// shared scenes so other view controllers can switch between them
public class JavaFXTemplate extends Application {

	// JavaFXTemplate's Variables: Stage, Shared Scenes, and Game Objects
	// ____________________________________
	private Stage primaryStage;
	private static Scene welcomeScene;
	private static Scene gameScene;
	private Player playerOne;
	private Player playerTwo;
	private Dealer theDealer;
	private String currentTheme = "default";
	private static Client client;
	// ____________________________________


	// JavaFXTemplate's Methods: Main(), Start(), SetupMenuBar(),
	// ShowExitConfirmation(), ResetGame(), ToggleTheme(),
	// FadeTransitionBetweenScenes(), GetGameScene(), GetWelcomeScene()
	// ________________________________________________________________________

	// Main() - JVM entry point; hands off to JavaFX's launch()
	public static void main(String[] args) {
		launch(args);
	}

	// Start() - JavaFX lifecycle method: builds the Player/Dealer
	// objects, loads the welcome and game FXML scenes, wires up the menu
	// bar, then shows the welcome scene with a fade-in animation
	@Override
	public void start(Stage primaryStage) throws Exception {
		this.primaryStage = primaryStage;
		primaryStage.setTitle("3 Card Poker");

		// Initialize game objects
		playerOne = new Player();
		playerTwo = new Player();
		theDealer = new Dealer();

		// Load welcome scene
		FXMLLoader welcomeLoader = new FXMLLoader(getClass().getResource("/views/WelcomeView.fxml"));
		Parent welcomeRoot = welcomeLoader.load();
		welcomeScene = new Scene(welcomeRoot, 800, 600);
		welcomeScene.getStylesheets().add(getClass().getResource("/styles/default-theme.css").toExternalForm());

		// Load game scene
		FXMLLoader gameLoader = new FXMLLoader(getClass().getResource("/views/GameView.fxml"));
		Parent gameRoot = gameLoader.load();
		gameScene = new Scene(gameRoot, 800, 600);
		gameScene.getStylesheets().add(getClass().getResource("/styles/default-theme.css").toExternalForm());

		// Setup menu bar
		setupMenuBar((BorderPane) gameRoot);

		// Show welcome scene first
		primaryStage.setScene(welcomeScene);
		primaryStage.show();

		// Add welcome scene fade-in animation
		FadeTransition welcomeFade = new FadeTransition(Duration.seconds(1), welcomeRoot);
		welcomeFade.setFromValue(0.0);
		welcomeFade.setToValue(1.0);
		welcomeFade.play();
	}

	// SetupMenuBar() - Builds the "Options" menu (Exit, Fresh Start, New
	// Look) and attaches it to the top of the given game scene root
	private void setupMenuBar(BorderPane root) {
		MenuBar menuBar = new MenuBar();
		Menu optionsMenu = new Menu("Options");

		MenuItem exitItem = new MenuItem("Exit");
		exitItem.setOnAction(e -> showExitConfirmation());

		MenuItem freshStartItem = new MenuItem("Fresh Start");
		freshStartItem.setOnAction(e -> resetGame());

		MenuItem newLookItem = new MenuItem("New Look");
		newLookItem.setOnAction(e -> toggleTheme());

		optionsMenu.getItems().addAll(exitItem, freshStartItem, newLookItem);
		menuBar.getMenus().add(optionsMenu);

		root.setTop(menuBar);
	}

	// ShowExitConfirmation() - Opens a separate dialog stage asking the
	// player to confirm before exiting
	private void showExitConfirmation() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ExitConfirmation.fxml"));
			Parent exitDialog = loader.load();
			Scene exitScene = new Scene(exitDialog, 400, 200);
			exitScene.getStylesheets().add(getClass().getResource("/styles/" + currentTheme + "-theme.css").toExternalForm());

			Stage dialogStage = new Stage();
			dialogStage.setTitle("Exit Confirmation");
			dialogStage.setScene(exitScene);
			dialogStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// ResetGame() - Creates brand-new Player/Dealer objects and
	// fades/reloads the game scene to start over
	private void resetGame() {
		playerOne = new Player();
		playerTwo = new Player();
		theDealer = new Dealer();
		// Add animation for resetting
		fadeTransitionBetweenScenes(gameScene.getRoot(), () -> {
			// Reload game scene
			try {
				FXMLLoader gameLoader = new FXMLLoader(getClass().getResource("/views/GameView.fxml"));
				Parent gameRoot = gameLoader.load();
				gameScene.setRoot(gameRoot);
				setupMenuBar((BorderPane) gameRoot);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	// ToggleTheme() - Swaps between the "default" and "alternate"
	// stylesheets on the game scene, with a quick fade pulse animation
	private void toggleTheme() {
		currentTheme = currentTheme.equals("default") ? "alternate" : "default";
		String newTheme = "/styles/" + currentTheme + "-theme.css";

		gameScene.getStylesheets().clear();
		gameScene.getStylesheets().add(getClass().getResource(newTheme).toExternalForm());

		// Add animation for theme change
		FadeTransition themeFade = new FadeTransition(Duration.millis(500), gameScene.getRoot());
		themeFade.setFromValue(1.0);
		themeFade.setToValue(0.7);
		themeFade.setCycleCount(2);
		themeFade.setAutoReverse(true);
		themeFade.play();
	}

	// FadeTransitionBetweenScenes() - Fades the given root out, runs the
	// onFinished callback (typically to swap in new content), then fades back in
	private void fadeTransitionBetweenScenes(Parent root, Runnable onFinished) {
		FadeTransition fadeOut = new FadeTransition(Duration.millis(500), root);
		fadeOut.setFromValue(1.0);
		fadeOut.setToValue(0.0);

		FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
		fadeIn.setFromValue(0.0);
		fadeIn.setToValue(1.0);

		SequentialTransition seqTransition = new SequentialTransition(
				fadeOut,
				new PauseTransition(Duration.millis(100)),
				fadeIn
		);

		fadeOut.setOnFinished(e -> onFinished.run());
		seqTransition.play();
	}

	// GetGameScene() - Retrieve the shared game Scene so other
	// controllers (e.g. WelcomeView) can switch the stage to it
	public static Scene getGameScene() {
		return gameScene;
	}

	// GetWelcomeScene() - Retrieve the shared welcome Scene
	public static Scene getWelcomeScene() {
		return welcomeScene;
	}

	// GetClient() - Retrieve the shared, already-connected Client so
	// controllers loaded into the static gameScene (which never go through
	// loadGame()) can still reach the socket connection WelcomeView opened
	public static Client getClient() {
		return client;
	}

	// SetClient() - Called by WelcomeView once it has connected, so the
	// rest of the app can reach the same Client/socket connection
	public static void setClient(Client c) {
		client = c;
	}

	// ________________________________________________________________________
}
