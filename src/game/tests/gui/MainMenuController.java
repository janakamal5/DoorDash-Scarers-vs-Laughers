package game.tests.gui;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.effect.DropShadow;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainMenuController {

    private final Stage stage;

    // ── File Paths ──────────────────────────────────────────────────────────
    private final String WOOD_BG    = "wooden-material-textured-surface-wood-comic-background-in-cartoon-style-wall-panel-for-game-ui-design-illustration-vector.jpg";
    private final String STONE_BG   = "stone-wall-from-bricks-rock-game-background-in-cartoon-style-seamless-textured-surface-ui-game-asset-road-or-floor-material-illustration-vector.jpg";
    private final String LOGO_IMG   = "logo_transparent.png";
    private final String DOOR_GIF   = "bc62a5ce0bd1adae5884dc81fe48a79a.gif";
    private final String TEKKEN_BG    = "ChatGPT Image May 22, 2026, 08_31_54 AM.png";
    private final String SELECTION_BG    = "selection_bg.png";
    private final String WOOD_BOARD_BG   = "wood_board_bg.jpg";
    private final String BELT_IMG        = "belt.png";
    private final String SOCK_CELL_IMG   = "sock.png";
    private final String SOCK_ARROW_IMG  = "sock_arrow.png";
    private final String SCARER_CELL_IMG = "scarer_cell_door.png";
    private final String LAUGHER_CELL_IMG= "laugher_cell_door.png";
    private final String CARD_CELL_IMG   = "card_cell.png";
    private final String BOOS_DOOR_IMG = "transparent_background_image.fd3033ce-51d1-484a-8f5f-102aaf7cf99f.4c505a1d-396d-44f4-aabe-cce2db87246c.png";
    private final String MUSIC_FILE    = "01___Main_Theme_-_Monsters__Inc_OST.mp3";
    private final String SCARER_DOOR_CLOSED  = "scarer_door_closed.png";
    private final String SCARER_DOOR_OPEN    = "scarer_door_open.png";
    private final String LAUGHER_DOOR_CLOSED = "laugher_door_closed.png";
    private final String LAUGHER_DOOR_OPEN   = "laugher_door_open.png";

    // ── Sound Effects ─────────────────────────────────────────────────────────
    private final String SFX_RANDOM      = "1779873709864_Random.wav";
    private final String SFX_DICE        = "1779873709863_dice.mpeg";
    private final String SFX_SOCK        = "1779873709863_Sock.wav";
    private final String SFX_LADDER      = "1779873709864_ladder.mpeg";
    private final String SFX_SCARER_DOOR = "1779873709862_Scarer_door.mpeg";
    private final String SFX_LAUGHER_DOOR= "1779874514079_Laugher.mpeg";
    private final String SFX_CARD        = "1779873709863_card.mpeg";
    private final String SFX_FOOTSTEP   = "footstep.mp3";  // one-step sound

    // ── Music ─────────────────────────────────────────────────────────────────
    private MediaPlayer mediaPlayer;
    private MediaPlayer randomSfxPlayer;   // looping random SFX during character selection
    private MediaPlayer diceSfxPlayer;
    private MediaPlayer boardSfxPlayer;    // for one-shot board events
    private MediaPlayer doorSfxPlayer;     // dedicated door sound — not interrupted by other sfx
    private MediaPlayer footstepPlayer;    // step-by-step movement sound

    // ── Random door cells (computed once per board init) ─────────────────────
    private java.util.Set<Integer> randomDoorCells = new java.util.HashSet<>();

    // ── Monster Data  [name, monsterType, description, startEnergy, imageFile] ──
    private final String[][] SCARER_MONSTERS = {
        {"James P. Sullivan", "Dynamo",      "The top scarer at Monsters Inc. A mighty Dynamo whose energy gains are DOUBLED. Powerup: Freezes the opponent for one full turn.", "300", "sulley.png"},
        {"Randall Boggs",     "Schemer",     "Sneaky and cunning. A Schemer who pockets +10 extra energy on every gain. Powerup: Chain Attack — steals energy from every enemy.", "20",  "randall.png"},
        {"Roz",               "MultiTasker", "Always watching. A MultiTasker who moves at half speed but receives +200 bonus energy. Powerup: Focus Mode (normal speed 2 turns).", "100", "roz.png"},
        {"Henry J. Waternoose","Schemer",    "Witty and strategic CEO. A Schemer who earns +10 on every canister fill. Powerup: Chain Attack across all stationed monsters.",        "70",  "waternoose.png"}
    };

    private final String[][] LAUGHER_MONSTERS = {
        {"Mike Wazowski", "Dasher",      "Fast and funny. A Dasher who always moves at DOUBLE speed. Powerup: Momentum Rush — 3x movement for 3 turns!",               "100", "mike.png"},
        {"Celia Mae",     "MultiTasker", "Organized receptionist. A MultiTasker who moves at half speed but gets +200 bonus energy on every canister fill.",             "50",  "celia.png"},
        {"Fungus",        "Dasher",      "Timid but speedy assistant. A Dasher who moves at 2x speed. Powerup: Momentum Rush — triple movement for 3 turns!",           "50",  "fungus.png"},
        {"Yeti",          "Dynamo",      "Banished snow monster. A Dynamo whose every energy gain is doubled. Powerup: Freezes the opponent for one full turn.",         "100", "yeti.png"}
    };

    // ── Game State ────────────────────────────────────────────────────────────
    private int    playerPos        = 0,  opponentPos      = 0;
    private int    playerEnergy     = 300, opponentEnergy   = 100;
    private boolean playerHasShield = false, opponentHasShield = false;
    private int    confusionTurns   = 0;
    private boolean isPlayerTurn    = true;   // NEW: tracks whose turn it is
    private int    playerMomentum   = 0;      // Dasher momentum turns remaining (player)
    private int    opponentMomentum = 0;      // Dasher momentum turns remaining (opponent)
    private int    playerFocusTurns = 0;      // MultiTasker focus turns (player)
    private int    opponentFocusTurns = 0;    // MultiTasker focus turns (opponent)
    private boolean opponentFrozen  = false;  // Dynamo freeze (opponent)
    private boolean playerFrozen    = false;  // Dynamo freeze (player)

    private String[] activePlayer;
    private String[] activeOpponent;

    // ── UI References ─────────────────────────────────────────────────────────
    private Label   playerNameLbl,   playerTypeLbl,    playerDescLbl,    playerEnergyLbl, playerShieldLbl;
    private Label   opponentNameLbl, opponentTypeLbl,  opponentDescLbl,  opponentEnergyLbl, opponentShieldLbl;
    private Label   gameStatusLbl;
    private VBox    playerPanel,     opponentPanel;
    private StackPane playerPortraitFrame, opponentPortraitFrame;
    private Circle  playerToken,     opponentToken;
    private StackPane[] cellPanes;

    // ── Dice canvases — one per side panel ───────────────────────────────────
    private Canvas  playerDiceCanvas, opponentDiceCanvas;
    private Timeline playerDiceAnim,  opponentDiceAnim;

    // Cell type sets — randomized each game
    private int[]                      CARD_CELL_INDICES;
    private java.util.Set<Integer>     sockCells;
    private java.util.Set<Integer>     beltCells;
    private java.util.Map<Integer,String> doorTypeMap = new java.util.HashMap<>(); // cell → "SCARER" or "LAUGHER"
    private java.util.Map<Integer,Integer> sockDestMap = new java.util.HashMap<>(); // sock cell → destination cell
    private java.util.Map<Integer,String> monsterCells;

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color PLAYER_COLOR   = Color.web("#00c3ff");
    private static final Color OPPONENT_COLOR = Color.web("#38ef7d");
    private static final String PLAYER_COLOR_HEX   = "#00c3ff";
    private static final String OPPONENT_COLOR_HEX = "#38ef7d";

    // ═════════════════════════════════════════════════════════════════════════
    public MainMenuController(Stage stage) {
        this.stage = stage;
        stage.setMinWidth(1100);
        stage.setMinHeight(750);
        // Music starts after logo pops in — see showSplashScreen()
    }

    // ══════════════════════════════════════════════════════════════
    //  PHASE 1-4 : SPLASH / MAIN MENU / CREDITS / SCOREBOARD
    // ══════════════════════════════════════════════════════════════

    public void showSplashScreen() {
        // ── Wooden background shown instantly ─────────────────────────────
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");

        ImageView bg = getSafelyLoadedImage(WOOD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }

        // Logo starts invisible and scaled down
        ImageView logo = getSafelyLoadedImage(LOGO_IMG);
        if (logo != null) { logo.setFitWidth(600); logo.setPreserveRatio(true); logo.setOpacity(0); }

        Label prompt = new Label("PRESS ENTER OR CLICK TO BEGIN");
        prompt.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        prompt.setTextFill(Color.WHITE);
        prompt.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        prompt.setOpacity(0);

        VBox layout = new VBox(40, logo != null ? logo : new Label("DooR DasH"), prompt);
        layout.setAlignment(Pos.CENTER);
        layout.setScaleX(0.1); layout.setScaleY(0.1);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 1100, 768);
        scene.setOnKeyPressed(e -> transitionToMainMenu(root));
        scene.setOnMouseClicked(e -> transitionToMainMenu(root));
        stage.setScene(scene); stage.show();

        // ── Music starts immediately as logo begins popping in ────────────
        playBackgroundMusic();

        // ── Logo pops in (scale + fade) simultaneously with music ─────────
        ScaleTransition popScale = new ScaleTransition(Duration.millis(500), layout);
        popScale.setFromX(0.1); popScale.setFromY(0.1);
        popScale.setToX(1.05); popScale.setToY(1.05);
        popScale.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition popFade = new FadeTransition(Duration.millis(500), logo != null ? logo : layout);
        popFade.setFromValue(0); popFade.setToValue(1);

        ScaleTransition settle = new ScaleTransition(Duration.millis(150), layout);
        settle.setFromX(1.05); settle.setFromY(1.05);
        settle.setToX(1.0); settle.setToY(1.0);

        ParallelTransition popIn = new ParallelTransition(popScale, popFade);
        popIn.setOnFinished(e1 -> {
            settle.play();
            // Prompt fades in after logo lands
            new Timeline(new KeyFrame(Duration.millis(300), e2 -> {
                FadeTransition promptFade = new FadeTransition(Duration.millis(500), prompt);
                promptFade.setFromValue(0); promptFade.setToValue(1);
                promptFade.setOnFinished(e3 -> {
                    FadeTransition blink = new FadeTransition(Duration.seconds(0.8), prompt);
                    blink.setFromValue(1.0); blink.setToValue(0.2);
                    blink.setCycleCount(FadeTransition.INDEFINITE); blink.setAutoReverse(true); blink.play();
                });
                promptFade.play();
            })).play();
        });
        popIn.play();
    }

    private void transitionToMainMenu(StackPane root) {
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.4), root);
        fadeOut.setToValue(0.0); fadeOut.setOnFinished(e -> showMainMenu()); fadeOut.play();
    }

    public void showMainMenu() {
        // Restart music only if it was stopped (e.g. returning from VS/Loading screen)
        if (mediaPlayer == null || mediaPlayer.getStatus() == MediaPlayer.Status.STOPPED
                || mediaPlayer.getStatus() == MediaPlayer.Status.DISPOSED) {
            playBackgroundMusic();
        }

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");
        if (stage.getScene() != null) { stage.getScene().setOnKeyPressed(null); stage.getScene().setOnMouseClicked(null); }

        ImageView bg = getSafelyLoadedImage(WOOD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }

        ImageView logo = getSafelyLoadedImage(LOGO_IMG);
        if (logo != null) { logo.setFitWidth(450); logo.setPreserveRatio(true); }

        Button startBtn  = createStyledButton("START GAME");
        Button scoreBtn  = createStyledButton("SCOREBOARD");
        Button creditBtn = createStyledButton("CREDITS");
        Button exitBtn   = createStyledButton("EXIT");

        startBtn.setOnAction(e -> showChooseSideScreen());
        scoreBtn.setOnAction(e -> showScoreboardScreen());
        creditBtn.setOnAction(e -> showCreditsScreen());
        exitBtn.setOnAction(e -> Platform.exit());

        VBox menuBox = new VBox(20);
        if (logo != null) menuBox.getChildren().add(logo);
        menuBox.getChildren().addAll(startBtn, scoreBtn, creditBtn, exitBtn);
        menuBox.setAlignment(Pos.CENTER);

        // ── Ladder: top-right corner ──────────────────────────────────────
        root.getChildren().add(menuBox);
        stage.getScene().setRoot(root);
    }

    public void showCreditsScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");
        ImageView bg = getSafelyLoadedImage(WOOD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }

        if (stage.getScene() != null)
            stage.getScene().setOnKeyPressed(e -> { if (e.getCode() == KeyCode.BACK_SPACE) showMainMenu(); });
        Button topBackBtn = createSmallBackButton(this::showMainMenu);
        StackPane.setAlignment(topBackBtn, Pos.TOP_LEFT); StackPane.setMargin(topBackBtn, new Insets(20));

        VBox creditsBox = new VBox(25); creditsBox.setAlignment(Pos.CENTER);
        creditsBox.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-padding: 40; -fx-background-radius: 15; -fx-border-color: #ffd700; -fx-border-width: 2; -fx-border-radius: 15;");
        creditsBox.setMaxWidth(600);

        Label title = new Label("CREDITS");
        title.setFont(Font.font("Impact", FontWeight.BOLD, 54)); title.setTextFill(Color.GOLD);

        Label courseInfo = new Label(
            "German International University\nProgramming II, Spring 2026\nProf. Dr. Slim Abdennadher\n\n" +
            "Development Team:\nAbdulrahman Gamil\nJana Isaac\nBasel Hussien\nAbdulrahman Khalid");
        courseInfo.setFont(Font.font("Arial", 18)); courseInfo.setTextFill(Color.LIGHTGRAY);
        courseInfo.setStyle("-fx-text-alignment: center;");

        Button backBtn = createStyledButton("BACK TO MENU"); backBtn.setOnAction(e -> showMainMenu());
        creditsBox.getChildren().addAll(title, courseInfo, backBtn);

        root.getChildren().addAll(creditsBox, topBackBtn);
        stage.getScene().setRoot(root);
    }

    public void showScoreboardScreen() {
        StackPane root = new StackPane(); root.setStyle("-fx-background-color: #1a1a1a;");
        if (stage.getScene() != null)
            stage.getScene().setOnKeyPressed(e -> { if (e.getCode() == KeyCode.BACK_SPACE) showMainMenu(); });
        Button topBackBtn = createSmallBackButton(this::showMainMenu);
        StackPane.setAlignment(topBackBtn, Pos.TOP_LEFT); StackPane.setMargin(topBackBtn, new Insets(20));

        Label title = new Label("MATCH RESULTS");
        title.setFont(Font.font("Impact", FontWeight.BOLD, 54)); title.setTextFill(Color.web("#e60000"));

        VBox outerBox = new VBox(); outerBox.setAlignment(Pos.CENTER); outerBox.setMaxSize(600, 400);
        outerBox.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-border-color: #e60000; -fx-border-width: 3; -fx-background-radius: 10; -fx-border-radius: 10;");

        VBox scoresList = new VBox(20); scoresList.setAlignment(Pos.CENTER);
        scoresList.setPadding(new Insets(10, 0, 10, 0));

        List<String> scores = ScoreManager.loadScores();
        if (scores.isEmpty()) {
            Label emptyLbl = new Label("NO MATCH HISTORY FOUND.");
            emptyLbl.setFont(Font.font("Arial", FontWeight.BOLD, 20)); emptyLbl.setTextFill(Color.GRAY);
            scoresList.getChildren().add(emptyLbl);
        } else {
            for (String s : scores) {
                String[] data = s.split(",");
                if (data.length == 4) {
                    Label scoreEntry = new Label(data[0] + " [" + data[1] + "]  |  Time: " + data[2] + "s  |  Score: " + data[3]);
                    scoreEntry.setFont(Font.font("Arial", FontWeight.BOLD, 18)); scoreEntry.setTextFill(Color.WHITE);
                    scoresList.getChildren().add(scoreEntry);
                }
            }
        }

        Pane viewport = new Pane(scoresList); viewport.setPrefSize(580, 380); viewport.setClip(new Rectangle(580, 380));
        scoresList.layoutXProperty().bind(viewport.widthProperty().subtract(scoresList.widthProperty()).divide(2));
        outerBox.getChildren().add(viewport);

        Button backBtn = createStyledButton("BACK TO MENU"); backBtn.setOnAction(e -> showMainMenu());
        VBox layout = new VBox(40, title, outerBox, backBtn); layout.setAlignment(Pos.CENTER);

        root.getChildren().addAll(layout, topBackBtn);
        stage.getScene().setRoot(root);

        Platform.runLater(() -> {
            double distance = viewport.getHeight() - (-scoresList.getHeight());
            double duration = Math.max(distance / 40.0, 5);
            TranslateTransition slide = new TranslateTransition(Duration.seconds(duration), scoresList);
            slide.setFromY(viewport.getHeight()); slide.setToY(-scoresList.getHeight());
            slide.setCycleCount(Timeline.INDEFINITE); slide.setInterpolator(Interpolator.LINEAR); slide.play();
            outerBox.setOnMouseEntered(ev -> slide.pause()); outerBox.setOnMouseExited(ev -> slide.play());
        });
    }

    // ══════════════════════════════════════════════════════════════
    //  PHASE 5 : CHOOSE TEAM & VS SCREEN
    // ══════════════════════════════════════════════════════════════

    public void showChooseSideScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");
        ImageView bg = getSafelyLoadedImage(WOOD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }

        stage.getScene().setOnKeyPressed(e -> { if (e.getCode() == KeyCode.BACK_SPACE) showMainMenu(); });
        Button topBackBtn = createSmallBackButton(this::showMainMenu);
        StackPane.setAlignment(topBackBtn, Pos.TOP_LEFT); StackPane.setMargin(topBackBtn, new Insets(20));

        Label titleLabel = new Label("CHOOSE YOUR SIDE");
        titleLabel.setFont(Font.font("Impact", FontWeight.BOLD, 54)); titleLabel.setTextFill(Color.GOLD);
        titleLabel.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.9), 10, 0, 0, 0);");

        VBox scarersBox = makeDoorBox("SCARERS", DOOR_GIF, "#00c3ff", true);
        VBox laughersBox = makeDoorBox("LAUGHERS", DOOR_GIF, "#38ef7d", false);

        HBox sidesContainer = new HBox(120, scarersBox, laughersBox); sidesContainer.setAlignment(Pos.CENTER);
        VBox layout = new VBox(50, titleLabel, sidesContainer); layout.setAlignment(Pos.CENTER);

        root.getChildren().addAll(layout, topBackBtn);
        stage.getScene().setRoot(root);
    }

    private VBox makeDoorBox(String label, String imgPath, String colorHex, boolean isScarer) {
        VBox box = new VBox(10); box.setAlignment(Pos.CENTER);
        Label title = new Label(label);
        title.setFont(Font.font("Impact", 36)); title.setTextFill(Color.web(colorHex));
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 5, 0, 0, 0);");

        // Choose closed/open images based on team
        String closedPath = isScarer ? SCARER_DOOR_CLOSED : LAUGHER_DOOR_CLOSED;
        String openPath   = isScarer ? SCARER_DOOR_OPEN   : LAUGHER_DOOR_OPEN;

        ImageView doorClosed = getSafelyLoadedImage(closedPath);
        ImageView doorOpen   = getSafelyLoadedImage(openPath);

        // Fallback to old single-image if new ones missing
        ImageView doorFallback = (doorClosed == null) ? getSafelyLoadedImage(imgPath) : null;
        ImageView activeDoor   = (doorClosed != null) ? doorClosed : doorFallback;

        if (activeDoor != null) {
            activeDoor.setFitHeight(280); activeDoor.setPreserveRatio(true);
            activeDoor.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + colorHex + ", 25, 0.5, 0, 0);");

            activeDoor.setOnMouseEntered(e -> {
                // Swap to open door image
                if (doorOpen != null) {
                    doorOpen.setFitHeight(280); doorOpen.setPreserveRatio(true);
                    box.getChildren().set(0, doorOpen);
                    doorOpen.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + colorHex + ", 55, 0.9, 0, 0);");
                    doorOpen.setOnMouseExited(ev -> {
                        doorClosed.setFitHeight(280); doorClosed.setPreserveRatio(true);
                        box.getChildren().set(0, doorClosed);
                        doorClosed.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + colorHex + ", 25, 0.5, 0, 0);");
                        doorClosed.setOnMouseEntered(activeDoor.getOnMouseEntered());
                        doorClosed.setOnMouseClicked(activeDoor.getOnMouseClicked());
                    });
                    doorOpen.setOnMouseClicked(activeDoor.getOnMouseClicked());
                } else {
                    activeDoor.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + colorHex + ", 55, 0.9, 0, 0);");
                    activeDoor.setTranslateY(-5); activeDoor.setScaleX(1.05); activeDoor.setScaleY(1.05);
                }
            });
            activeDoor.setOnMouseExited(e -> {
                activeDoor.setStyle("-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + colorHex + ", 25, 0.5, 0, 0);");
                activeDoor.setTranslateY(0); activeDoor.setScaleX(1.0); activeDoor.setScaleY(1.0);
            });
            activeDoor.setOnMouseClicked(e -> assignRandomCharactersAndStart(isScarer));
            box.getChildren().addAll(activeDoor, title);
        }
        return box;
    }

    private void assignRandomCharactersAndStart(boolean isScarerTeam) {
        int playerIndex   = (int) (Math.random() * 4);
        int opponentIndex = (int) (Math.random() * 4);

        if (isScarerTeam) {
            activePlayer   = SCARER_MONSTERS[playerIndex];
            activeOpponent = LAUGHER_MONSTERS[opponentIndex];
        } else {
            activePlayer   = LAUGHER_MONSTERS[playerIndex];
            activeOpponent = SCARER_MONSTERS[opponentIndex];
        }

        // Reset all game state
        playerPos         = 0; opponentPos       = 0;
        playerEnergy      = Integer.parseInt(activePlayer[3]);
        opponentEnergy    = Integer.parseInt(activeOpponent[3]);
        playerHasShield   = false; opponentHasShield = false;
        confusionTurns    = 0;
        isPlayerTurn      = true;
        playerMomentum    = 0; opponentMomentum    = 0;
        playerFocusTurns  = 0; opponentFocusTurns  = 0;
        playerFrozen      = false; opponentFrozen    = false;

        showVersusScreen(isScarerTeam);
    }

    public void showVersusScreen(boolean playerIsScarer) {
        // ── Stop background music ─────────────────────────────────────────
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        String pColor = playerIsScarer ? PLAYER_COLOR_HEX : OPPONENT_COLOR_HEX;
        String oColor = playerIsScarer ? OPPONENT_COLOR_HEX : PLAYER_COLOR_HEX;

        // ── Root with wooden background ───────────────────────────────────
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");
        ImageView bg = getSafelyLoadedImage(WOOD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }

        // ── Two large portrait squares ────────────────────────────────────
        StackPane playerSquare   = new StackPane();
        StackPane opponentSquare = new StackPane();
        for (StackPane sq : new StackPane[]{playerSquare, opponentSquare}) {
            sq.setPrefSize(300, 370);
            sq.setMinSize(300, 370);
            sq.setMaxSize(300, 370);
            sq.setStyle("-fx-background-radius: 28; -fx-border-radius: 28;");
        }
        playerSquare.setStyle(
            "-fx-background-color: rgba(0,195,255,0.18); -fx-border-color: " + pColor +
            "; -fx-border-width: 4; -fx-background-radius: 28; -fx-border-radius: 28;" +
            " -fx-effect: dropshadow(gaussian," + pColor + ",40,0.7,0,0);");
        opponentSquare.setStyle(
            "-fx-background-color: rgba(56,239,125,0.18); -fx-border-color: " + oColor +
            "; -fx-border-width: 4; -fx-background-radius: 28; -fx-border-radius: 28;" +
            " -fx-effect: dropshadow(gaussian," + oColor + ",40,0.7,0,0);");

        // Portraits start empty — filled dynamically by bulb animation below

        // VS label
        Label vsLabel = new Label("VS");
        vsLabel.setFont(Font.font("Impact", FontWeight.BOLD, 80));
        vsLabel.setTextFill(Color.WHITE);
        vsLabel.setStyle("-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.9),15,0,0,0);");

        HBox portraitsRow = new HBox(60, playerSquare, vsLabel, opponentSquare);
        portraitsRow.setAlignment(Pos.CENTER);

        // ── Roster bar at bottom with bulbs ──────────────────────────────
        String[][] allMonsters = {
            SCARER_MONSTERS[0], SCARER_MONSTERS[1], SCARER_MONSTERS[2], SCARER_MONSTERS[3],
            LAUGHER_MONSTERS[0], LAUGHER_MONSTERS[1], LAUGHER_MONSTERS[2], LAUGHER_MONSTERS[3]
        };

        // Bulbs row (8 circles above cards)
        HBox bulbsRow = new HBox(0);
        bulbsRow.setAlignment(Pos.CENTER);
        Circle[] bulbs = new Circle[8];
        for (int i = 0; i < 8; i++) {
            Circle bulb = new Circle(14);
            bulb.setFill(Color.web("#333333"));
            bulb.setStroke(Color.web("#888888"));
            bulb.setStrokeWidth(2);
            bulbs[i] = bulb;
            StackPane bulbWrap = new StackPane(bulb);
            bulbWrap.setPrefWidth(110);
            bulbsRow.getChildren().add(bulbWrap);
        }

        // Cards row
        HBox cardsRow = new HBox(0);
        cardsRow.setAlignment(Pos.CENTER);
        StackPane[] cards = new StackPane[8];
        for (int i = 0; i < 8; i++) {
            String[] m = allMonsters[i];
            ImageView icon = getSafelyLoadedImage(m[4]);
            if (icon != null) {
                icon.setFitWidth(88);
                icon.setFitHeight(108);
                icon.setPreserveRatio(true);
                icon.setSmooth(true);
                StackPane.setMargin(icon, new Insets(4));
            }
            StackPane card = new StackPane(icon != null ? icon : new Label("?"));
            card.setPrefSize(100, 120);
            card.setAlignment(Pos.CENTER);
            card.setStyle("-fx-background-color: transparent; -fx-background-radius: 10; -fx-border-radius: 10;" +
                          "-fx-border-color: #8B6914; -fx-border-width: 2;");
            cards[i] = card;
            cardsRow.getChildren().add(card);
        }

        VBox rosterBox = new VBox(0, bulbsRow, cardsRow);
        rosterBox.setAlignment(Pos.CENTER);
        rosterBox.setStyle("-fx-background-color: rgba(60,35,10,0.85); -fx-background-radius: 12;" +
                           "-fx-border-color: #8B6914; -fx-border-width: 3; -fx-border-radius: 12;");
        rosterBox.setPadding(new Insets(10, 15, 10, 15));

        // ── Main layout ───────────────────────────────────────────────────
        VBox mainLayout = new VBox(30, portraitsRow, rosterBox);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(40, 60, 40, 60));
        root.getChildren().add(mainLayout);
        stage.getScene().setRoot(root);

        // ── Monster image arrays for each side ───────────────────────────────
        // Scarers: indices 0-3, Laughers: indices 4-7
        String[] monsterImgs = {
            activePlayer[4],   // will be overridden per team below
            allMonsters[0][4], allMonsters[1][4], allMonsters[2][4], allMonsters[3][4],
            allMonsters[4][4], allMonsters[5][4], allMonsters[6][4], allMonsters[7][4]
        };
        // Build ordered image array matching allMonsters order
        String[] orderedImgs = new String[8];
        for (int i = 0; i < 8; i++) orderedImgs[i] = allMonsters[i][4];

        // ── Bulb animation: blue scarer side (0-3), green laugher side (4-7) ──
        int[] scarerActive  = {0};
        int[] laugherActive = {4};
        String scarerCol  = "#00c3ff";
        String laugherCol = "#38ef7d";

        // Helper: update portrait square with monster image — fitted inside with padding
        java.util.function.BiConsumer<StackPane, String> updatePortrait = (square, imgFile) -> {
            ImageView newImg = getSafelyLoadedImage(imgFile);
            if (newImg != null) {
                newImg.setFitWidth(260);
                newImg.setFitHeight(310);
                newImg.setPreserveRatio(true);
                newImg.setSmooth(true);
                StackPane.setAlignment(newImg, Pos.CENTER);
                StackPane.setMargin(newImg, new Insets(16));
            }
            square.getChildren().clear();
            square.getChildren().add(newImg != null ? newImg : new Label("?"));
        };

        Runnable resetBulbs = () -> {
            for (int i = 0; i < 8; i++) {
                int fi = i;
                String col   = (i < 4) ? scarerCol : laugherCol;
                boolean isLit = (i < 4) ? (i == scarerActive[0]) : (i == laugherActive[0]);
                Platform.runLater(() -> {
                    bulbs[fi].setFill(isLit ? Color.web(col) : Color.web("#333333"));
                    bulbs[fi].setEffect(isLit ? new javafx.scene.effect.DropShadow(20, Color.web(col)) : null);
                    String cardStyle = "-fx-background-color: transparent; -fx-background-radius: 10;" +
                                       "-fx-border-radius: 10; -fx-border-color: #8B6914; -fx-border-width: 2;";
                    String litStyle  = "-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10;" +
                                       "-fx-border-radius: 10; -fx-border-color: " + col +
                                       "; -fx-border-width: 3; -fx-effect: dropshadow(gaussian," + col + ",18,0.8,0,0);";
                    cards[fi].setStyle(isLit ? litStyle : cardStyle);
                });
            }
            // Sync portrait squares with currently lit bulbs
            // Player chose scarers -> player=scarerActive, opponent=laugherActive, and vice versa
            String pImg = playerIsScarer ? orderedImgs[scarerActive[0]] : orderedImgs[laugherActive[0]];
            String oImg = playerIsScarer ? orderedImgs[laugherActive[0]] : orderedImgs[scarerActive[0]];
            Platform.runLater(() -> {
                updatePortrait.accept(playerSquare,   pImg);
                updatePortrait.accept(opponentSquare, oImg);
            });
        };

        Timeline bulbTimeline = new Timeline(new KeyFrame(Duration.millis(380), ev -> {
            int nextScarer;
            do { nextScarer = (int)(Math.random() * 4); } while (nextScarer == scarerActive[0]);
            scarerActive[0] = nextScarer;

            int nextLaugher;
            do { nextLaugher = 4 + (int)(Math.random() * 4); } while (nextLaugher == laugherActive[0]);
            laugherActive[0] = nextLaugher;

            resetBulbs.run();
        }));
        bulbTimeline.setCycleCount(Timeline.INDEFINITE);
        bulbTimeline.play();
        resetBulbs.run(); // initial state
        startRandomSfx(); // play random roulette sound while selection spins

        // ── After 4s: land bulb on selected monsters, play opponent sound, go to loading ──
        new Timeline(new KeyFrame(Duration.seconds(3.5), ev -> {
            bulbTimeline.stop();
            stopRandomSfx(); // character chosen — stop roulette sound

            // Find indices of selected monsters in allMonsters array
            int playerIdx = 0, opponentIdx = 4;
            for (int i = 0; i < 8; i++) {
                if (allMonsters[i][0].equals(activePlayer[0]))   playerIdx = i;
                if (allMonsters[i][0].equals(activeOpponent[0])) opponentIdx = i;
            }
            final int pIdx = playerIdx, oIdx = opponentIdx;

            // Highlight final selections
            String pCol = pColor, oCol = oColor;
            for (int i = 0; i < 8; i++) {
                final int fi = i;
                boolean isPsel  = (fi == pIdx);
                boolean isOsel  = (fi == oIdx);
                String col = isPsel ? pCol : (isOsel ? oCol : "#333333");
                boolean lit = isPsel || isOsel;
                bulbs[fi].setFill(lit ? Color.web(col) : Color.web("#222222"));
                bulbs[fi].setEffect(lit ? new javafx.scene.effect.DropShadow(25, Color.web(col)) : null);
                String cardStyle = "-fx-background-color: transparent; -fx-background-radius: 10;" +
                                   "-fx-border-radius: 10; -fx-border-color: #8B6914; -fx-border-width: 2;";
                String litStyle  = "-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10;" +
                                   "-fx-border-radius: 10; -fx-border-color: " + col +
                                   "; -fx-border-width: 3; -fx-effect: dropshadow(gaussian," + col + ",22,0.9,0,0);";
                cards[fi].setStyle(lit ? litStyle : cardStyle);
            }
            // Update portrait squares to show the actual selected monsters
            updatePortrait.accept(playerSquare,   activePlayer[4]);
            updatePortrait.accept(opponentSquare, activeOpponent[4]);

            // Play the player's chosen character voice line, then go to loading screen when it finishes
            playMonsterSound(activePlayer[0], this::showLoadingScreen);
        })).play();
    }

    private VBox makeVSFighterBox(String labelText, String imgFile, String colorHex) {
        VBox box = new VBox(10); box.setAlignment(Pos.CENTER);
        ImageView img = getSafelyLoadedImage(imgFile);
        if (img != null) { img.setFitWidth(250); img.setFitHeight(250); }
        StackPane frame = new StackPane(img != null ? img : new Label("No Image"));
        frame.setPrefSize(250, 250);
        frame.setStyle("-fx-border-color: " + colorHex + "; -fx-border-width: 5; -fx-background-color: rgba(0,0,0,0.5);" +
                       " -fx-effect: dropshadow(gaussian, " + colorHex + ", 40, 0.5, 0, 0);");
        Label name = new Label(labelText);
        name.setFont(Font.font("Arial", FontWeight.BOLD, 28)); name.setTextFill(Color.WHITE);
        box.getChildren().addAll(frame, name);
        return box;
    }

    // ══════════════════════════════════════════════════════════════
    //  PHASE 6 : LOADING SCREEN
    // ══════════════════════════════════════════════════════════════

    public void showLoadingScreen() {
        // ── Stop background music when loading begins ──────────────────────
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #1a1a1a;");
        ImageView bg = getSafelyLoadedImage(STONE_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); root.getChildren().add(bg); }
        if (stage.getScene() != null) stage.getScene().setOnKeyPressed(null);

        VBox instructionsBox = new VBox(15); instructionsBox.setAlignment(Pos.CENTER);
        instructionsBox.setMaxWidth(650); instructionsBox.setMaxHeight(360);
        instructionsBox.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 30; -fx-background-radius: 15;" +
                                 " -fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 15;");

        Label title = new Label("HOW TO PLAY");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28)); title.setTextFill(Color.GOLD);

        Label rules = new Label(
            "1. Roll the dice to move across the 100-cell floor.\n" +
            "2. Land on matching ROLE doors to gain energy (wrong role = lose energy).\n" +
            "3. CARD cells (🎴) trigger powerful card effects.\n" +
            "4. CONVEYOR BELT cells transport you forward or back.\n" +
            "5. CONTAMINATION SOCK cells move you AND drain -100 energy!\n" +
            "6. MONSTER cells: ally = use powerup, enemy = energy swap.\n" +
            "7. First to reach Cell 99 with 1000+ Energy WINS!");
        rules.setTextFill(Color.WHITE); rules.setFont(Font.font("Arial", 16)); rules.setLineSpacing(5);

        instructionsBox.getChildren().addAll(title, rules);

        VBox bottomLoading = new VBox(10); bottomLoading.setAlignment(Pos.BOTTOM_CENTER);
        bottomLoading.setPadding(new Insets(0, 0, 50, 0));
        Label loadingLabel = new Label("PREPARING THE ARENA...");
        loadingLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18)); loadingLabel.setTextFill(Color.LIGHTGRAY);

        Rectangle progressTrack = new Rectangle(500, 30, Color.web("#2a2a2a"));
        progressTrack.setArcWidth(15); progressTrack.setArcHeight(15);
        Rectangle progressBar = new Rectangle(0, 30, Color.web("#4CAF50"));
        progressBar.setArcWidth(15); progressBar.setArcHeight(15);
        StackPane progressPane = new StackPane(progressTrack, progressBar);
        progressPane.setAlignment(Pos.CENTER_LEFT); progressPane.setMaxWidth(500);

        bottomLoading.getChildren().addAll(loadingLabel, progressPane);
        root.getChildren().addAll(instructionsBox, bottomLoading);
        StackPane.setAlignment(instructionsBox, Pos.CENTER);
        StackPane.setAlignment(bottomLoading,   Pos.BOTTOM_CENTER);
        stage.getScene().setRoot(root);

        Timeline loadingTimeline = new Timeline(
            new KeyFrame(Duration.ZERO,
                new javafx.animation.KeyValue(progressBar.widthProperty(), 0)),
            new KeyFrame(Duration.millis(2000),
                new javafx.animation.KeyValue(progressBar.widthProperty(), 500,
                    javafx.animation.Interpolator.EASE_BOTH))
        );
        loadingTimeline.setOnFinished(e -> showBoardScreen());
        loadingTimeline.play();
    }

    // ══════════════════════════════════════════════════════════════
    //  PHASE 7 : BOARD SCREEN  ← FULLY REWRITTEN
    // ══════════════════════════════════════════════════════════════

    public void showBoardScreen() {

        // ── Root layout: left panel | board | right panel ──────────────
        StackPane rootStack = new StackPane();
        rootStack.setStyle("-fx-background-color: #1a1a1a;");

        ImageView bg = getSafelyLoadedImage(WOOD_BOARD_BG);
        if (bg != null) { bg.setFitWidth(1100); bg.setFitHeight(768); rootStack.getChildren().add(bg); }

        HBox mainRow = new HBox(0);
        mainRow.setAlignment(Pos.CENTER);

        // ── LEFT: Player character panel ───────────────────────────────
        playerPanel = buildCharacterPanel(
            activePlayer[0], activePlayer[1], activePlayer[2],
            Integer.parseInt(activePlayer[3]), false, activePlayer[4],
            PLAYER_COLOR_HEX, true);
        playerPanel.setPrefWidth(220);

        // ── RIGHT: CPU character panel ─────────────────────────────────
        opponentPanel = buildCharacterPanel(
            activeOpponent[0], activeOpponent[1], activeOpponent[2],
            Integer.parseInt(activeOpponent[3]), false, activeOpponent[4],
            OPPONENT_COLOR_HEX, false);
        opponentPanel.setPrefWidth(220);

        // ── CENTER: Board + dice ───────────────────────────────────────
        VBox centerCol = new VBox(14);
        centerCol.setAlignment(Pos.CENTER);
        centerCol.setPadding(new Insets(10, 0, 10, 0));

        // Game status bar (center top)
        gameStatusLbl = new Label("⚡ YOUR TURN  —  Roll the dice!");
        gameStatusLbl.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gameStatusLbl.setTextFill(PLAYER_COLOR);
        gameStatusLbl.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-padding: 6 16; -fx-background-radius: 8;");

        // Board grid
        GridPane boardGrid = buildBoardGrid();

        // Dice button
        Button diceBtn = new Button("🎲  ROLL DICE");
        diceBtn.setPrefSize(200, 55);
        diceBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        diceBtn.setStyle("-fx-background-color: linear-gradient(#ffe066, #ffc300); -fx-background-radius: 10;" +
                         " -fx-text-fill: #1a1a1a; -fx-cursor: hand;" +
                         " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 5);");

        diceBtn.setOnAction(e -> handleDiceRoll(diceBtn));

        // ── Canvas overlay for ladders and socks ─────────────────────────
        final double CELL = 58, GAP = 1, PAD = 0;
        final double SLOT = CELL + GAP;
        double boardPx = SLOT * 10 + PAD * 2;

        // Precompute cell centers
        double[] ccx = new double[100];
        double[] ccy = new double[100];
        for (int idx = 0; idx < 100; idx++) {
            int dRow = idx / 10, gRow = 9 - dRow;
            int gCol = (dRow % 2 == 0) ? idx % 10 : 9 - (idx % 10);
            ccx[idx] = PAD + gCol * SLOT + CELL / 2;
            ccy[idx] = PAD + gRow * SLOT + CELL / 2;
        }

        javafx.scene.canvas.Canvas overlay = new javafx.scene.canvas.Canvas(boardPx, boardPx);
        overlay.setMouseTransparent(true);
        javafx.scene.canvas.GraphicsContext gc = overlay.getGraphicsContext2D();

        // Load images once
        javafx.scene.image.Image beltImg = null;
        try {
            java.io.File bf = new java.io.File(BELT_IMG);
            if (bf.exists()) beltImg = new javafx.scene.image.Image(bf.toURI().toString());
            else { java.io.InputStream s = getClass().getResourceAsStream(BELT_IMG);
                   if (s == null) s = getClass().getResourceAsStream("/" + BELT_IMG);
                   if (s != null) beltImg = new javafx.scene.image.Image(s); }
        } catch (Exception e) {}
        // sock removed

        // Draw ladders spanning from source to destination
        int[][] ladderPairs = {{6,31},{22,37},{44,55},{52,62},{66,68}};
        if (beltImg != null) {
            for (int[] p : ladderPairs) {
                double sx=ccx[p[0]], sy=ccy[p[0]], dx=ccx[p[1]], dy=ccy[p[1]];
                double len = Math.sqrt((dx-sx)*(dx-sx)+(dy-sy)*(dy-sy));
                double ang = Math.toDegrees(Math.atan2(dy-sy,dx-sx))-90;
                double mx=(sx+dx)/2, my=(sy+dy)/2;
                double iw=len*0.32, ih=len*0.88;
                gc.save();
                gc.translate(mx,my); gc.rotate(ang);
                gc.drawImage(beltImg,-iw/2,-ih/2,iw,ih);
                gc.restore();
            }
        }

        // sock overlay removed

        // Draw sock arrows: curved arrow from each sock cell to its destination
        gc.setStroke(javafx.scene.paint.Color.rgb(0, 0, 0, 0.9));
        gc.setLineWidth(3.0);
        for (java.util.Map.Entry<Integer,Integer> e : sockDestMap.entrySet()) {
            int src = e.getKey(), dst = e.getValue();
            double sx = ccx[src], sy = ccy[src];
            double dx = ccx[dst], dy = ccy[dst];
            // Midpoint offset for curve (perpendicular to line)
            double mx = (sx + dx) / 2, my = (sy + dy) / 2;
            double perpX = -(dy - sy), perpY = (dx - sx);
            double perpLen = Math.sqrt(perpX * perpX + perpY * perpY);
            if (perpLen > 0) { perpX /= perpLen; perpY /= perpLen; }
            double curve = 28;
            double cpx = mx + perpX * curve, cpy = my + perpY * curve;
            // Draw cubic bezier curve
            gc.beginPath();
            gc.moveTo(sx, sy);
            gc.quadraticCurveTo(cpx, cpy, dx, dy);
            gc.stroke();
            // Draw arrowhead at destination
            double angle = Math.atan2(dy - cpy, dx - cpx);
            double arrowSize = 10;
            gc.setFill(javafx.scene.paint.Color.rgb(0, 0, 0, 0.9));
            gc.beginPath();
            gc.moveTo(dx, dy);
            gc.lineTo(dx - arrowSize * Math.cos(angle - 0.4), dy - arrowSize * Math.sin(angle - 0.4));
            gc.lineTo(dx - arrowSize * Math.cos(angle + 0.4), dy - arrowSize * Math.sin(angle + 0.4));
            gc.closePath();
            gc.fill();
        }

        // Stack board + overlay, wrap in glassy panel
        StackPane boardWithOverlay = new StackPane(boardGrid, overlay);
        StackPane boardPanel = new StackPane(boardWithOverlay);
        boardPanel.setStyle("-fx-background-color: rgba(255,255,255,0.08);" +
                            " -fx-border-color: rgba(255,255,255,0.4); -fx-border-width: 1.5;" +
                            " -fx-border-radius: 10; -fx-background-radius: 10;" +
                            " -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.4),20,0,0,4);");
        boardPanel.setPadding(new Insets(4));
        centerCol.getChildren().addAll(gameStatusLbl, boardPanel, diceBtn);

        mainRow.getChildren().addAll(playerPanel, centerCol, opponentPanel);
        HBox.setHgrow(centerCol, Priority.ALWAYS);

        rootStack.getChildren().add(mainRow);
        stage.getScene().setRoot(rootStack);

        // Initial glow: player's turn starts
        applyTurnGlow(true);
    }

    // ─── Build a character side-panel ────────────────────────────────────────
    private VBox buildCharacterPanel(String name, String type, String desc,
                                     int energy, boolean hasShield,
                                     String imgFile, String colorHex, boolean isPlayer) {
        VBox panel = new VBox(8);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(18, 10, 18, 10));
        panel.setStyle("-fx-background-color: rgba(0,0,0,0.70); -fx-border-color: " + colorHex +
                       "; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;");

        // Portrait
        ImageView portrait = getSafelyLoadedImage(imgFile);
        StackPane portraitFrame = new StackPane();
        portraitFrame.setPrefSize(160, 160);
        portraitFrame.setStyle("-fx-border-color: " + colorHex + "; -fx-border-width: 3;" +
                               " -fx-border-radius: 80; -fx-background-radius: 80;" +
                               " -fx-background-color: rgba(0,0,0,0.4);");
        Circle clip = new Circle(80, 80, 78);
        if (portrait != null) {
            portrait.setFitWidth(155); portrait.setFitHeight(155); portrait.setPreserveRatio(true);
            portrait.setSmooth(true);
            portrait.setClip(clip);
            portraitFrame.getChildren().add(portrait);
        } else {
            Label ph = new Label("?"); ph.setFont(Font.font(48)); ph.setTextFill(Color.WHITE);
            portraitFrame.getChildren().add(ph);
        }

        // Store portrait frame reference for glow toggling
        if (isPlayer) playerPortraitFrame = portraitFrame;
        else          opponentPortraitFrame = portraitFrame;

        // Role badge
        Label roleBadge = new Label("▲ " + type);
        roleBadge.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        roleBadge.setTextFill(Color.web(colorHex));
        roleBadge.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-padding: 3 8; -fx-background-radius: 5;");

        // Name
        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("Impact", FontWeight.BOLD, 17));
        nameLbl.setTextFill(Color.WHITE);
        nameLbl.setWrapText(true);
        nameLbl.setStyle("-fx-text-alignment: center;");

        // Stats
        Label energyLbl = new Label("⚡ Energy: " + energy);
        energyLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14)); energyLbl.setTextFill(Color.YELLOW);

        Label shieldLbl = new Label(hasShield ? "🛡 SHIELDED" : "🛡 No Shield");
        shieldLbl.setFont(Font.font("Arial", 13));
        shieldLbl.setTextFill(hasShield ? Color.LIGHTGREEN : Color.GRAY);

        // Description (small)
        Label descLbl = new Label(desc);
        descLbl.setFont(Font.font("Arial", 11));
        descLbl.setTextFill(Color.LIGHTGRAY);
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-text-alignment: center; -fx-padding: 4 4;");

        // ── Dice canvas ──────────────────────────────────────────────────────────
        Label diceTitleLbl = new Label("LAST ROLL");
        diceTitleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        diceTitleLbl.setTextFill(Color.web(colorHex));
        diceTitleLbl.setStyle("-fx-opacity: 0.75;");

        Canvas diceCanvas = new Canvas(80, 80);
        drawDiceFace(diceCanvas.getGraphicsContext2D(), 0, colorHex); // 0 = idle (dash)

        // Separator line
        Rectangle sep = new Rectangle(180, 1, Color.web(colorHex + "55"));

        panel.getChildren().addAll(portraitFrame, roleBadge, nameLbl, energyLbl, shieldLbl, descLbl, sep, diceTitleLbl, diceCanvas);

        // Store label references so we can update them
        if (isPlayer) {
            playerNameLbl   = nameLbl;
            playerTypeLbl   = roleBadge;
            playerDescLbl   = descLbl;
            playerEnergyLbl = energyLbl;
            playerShieldLbl = shieldLbl;
            playerDiceCanvas = diceCanvas;
        } else {
            opponentNameLbl   = nameLbl;
            opponentTypeLbl   = roleBadge;
            opponentDescLbl   = descLbl;
            opponentEnergyLbl = energyLbl;
            opponentShieldLbl = shieldLbl;
            opponentDiceCanvas = diceCanvas;
        }

        return panel;
    }

    // ─── Randomize cell layout for each game ─────────────────────────────────
    private void randomizeCells() {
        java.util.Random rng = new java.util.Random();
        doorTypeMap.clear(); // reset door types for this game

        // Build pool of eligible even cells (non-door, non-start, non-end, safe start zone >5)
        java.util.List<Integer> pool = new java.util.ArrayList<>();
        for (int i = 6; i < 99; i++) {
            if (i % 2 == 0) pool.add(i);
        }
        java.util.Collections.shuffle(pool, rng);

        java.util.Set<Integer> used = new java.util.HashSet<>();
        java.util.Iterator<Integer> it;

        // Card cells: 10
        CARD_CELL_INDICES = new int[10];
        it = pool.iterator(); int idx = 0;
        while (it.hasNext() && idx < 10) {
            int c = it.next();
            if (used.add(c)) CARD_CELL_INDICES[idx++] = c;
        }

        // Sock cells: 5 — each must have a UNIQUE destination so no two arrows point to the same cell
        sockCells = new java.util.HashSet<>();
        sockDestMap = new java.util.HashMap<>();
        java.util.Set<Integer> usedDests = new java.util.HashSet<>();
        it = pool.iterator();
        while (it.hasNext() && sockCells.size() < 5) {
            int c = it.next();
            if (used.add(c)) {
                sockCells.add(c);
                // Compute a destination that is not already taken by another sock
                int dest = Math.max(0, c - (6 + (c % 15)));
                // Shift dest down by 1 until it is unique (and still >= 0)
                while (usedDests.contains(dest) && dest > 0) dest--;
                // If still colliding at 0, shift up instead
                int shift = 1;
                while (usedDests.contains(dest) && dest + shift < c) { dest = dest + shift; shift++; }
                usedDests.add(dest);
                sockDestMap.put(c, dest);
            }
        }

        // Ladder (belt) cells: fixed to match the visual ladder positions drawn on the canvas overlay
        // These source positions MUST match the ladderPairs array in showBoardScreen()
        beltCells = new java.util.HashSet<>();
        int[] ladderSources = {6, 22, 44, 52, 66};
        for (int ls : ladderSources) {
            beltCells.add(ls);
            used.add(ls); // mark as used so other cell types won't overlap
        }

        // Monster cells: 8
        monsterCells = new java.util.HashMap<>();
        String[] monsterImgs = {"randall.png","roz.png","celia.png","waternoose.png","sulley.png","fungus.png","mike.png","yeti.png"};
        it = pool.iterator(); int mi = 0;
        while (it.hasNext() && mi < monsterImgs.length) {
            int c = it.next();
            if (used.add(c)) monsterCells.put(c, monsterImgs[mi++]);
        }

        // Random door cells: ~20, scattered across ALL rows (not the old "every odd cell" pattern)
        // Alternate SCARER/LAUGHER so both door types appear equally
        randomDoorCells = new java.util.HashSet<>();
        it = pool.iterator();
        int doorCount = 0;
        while (it.hasNext() && randomDoorCells.size() < 20) {
            int c = it.next();
            if (used.add(c)) {
                randomDoorCells.add(c);
                // Alternate: even index = SCARER (blue), odd index = LAUGHER (green)
                doorTypeMap.put(c, (doorCount % 2 == 0) ? "SCARER" : "LAUGHER");
                doorCount++;
            }
        }
    }

    // ─── Build the 10×10 board grid ──────────────────────────────────────────
    private GridPane buildBoardGrid() {
        GridPane boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(1); boardGrid.setVgap(1);
        boardGrid.setStyle("-fx-background-color: transparent;");

        cellPanes = new StackPane[100];

        // ── Randomize cell layout for this game ───────────────────────────
        randomizeCells();

        java.util.Set<Integer> cardSet    = new java.util.HashSet<>();
        for (int i : CARD_CELL_INDICES) cardSet.add(i);
        java.util.Set<Integer> sockSet    = sockCells;
        java.util.Set<Integer> beltSet    = beltCells;
        java.util.Map<Integer,String> monsterMap = monsterCells;

        // Door pattern: from reference — blue(scarer) and green(laugher) doors
        // Odd-indexed cells are doors; alternate by row parity
        // Even display-rows (0,2,4,6,8) → scarer(blue), odd display-rows → laugher(green)
        // But also some even cells get doors — we'll check reference pattern
        // Reference: blue doors appear in columns matching scarer positions
        //            green doors in laugher positions

        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                int displayRow = 9 - row;
                int cellIndex  = (displayRow % 2 == 0)
                        ? displayRow * 10 + col
                        : displayRow * 10 + (9 - col);

                StackPane cell = new StackPane();
                cell.setPrefSize(58, 58);
                // Glassy base cell
                cell.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(255,255,255,0.45), rgba(180,220,255,0.18));" +
                              " -fx-border-color: rgba(255,255,255,0.6); -fx-border-width: 1;" +
                              " -fx-background-radius: 6; -fx-border-radius: 6;" +
                              " -fx-effect: dropshadow(gaussian, rgba(100,180,255,0.18), 4, 0, 0, 1);");

                ImageView icon = null;

                if (cellIndex == 99) {
                    // Winning cell — Boo's door
                    cell.setStyle("-fx-background-color: rgba(255,215,0,0.3);" +
                                  " -fx-border-color: gold; -fx-border-width: 2;");
                    icon = getSafelyLoadedImage(BOOS_DOOR_IMG);
                    if (icon != null) { icon.setFitWidth(54); icon.setFitHeight(56); icon.setPreserveRatio(false); }

                } else if (cardSet.contains(cellIndex)) {
                    // Card cell — Monsters Inc logo
                    cell.setStyle("-fx-background-color: rgba(0,195,255,0.18);" +
                                  " -fx-border-color: rgba(0,150,200,0.5); -fx-border-width: 1;");
                    icon = getSafelyLoadedImage(CARD_CELL_IMG);
                    if (icon != null) { icon.setFitWidth(54); icon.setFitHeight(54); icon.setPreserveRatio(true); }

                } else if (sockSet.contains(cellIndex)) {
                    // Sock cell — place small sock icon at bottom-right corner
                    ImageView sockIcon = getSafelyLoadedImage(SOCK_CELL_IMG);
                    if (sockIcon != null) {
                        sockIcon.setFitWidth(28); sockIcon.setFitHeight(28); sockIcon.setPreserveRatio(true);
                        StackPane.setAlignment(sockIcon, Pos.BOTTOM_RIGHT);
                        sockIcon.setTranslateX(-2); sockIcon.setTranslateY(-2);
                        cell.getChildren().add(sockIcon);
                    }
                    icon = null; // already added directly

                } else if (beltSet.contains(cellIndex)) {
                    // Belt/ladder cell — transparent (ladder drawn as canvas overlay)
                    cell.setStyle("-fx-background-color: linear-gradient(to bottom right, rgba(255,255,255,0.45), rgba(180,220,255,0.18));" +
                                  " -fx-border-color: rgba(255,255,255,0.6); -fx-border-width: 1;" +
                                  " -fx-background-radius: 6; -fx-border-radius: 6;" +
                                  " -fx-effect: dropshadow(gaussian, rgba(100,180,255,0.18), 4, 0, 0, 1);");

                } else if (monsterMap.containsKey(cellIndex)) {
                    // Monster cell
                    icon = getSafelyLoadedImage(monsterMap.get(cellIndex));
                    if (icon != null) { icon.setFitWidth(52); icon.setFitHeight(54); icon.setPreserveRatio(true); }

                } else if (randomDoorCells.contains(cellIndex)) {
                    // Door cell — type already assigned during initCellTypes()
                    boolean isScarer = "SCARER".equals(doorTypeMap.get(cellIndex));
                    String doorFile  = isScarer ? SCARER_CELL_IMG : LAUGHER_CELL_IMG;
                    icon = getSafelyLoadedImage(doorFile);
                    if (icon != null) { icon.setFitWidth(56); icon.setFitHeight(56); icon.setPreserveRatio(true); }
                }
                // Even non-special cells stay glassy

                if (icon != null) cell.getChildren().add(icon);

                // Cell number label
                Label indexLbl = new Label(String.valueOf(cellIndex));
                indexLbl.setFont(Font.font("Arial", FontWeight.BOLD, 7));
                indexLbl.setTextFill(Color.web("rgba(255,255,255,0.85)"));
                StackPane.setAlignment(indexLbl, Pos.TOP_LEFT);
                indexLbl.setTranslateX(2); indexLbl.setTranslateY(1);
                cell.getChildren().add(indexLbl);

                boardGrid.add(cell, col, row);
                cellPanes[cellIndex] = cell;
            }
        }

        // Player tokens
        playerToken   = new Circle(10, PLAYER_COLOR);
        playerToken.setStroke(Color.WHITE); playerToken.setStrokeWidth(2); playerToken.setTranslateX(-8);
        opponentToken = new Circle(10, OPPONENT_COLOR);
        opponentToken.setStroke(Color.WHITE); opponentToken.setStrokeWidth(2); opponentToken.setTranslateX(8);
        cellPanes[playerPos].getChildren().add(playerToken);
        cellPanes[opponentPos].getChildren().add(opponentToken);

        return boardGrid;
    }


    // ─── Handle dice roll (player then CPU auto-roll) ─────────────────────────
    private void handleDiceRoll(Button diceBtn) {
        if (!isPlayerTurn) return;

        // Stop any leftover CPU dice animation
        if (opponentDiceAnim != null) opponentDiceAnim.stop();

        // Animate PLAYER dice canvas + button simultaneously
        if (playerDiceAnim != null) playerDiceAnim.stop();
        playerDiceAnim = new Timeline(new KeyFrame(Duration.millis(60), ev -> {
            int fakeRoll = (int)(Math.random() * 6) + 1;
            diceBtn.setRotate((Math.random() * 30) - 15);
            diceBtn.setText("🎲  " + fakeRoll);
            if (playerDiceCanvas != null)
                drawDiceFace(playerDiceCanvas.getGraphicsContext2D(), fakeRoll, PLAYER_COLOR_HEX);
        }));
        playerDiceAnim.setCycleCount(18);
        playerDiceAnim.setOnFinished(ev -> {
            diceBtn.setRotate(0);
            int roll = (int) (Math.random() * 6) + 1;
            diceBtn.setText("🎲  ROLLED: " + roll);

            // Show final face with a bounce scale animation on the canvas
            if (playerDiceCanvas != null) {
                drawDiceFace(playerDiceCanvas.getGraphicsContext2D(), roll, PLAYER_COLOR_HEX);
                ScaleTransition bounce = new ScaleTransition(Duration.millis(200), playerDiceCanvas);
                bounce.setFromX(1.0); bounce.setFromY(1.0);
                bounce.setToX(1.25); bounce.setToY(1.25);
                bounce.setAutoReverse(true); bounce.setCycleCount(2); bounce.play();
            }

            // Apply player move — win check and CPU trigger happen inside the callback
            executePlayerMove(roll, diceBtn);
        });
        playerDiceAnim.play();
        playDiceSfx(); // dice rolling sound
    }

    private void executePlayerMove(int roll, Button diceBtn) {
        // Frozen?
        if (playerFrozen) {
            playerFrozen = false;
            gameStatusLbl.setText("🧊 You were FROZEN! Turn skipped.");
            updateUIState();
            // Still switch to CPU
            isPlayerTurn = false;
            applyTurnGlow(false);
            gameStatusLbl.setText("🤖 CPU's TURN...");
            gameStatusLbl.setTextFill(OPPONENT_COLOR);
            new Timeline(new KeyFrame(Duration.seconds(1.8), e -> executeCpuTurn(diceBtn))).play();
            return;
        }

        // Compute effective distance based on monster type
        int effectiveRoll = applyMoveEffect(roll, true);
        int targetPos = Math.max(0, Math.min(playerPos + effectiveRoll, 99));

        // Animate step by step with footstep sound, then handle post-move logic
        animateMoveStepByStep(true, playerPos, targetPos, () -> {
            // Apply cell effect after arriving
            applyCellEffect(true);
            updateUIState();
            if (confusionTurns > 0) confusionTurns--;

            // Check win — must have 1000+ energy at cell 99
            if (playerPos == 99 && playerEnergy >= 1000) {
                new Timeline(new KeyFrame(Duration.seconds(1), e -> showVictoryScreen(activePlayer[0], "PLAYER", 120, playerEnergy))).play();
                return;
            } else if (playerPos == 99 && playerEnergy < 1000) {
                cellPanes[playerPos].getChildren().remove(playerToken);
                playerPos = 0;
                cellPanes[playerPos].getChildren().add(playerToken);
                showFloatingMessage("⚠ Not enough energy! Sent back to START! Need 1000 energy to win.", Color.ORANGERED);
                updateUIState();
            }

            // Switch to CPU after a short delay
            isPlayerTurn = false;
            applyTurnGlow(false);
            gameStatusLbl.setText("🤖 CPU's TURN...");
            gameStatusLbl.setTextFill(OPPONENT_COLOR);
            new Timeline(new KeyFrame(Duration.seconds(1.8), e -> executeCpuTurn(diceBtn))).play();
        });
    }

    /** Animate a token one cell at a time, playing footstep sound each step. */
    private void animateMoveStepByStep(boolean isPlayer, int fromPos, int toPos, Runnable onDone) {
        if (fromPos == toPos) {
            if (onDone != null) Platform.runLater(onDone);
            return;
        }
        int direction = (toPos > fromPos) ? 1 : -1;
        int totalSteps = Math.abs(toPos - fromPos);
        int[] stepsLeft = { totalSteps };

        // Use a recursive PauseTransition so each step fires reliably
        Runnable[] stepRef = { null };
        stepRef[0] = () -> {
            if (stepsLeft[0] <= 0) {
                if (onDone != null) onDone.run();
                return;
            }
            // Move one cell
            if (isPlayer) {
                cellPanes[playerPos].getChildren().remove(playerToken);
                playerPos += direction;
                cellPanes[playerPos].getChildren().add(playerToken);
            } else {
                cellPanes[opponentPos].getChildren().remove(opponentToken);
                opponentPos += direction;
                cellPanes[opponentPos].getChildren().add(opponentToken);
            }
            playFootstepSfx();
            stepsLeft[0]--;

            // Schedule next step
            PauseTransition pause = new PauseTransition(Duration.millis(180));
            pause.setOnFinished(e -> stepRef[0].run());
            pause.play();
        };

        // Start first step after initial small delay
        PauseTransition first = new PauseTransition(Duration.millis(80));
        first.setOnFinished(e -> stepRef[0].run());
        first.play();
    }

    /** Play only the first ~0.35 s of the footstep sound (one single step). */
    private void playFootstepSfx() {
        try {
            String uri = resolveSoundUri(SFX_FOOTSTEP);
            if (uri == null) return;
            MediaPlayer p = new MediaPlayer(new Media(uri));
            p.setVolume(0.9);
            p.setStopTime(javafx.util.Duration.millis(350)); // only first footstep
            p.setOnEndOfMedia(p::dispose);
            p.play();
        } catch (Exception e) {
            System.err.println("Warning: could not play footstep: " + e.getMessage());
        }
    }

    private void executeCpuTurn(Button diceBtn) {
        // Animate CPU dice canvas first, then resolve turn
        if (opponentDiceAnim != null) opponentDiceAnim.stop();

        final int[] finalRollHolder = {1};
        opponentDiceAnim = new Timeline(new KeyFrame(Duration.millis(60), ev -> {
            int fakeRoll = (int)(Math.random() * 6) + 1;
            finalRollHolder[0] = fakeRoll;
            if (opponentDiceCanvas != null)
                drawDiceFace(opponentDiceCanvas.getGraphicsContext2D(), fakeRoll, OPPONENT_COLOR_HEX);
        }));
        opponentDiceAnim.setCycleCount(18);
        opponentDiceAnim.setOnFinished(ev -> {
            int roll = (int) (Math.random() * 6) + 1;

            // Show final face with bounce
            if (opponentDiceCanvas != null) {
                drawDiceFace(opponentDiceCanvas.getGraphicsContext2D(), roll, OPPONENT_COLOR_HEX);
                ScaleTransition bounce = new ScaleTransition(Duration.millis(200), opponentDiceCanvas);
                bounce.setFromX(1.0); bounce.setFromY(1.0);
                bounce.setToX(1.25); bounce.setToY(1.25);
                bounce.setAutoReverse(true); bounce.setCycleCount(2); bounce.play();
            }

            if (opponentFrozen) {
                opponentFrozen = false;
                gameStatusLbl.setText("🧊 CPU was FROZEN! Turn skipped.");
                updateUIState();
                // Restore player turn immediately since no movement
                isPlayerTurn = true;
                applyTurnGlow(true);
                gameStatusLbl.setText("⚡ YOUR TURN  —  Roll the dice!");
                gameStatusLbl.setTextFill(PLAYER_COLOR);
                diceBtn.setText("🎲  ROLL DICE");
                diceBtn.setDisable(false);
            } else {
                int effectiveRoll = applyMoveEffect(roll, false);
                int targetPos = Math.max(0, Math.min(opponentPos + effectiveRoll, 99));
                animateMoveStepByStep(false, opponentPos, targetPos, () -> {
                    applyCellEffect(false);
                    updateUIState();

                    // Check CPU win — must have 1000+ energy at cell 99
                    if (opponentPos == 99 && opponentEnergy >= 1000) {
                        new Timeline(new KeyFrame(Duration.seconds(1), e -> showVictoryScreen(activeOpponent[0], "CPU", 120, opponentEnergy))).play();
                        return;
                    } else if (opponentPos == 99 && opponentEnergy < 1000) {
                        cellPanes[opponentPos].getChildren().remove(opponentToken);
                        opponentPos = 0;
                        cellPanes[opponentPos].getChildren().add(opponentToken);
                        showFloatingMessage("⚠ CPU reached the door but lacks energy! CPU sent back to START!", Color.ORANGERED);
                        updateUIState();
                    }

                    isPlayerTurn = true;
                    applyTurnGlow(true);
                    gameStatusLbl.setText("⚡ YOUR TURN  —  Roll the dice!");
                    gameStatusLbl.setTextFill(PLAYER_COLOR);
                    diceBtn.setText("🎲  ROLL DICE");
                    diceBtn.setDisable(false);
                });
            }

            // (Win check and turn restore moved into animateMoveStepByStep callback above)
        });
        opponentDiceAnim.play();
        playDiceSfx(); // CPU dice rolling sound
    }

    // Computes effective move distance based on monster type abilities
    private int applyMoveEffect(int roll, boolean isPlayer) {
        String type = isPlayer ? activePlayer[1] : activeOpponent[1];
        int momentum = isPlayer ? playerMomentum : opponentMomentum;
        int focus    = isPlayer ? playerFocusTurns : opponentFocusTurns;

        int result;
        switch (type) {
            case "Dasher":
                if (momentum > 0) {
                    result = roll * 3;
                    if (isPlayer) playerMomentum--; else opponentMomentum--;
                } else {
                    result = roll * 2;
                }
                break;
            case "MultiTasker":
                if (focus > 0) {
                    result = roll;
                    if (isPlayer) playerFocusTurns--; else opponentFocusTurns--;
                } else {
                    result = roll / 2;
                }
                break;
            default: // Dynamo, Schemer — normal movement
                result = roll;
        }

        // Confusion swaps roles effect: move backwards
        if (confusionTurns > 0) result = -result;

        return result;
    }

    // Apply the cell effect for whoever just landed
    private void applyCellEffect(boolean isPlayer) {
        int pos    = isPlayer ? playerPos : opponentPos;
        int myEng  = isPlayer ? playerEnergy : opponentEnergy;
        int oppEng = isPlayer ? opponentEnergy : playerEnergy;
        boolean myShield  = isPlayer ? playerHasShield  : opponentHasShield;
        boolean oppShield = isPlayer ? opponentHasShield : playerHasShield;
        String myType = isPlayer ? activePlayer[1]   : activeOpponent[1];

        // Contamination sock cells — player MUST reach the sock cell, then falls down with animation + sound at landing
        if (sockCells.contains(pos)) {
            int sockDest = sockDestMap.getOrDefault(pos, Math.max(0, pos - (6 + (pos % 15))));
            // Play sock sound immediately when touching the sock
            playBoardSfx(SFX_SOCK);
            showFloatingMessage("🧦 Contamination Sock! Falling down...", Color.MEDIUMPURPLE);
            // Animate falling DOWN step by step (120ms per cell — slower, like sliding/falling)
            final boolean fp2 = isPlayer;
            final int finalSockDest = sockDest;
            int startSock = isPlayer ? playerPos : opponentPos;
            int totalDown = Math.abs(startSock - finalSockDest);
            int[] stepsLeftSock = {totalDown};
            int[] curPosSock = {startSock};
            Runnable[] sockStepRef = {null};
            sockStepRef[0] = () -> {
                if (stepsLeftSock[0] <= 0) {
                    // Landed — apply energy penalty
                    if (fp2) {
                        playerEnergy = applyEnergy(playerEnergy, -100, myShield, false, myType);
                        playerHasShield = false;
                    } else {
                        opponentEnergy = applyEnergy(opponentEnergy, -100, oppShield, false, myType);
                        opponentHasShield = false;
                    }
                    showFloatingMessage("🧦 Landed! -100 energy!", Color.MEDIUMPURPLE);
                    updateUIState();
                    return;
                }
                if (fp2) {
                    cellPanes[playerPos].getChildren().remove(playerToken);
                    playerPos = curPosSock[0] - 1;
                    curPosSock[0] = playerPos;
                    cellPanes[playerPos].getChildren().add(playerToken);
                } else {
                    cellPanes[opponentPos].getChildren().remove(opponentToken);
                    opponentPos = curPosSock[0] - 1;
                    curPosSock[0] = opponentPos;
                    cellPanes[opponentPos].getChildren().add(opponentToken);
                }
                stepsLeftSock[0]--;
                PauseTransition fallStep = new PauseTransition(Duration.millis(120)); // slower fall effect
                fallStep.setOnFinished(ev2 -> sockStepRef[0].run());
                fallStep.play();
            };
            PauseTransition sockStart = new PauseTransition(Duration.millis(80));
            sockStart.setOnFinished(ev -> sockStepRef[0].run());
            sockStart.play();
            return;
        }

        // Ladder cells — player must TOUCH the ladder to climb up; animate step-by-step with whoosh sound
        if (beltCells.contains(pos)) {
            // Match the drawn ladder pairs to find destination for this cell
            int[][] ladderPairs = {{6,31},{22,37},{44,55},{52,62},{66,68}};
            int ladderDest = -1;
            for (int[] lp : ladderPairs) {
                if (lp[0] == pos) { ladderDest = lp[1]; break; }
            }
            // Fallback: if no exact match, find nearest ladder base
            if (ladderDest == -1) {
                int best = -1, bestDist = Integer.MAX_VALUE;
                for (int[] lp : ladderPairs) {
                    int d = Math.abs(lp[0] - pos);
                    if (d < bestDist) { bestDist = d; best = lp[1]; }
                }
                ladderDest = (best != -1) ? best : Math.min(pos + 15, 99);
            }
            final int finalDest = ladderDest;
            // Play ladder whoosh sound immediately
            playBoardSfx(SFX_LADDER);
            showFloatingMessage("🪜 LADDER! Climb up fast!", Color.CYAN);
            // Animate step-by-step climb upward (fast — 80ms per cell)
            final boolean fp = isPlayer;
            int startPos2 = isPlayer ? playerPos : opponentPos;
            int totalUp = Math.abs(finalDest - startPos2);
            int[] stepsLeft = {totalUp};
            int[] curPos = {startPos2};
            Runnable[] stepRef = {null};
            stepRef[0] = () -> {
                if (stepsLeft[0] <= 0) {
                    // Done climbing — update energy or other effects
                    updateUIState();
                    return;
                }
                if (fp) {
                    cellPanes[playerPos].getChildren().remove(playerToken);
                    playerPos = curPos[0] + 1;
                    curPos[0] = playerPos;
                    cellPanes[playerPos].getChildren().add(playerToken);
                } else {
                    cellPanes[opponentPos].getChildren().remove(opponentToken);
                    opponentPos = curPos[0] + 1;
                    curPos[0] = opponentPos;
                    cellPanes[opponentPos].getChildren().add(opponentToken);
                }
                stepsLeft[0]--;
                PauseTransition climbStep = new PauseTransition(Duration.millis(80)); // fast climb
                climbStep.setOnFinished(ev2 -> stepRef[0].run());
                climbStep.play();
            };
            PauseTransition climbStart = new PauseTransition(Duration.millis(60));
            climbStart.setOnFinished(ev -> stepRef[0].run());
            climbStart.play();
            return;
        }

        // Door cells — only trigger when player actually lands on a blue (scarer) or green (laugher) door cell
        if (randomDoorCells.contains(pos)) {
            // Look up exact door type from the board map built in buildBoardGrid
            boolean isScarerDoor = "SCARER".equals(doorTypeMap.get(pos));
            // Play correct sound: roar ONLY for blue scarer door, laugh ONLY for green laugher door
            playDoorSfx(isScarerDoor ? SFX_SCARER_DOOR : SFX_LAUGHER_DOOR);
            String myRole    = isPlayer ? activePlayer[1]  : activeOpponent[1];
            // Simplified role check: odd positions alternate roles
            // In full game, door role is loaded from CSV. Here we use role comparison.
            boolean isMatchingTeam; 
            // Player's side role matches door?
            String playerTeamRole = (activePlayer == SCARER_MONSTERS[0] || activePlayer == SCARER_MONSTERS[1] ||
                                     activePlayer == SCARER_MONSTERS[2] || activePlayer == SCARER_MONSTERS[3]) ? "SCARER" : "LAUGHER";
            String oppTeamRole = playerTeamRole.equals("SCARER") ? "LAUGHER" : "SCARER";
            String currentTeamRole = isPlayer ? playerTeamRole : oppTeamRole;
            String doorRole = isScarerDoor ? "SCARER" : "LAUGHER";
            isMatchingTeam = currentTeamRole.equals(doorRole);

            int energyEffect = 90 + (pos % 40); // variable bonus 90–130
            if (isMatchingTeam) {
                // Gain energy for matching team
                int gain = energyEffect;
                if (isPlayer) playerEnergy = applyEnergy(playerEnergy, gain, false, true, myType);
                else           opponentEnergy = applyEnergy(opponentEnergy, gain, false, true, myType);
                showFloatingMessage("🚪 Matching Door! +" + gain + " energy!", Color.GOLD);
            } else {
                // Wrong team: lose energy (shield blocks)
                if (isPlayer) {
                    if (playerHasShield) { playerHasShield = false; showFloatingMessage("🛡 Shield blocked door damage!", Color.LIGHTBLUE); }
                    else { playerEnergy = Math.max(0, playerEnergy - energyEffect); showFloatingMessage("🚪 Wrong door! -" + energyEffect + " energy!", Color.ORANGERED); }
                } else {
                    if (opponentHasShield) { opponentHasShield = false; showFloatingMessage("🛡 CPU shield blocked!", Color.LIGHTBLUE); }
                    else { opponentEnergy = Math.max(0, opponentEnergy - energyEffect); showFloatingMessage("🚪 Wrong door! CPU -" + energyEffect + " energy!", Color.ORANGERED); }
                }
            }
            return;
        }

        // Card cells
        if (isInArray(CARD_CELL_INDICES, pos)) {
            playBoardSfx(SFX_CARD); // card draw sound
            drawRandomCardAndExecute(isPlayer);
            return;
        }

        // Monster cells
        if (monsterCells.containsKey(pos)) {
            showFloatingMessage("👾 Monster Cell! Powerup triggered!", Color.ORANGE);
            if (isPlayer) activatePowerup(true);
            else          activatePowerup(false);
        }
    }

    // Apply energy considering monster type bonuses (Dynamo doubles, Schemer +10, MultiTasker +200)
    private int applyEnergy(int currentEnergy, int delta, boolean hasShield, boolean isGain, String type) {
        if (!isGain && hasShield) return currentEnergy; // shield blocked

        if (isGain) {
            switch (type) {
                case "Dynamo":      delta *= 2;        break;
                case "Schemer":     delta += 10;       break;
                case "MultiTasker": delta += 200;      break;
            }
        }
        return Math.max(0, currentEnergy + delta);
    }

    private void activatePowerup(boolean isPlayer) {
        String type = isPlayer ? activePlayer[1] : activeOpponent[1];
        switch (type) {
            case "Dynamo":
                if (isPlayer) opponentFrozen = true; else playerFrozen = true;
                showFloatingMessage("❄ DYNAMO POWERUP: Opponent frozen next turn!", Color.LIGHTBLUE);
                break;
            case "Dasher":
                if (isPlayer) playerMomentum = 3; else opponentMomentum = 3;
                showFloatingMessage("🚀 DASHER POWERUP: 3x speed for 3 turns!", Color.YELLOW);
                break;
            case "MultiTasker":
                if (isPlayer) playerFocusTurns = 2; else opponentFocusTurns = 2;
                showFloatingMessage("🎯 MULTITASKER POWERUP: Normal speed for 2 turns!", Color.LIGHTGREEN);
                break;
            case "Schemer":
                // Steal 10 from opponent
                if (isPlayer) {
                    int stolen = Math.min(10, opponentEnergy);
                    opponentEnergy -= stolen; playerEnergy += stolen;
                } else {
                    int stolen = Math.min(10, playerEnergy);
                    playerEnergy -= stolen; opponentEnergy += stolen;
                }
                showFloatingMessage("🦹 SCHEMER POWERUP: Chain Attack! Stole energy!", Color.ORANGERED);
                break;
        }
    }

    // ─── Draw a dice face onto a Canvas GraphicsContext ──────────────────────
    // value 0 = idle dash, 1-6 = standard die faces
    private void drawDiceFace(GraphicsContext gc, int value, String accentColorHex) {
        double W = 80, H = 80, R = 12;   // canvas size and corner radius
        double pad = 8, dotR = 6;         // padding and dot radius

        gc.clearRect(0, 0, W, H);

        // Dice body — dark rounded rect with colored border
        gc.setFill(Color.web("#1a1a2e"));
        gc.fillRoundRect(2, 2, W - 4, H - 4, R * 2, R * 2);
        gc.setStroke(Color.web(accentColorHex));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(2, 2, W - 4, H - 4, R * 2, R * 2);

        if (value == 0) {
            // Idle: draw a centered dash
            gc.setFill(Color.web(accentColorHex + "88"));
            gc.fillRect(W / 2 - 14, H / 2 - 3, 28, 6);
            return;
        }

        // Dot positions (normalized 0–1 within the padded area)
        // Each entry: {cx, cy} in grid coords (col 0/1/2, row 0/1/2) mapped to pixel
        double inner = W - pad * 2;
        double step  = inner / 3.0;
        double[] cx  = {pad + step * 0.5, pad + step * 1.5, pad + step * 2.5};
        double[] cy  = {pad + step * 0.5, pad + step * 1.5, pad + step * 2.5};

        // Dot layout per face [col-index, row-index] pairs
        int[][] dots;
        switch (value) {
            case 1: dots = new int[][]{{1,1}};                                                          break;
            case 2: dots = new int[][]{{0,0},{2,2}};                                                    break;
            case 3: dots = new int[][]{{0,0},{1,1},{2,2}};                                              break;
            case 4: dots = new int[][]{{0,0},{2,0},{0,2},{2,2}};                                        break;
            case 5: dots = new int[][]{{0,0},{2,0},{1,1},{0,2},{2,2}};                                  break;
            case 6: dots = new int[][]{{0,0},{2,0},{0,1},{2,1},{0,2},{2,2}};                            break;
            default: dots = new int[][]{};
        }

        gc.setFill(Color.web(accentColorHex));
        for (int[] d : dots) {
            double x = cx[d[0]];
            double y = cy[d[1]];
            gc.fillOval(x - dotR, y - dotR, dotR * 2, dotR * 2);
        }
    }

    private boolean isInArray(int[] arr, int val) {
        for (int v : arr) if (v == val) return true;
        return false;
    }

    // ─── Apply turn glow to portrait frames ──────────────────────────────────
    private void applyTurnGlow(boolean isPlayerTurnNow) {
        if (playerPortraitFrame != null) {
            if (isPlayerTurnNow) {
                playerPortraitFrame.setStyle(
                    "-fx-border-color: " + PLAYER_COLOR_HEX + "; -fx-border-width: 4;" +
                    " -fx-border-radius: 80; -fx-background-radius: 80; -fx-background-color: rgba(0,0,0,0.4);" +
                    " -fx-effect: dropshadow(gaussian, " + PLAYER_COLOR_HEX + ", 35, 0.9, 0, 0);");
                opponentPortraitFrame.setStyle(
                    "-fx-border-color: " + OPPONENT_COLOR_HEX + "; -fx-border-width: 3;" +
                    " -fx-border-radius: 80; -fx-background-radius: 80; -fx-background-color: rgba(0,0,0,0.4);");
            } else {
                opponentPortraitFrame.setStyle(
                    "-fx-border-color: " + OPPONENT_COLOR_HEX + "; -fx-border-width: 4;" +
                    " -fx-border-radius: 80; -fx-background-radius: 80; -fx-background-color: rgba(0,0,0,0.4);" +
                    " -fx-effect: dropshadow(gaussian, " + OPPONENT_COLOR_HEX + ", 35, 0.9, 0, 0);");
                playerPortraitFrame.setStyle(
                    "-fx-border-color: " + PLAYER_COLOR_HEX + "; -fx-border-width: 3;" +
                    " -fx-border-radius: 80; -fx-background-radius: 80; -fx-background-color: rgba(0,0,0,0.4);");
            }
        }
    }

    // ─── Update both side panels' live stats ─────────────────────────────────
    private void updateUIState() {
        if (playerEnergyLbl != null) {
            playerEnergyLbl.setText("⚡ Energy: " + playerEnergy);
            playerShieldLbl.setText(playerHasShield ? "🛡 SHIELDED" : "🛡 No Shield");
            playerShieldLbl.setTextFill(playerHasShield ? Color.LIGHTGREEN : Color.GRAY);

            opponentEnergyLbl.setText("⚡ Energy: " + opponentEnergy);
            opponentShieldLbl.setText(opponentHasShield ? "🛡 SHIELDED" : "🛡 No Shield");
            opponentShieldLbl.setTextFill(opponentHasShield ? Color.LIGHTGREEN : Color.GRAY);
        }

        // Update token positions
        for (StackPane sp : cellPanes) {
            if (sp != null) {
                sp.getChildren().remove(playerToken);
                sp.getChildren().remove(opponentToken);
            }
        }
        cellPanes[playerPos].getChildren().add(playerToken);
        cellPanes[opponentPos].getChildren().add(opponentToken);
    }

    // Small floating toast message
    private void showFloatingMessage(String text, Color color) {
        if (!(stage.getScene().getRoot() instanceof StackPane)) return;
        StackPane root = (StackPane) stage.getScene().getRoot();

        Label msg = new Label(text);
        msg.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        msg.setTextFill(color);
        msg.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-padding: 10 20; -fx-background-radius: 10;" +
                     " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        StackPane.setAlignment(msg, Pos.CENTER);

        root.getChildren().add(msg);

        FadeTransition ft = new FadeTransition(Duration.seconds(0.5), msg);
        ft.setDelay(Duration.seconds(1.8));
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> root.getChildren().remove(msg));

        TranslateTransition tt = new TranslateTransition(Duration.seconds(2.3), msg);
        tt.setFromY(0); tt.setToY(-50);

        ft.play(); tt.play();
    }

    // ══════════════════════════════════════════════════════════════
    //  CARD SYSTEM — full logic matching game engine
    // ══════════════════════════════════════════════════════════════

    public void drawRandomCardAndExecute(boolean isPlayerCard) {
        // Cards with rarity weights matching cards.csv
        Object[][] cardDeck = {
            // {name, description, imageName, rarity, cardType, extraParam}
            {"Position Swap",       "Swap places with opponent if you're behind",      "card_swapper.png",       4, "SWAPPER",    null},
            {"Super Shield",        "Block the next negative effect",                   "card_shield.png",        5, "SHIELD",     null},
            {"Small Snatcher",      "Steal 50 energy from opponent",                    "card_small_snatcher.png", 3, "ENERGYSTEAL",50},
            {"Sneaky Thief",        "Steal 100 energy from opponent",                   "card_snatcher.png",      2, "ENERGYSTEAL",100},
            {"Contamination Code",  "YOU return to cell 0",                             "card_contamination.png", 2, "STARTOVER",  false},
            {"2319 Alert",          "OPPONENT returns to cell 0",                       "card_2319.png",          3, "STARTOVER",  true},
            {"Mind Scramble",       "Both confused 2 turns — move reversed",            "card_scramble.png",      3, "CONFUSION",  2},
            {"Total Confusion",     "Both confused 3 turns — move reversed",            "card_confusion.png",     2, "CONFUSION",  3},
        };

        // Weighted random draw (by rarity)
        List<Object[]> weighted = new ArrayList<>();
        for (Object[] card : cardDeck) {
            int rarity = (int) card[3];
            for (int i = 0; i < rarity; i++) weighted.add(card);
        }
        Collections.shuffle(weighted);
        Object[] drawn = weighted.get(0);

        String cardName = (String) drawn[0];
        String cardDesc = (String) drawn[1];
        String cardImg  = (String) drawn[2];
        String cardType = (String) drawn[4];
        Object extra    = drawn[5];

        showCardAnimation(cardName, cardDesc, cardImg, () ->
            executeCardLogic(cardType, extra, isPlayerCard));
    }

    private void executeCardLogic(String type, Object extra, boolean isPlayerCard) {
        switch (type) {
            case "SWAPPER":
                // Swap only if current player is behind
                if (isPlayerCard && playerPos < opponentPos) {
                    int tmp = playerPos; playerPos = opponentPos; opponentPos = tmp;
                    showFloatingMessage("🔀 Positions SWAPPED!", Color.GOLD);
                } else if (!isPlayerCard && opponentPos < playerPos) {
                    int tmp = playerPos; playerPos = opponentPos; opponentPos = tmp;
                    showFloatingMessage("🔀 CPU swapped positions!", Color.GOLD);
                } else {
                    showFloatingMessage("🔀 Swap: already ahead, no effect.", Color.LIGHTGRAY);
                }
                break;

            case "SHIELD":
                // Shields player who drew card; removes opponent shield
                if (isPlayerCard) {
                    opponentHasShield = false;
                    playerHasShield   = true;
                    showFloatingMessage("🛡 YOU are now SHIELDED!", Color.LIGHTBLUE);
                } else {
                    playerHasShield    = false;
                    opponentHasShield  = true;
                    showFloatingMessage("🛡 CPU is now SHIELDED!", Color.LIGHTBLUE);
                }
                break;

            case "ENERGYSTEAL":
                int amount = (Integer) extra;
                performEnergySteal(amount, isPlayerCard);
                break;

            case "STARTOVER":
                boolean lucky = (Boolean) extra;
                if (lucky) {
                    // Lucky = opponent goes back
                    opponentPos = 0;
                    showFloatingMessage("🚨 2319 Alert! CPU sent back to START!", Color.RED);
                } else {
                    // Unlucky = card drawer goes back
                    if (isPlayerCard) { playerPos = 0;   showFloatingMessage("☠ Contamination Code! YOU go back to START!", Color.PURPLE); }
                    else              { opponentPos = 0; showFloatingMessage("☠ Contamination Code! CPU goes back to START!", Color.PURPLE); }
                }
                break;

            case "CONFUSION":
                int duration = (Integer) extra;
                confusionTurns = duration;
                showFloatingMessage("🌀 CONFUSION for " + duration + " turns! Movement reversed!", Color.ORANGE);
                break;
        }
        updateUIState();
    }

    private void performEnergySteal(int amount, boolean isPlayerCard) {
        if (isPlayerCard) {
            if (opponentHasShield) {
                opponentHasShield = false;
                showFloatingMessage("🛡 CPU shield blocked the steal!", Color.LIGHTBLUE);
            } else {
                int stolen = Math.min(amount, opponentEnergy);
                opponentEnergy -= stolen; playerEnergy += stolen;
                showFloatingMessage("💰 Stole " + stolen + " energy from CPU!", Color.GOLD);
            }
        } else {
            if (playerHasShield) {
                playerHasShield = false;
                showFloatingMessage("🛡 Your shield blocked the steal!", Color.LIGHTBLUE);
            } else {
                int stolen = Math.min(amount, playerEnergy);
                playerEnergy -= stolen; opponentEnergy += stolen;
                showFloatingMessage("💰 CPU stole " + stolen + " energy from you!", Color.ORANGERED);
            }
        }
    }

    public void showCardAnimation(String name, String desc, String img, Runnable onComplete) {
        if (!(stage.getScene().getRoot() instanceof StackPane)) return;
        StackPane root = (StackPane) stage.getScene().getRoot();

        // ── Dim overlay ───────────────────────────────────────────────────────
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.85);");

        // ── Card cover (CardBackground.png) ───────────────────────────────────
        ImageView coverView = getSafelyLoadedImage("card_background.png");
        if (coverView != null) { coverView.setFitWidth(360); coverView.setPreserveRatio(true); }
        StackPane coverPane = new StackPane();
        coverPane.setAlignment(Pos.CENTER);
        if (coverView != null) coverPane.getChildren().add(coverView);
        coverPane.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,200,255,0.7), 35, 0.5, 0, 0);");

        // ── Revealed card (actual card image + name + desc) ───────────────────
        ImageView cardView = getSafelyLoadedImage(img);
        if (cardView != null) { cardView.setFitWidth(360); cardView.setPreserveRatio(true); }

        Label descLbl = new Label(desc);
        descLbl.setFont(Font.font("Arial", FontWeight.BOLD, 18)); descLbl.setTextFill(Color.WHITE);
        descLbl.setWrapText(true); descLbl.setMaxWidth(280); descLbl.setAlignment(javafx.geometry.Pos.CENTER);
        descLbl.setStyle("-fx-background-color: rgba(0,0,0,0.65); -fx-padding: 7 16; -fx-background-radius: 10;");

        VBox revealBox = new VBox(14);
        revealBox.setAlignment(Pos.CENTER);
        if (cardView != null) revealBox.getChildren().add(cardView);
        revealBox.getChildren().add(descLbl);
        revealBox.setVisible(false); // hidden until flip completes

        // ── Wrapper holds both — only one visible at a time ───────────────────
        StackPane cardHolder = new StackPane(coverPane, revealBox);
        cardHolder.setAlignment(Pos.CENTER);
        overlay.getChildren().add(cardHolder);
        root.getChildren().add(overlay);

        // ─── PHASE 1: Cover pops in ───────────────────────────────────────────
        coverPane.setScaleX(0.05); coverPane.setScaleY(0.05);
        Timeline popIn = new Timeline(
            new KeyFrame(Duration.ZERO,
                new javafx.animation.KeyValue(coverPane.scaleXProperty(), 0.05, javafx.animation.Interpolator.EASE_IN),
                new javafx.animation.KeyValue(coverPane.scaleYProperty(), 0.05, javafx.animation.Interpolator.EASE_IN)),
            new KeyFrame(Duration.millis(350),
                new javafx.animation.KeyValue(coverPane.scaleXProperty(), 1.08, javafx.animation.Interpolator.EASE_OUT),
                new javafx.animation.KeyValue(coverPane.scaleYProperty(), 1.08, javafx.animation.Interpolator.EASE_OUT)),
            new KeyFrame(Duration.millis(480),
                new javafx.animation.KeyValue(coverPane.scaleXProperty(), 1.0),
                new javafx.animation.KeyValue(coverPane.scaleYProperty(), 1.0))
        );

        // ─── PHASE 2: Flip (squeeze cover to 0, swap, expand reveal) ─────────
        // Squeeze cover ScaleX to 0
        Timeline flipOut = new Timeline(
            new KeyFrame(Duration.ZERO,
                new javafx.animation.KeyValue(cardHolder.scaleXProperty(), 1.0)),
            new KeyFrame(Duration.millis(220),
                new javafx.animation.KeyValue(cardHolder.scaleXProperty(), 0.0, javafx.animation.Interpolator.EASE_IN))
        );
        flipOut.setDelay(Duration.millis(900)); // pause on cover before flip

        // Expand reveal ScaleX from 0 to 1
        Timeline flipIn = new Timeline(
            new KeyFrame(Duration.ZERO,
                new javafx.animation.KeyValue(cardHolder.scaleXProperty(), 0.0)),
            new KeyFrame(Duration.millis(260),
                new javafx.animation.KeyValue(cardHolder.scaleXProperty(), 1.05, javafx.animation.Interpolator.EASE_OUT)),
            new KeyFrame(Duration.millis(380),
                new javafx.animation.KeyValue(cardHolder.scaleXProperty(), 1.0))
        );

        flipOut.setOnFinished(e -> {
            // Mid-flip: swap cover → reveal
            coverPane.setVisible(false);
            revealBox.setVisible(true);
            flipIn.play();
        });

        // ─── PHASE 3: Fade out overlay after showing revealed card ────────────
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), overlay);
        fadeOut.setDelay(Duration.seconds(2.2)); fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            root.getChildren().remove(overlay);
            if (onComplete != null) onComplete.run();
        });

        flipIn.setOnFinished(e -> fadeOut.play());

        popIn.play();
        popIn.setOnFinished(e -> flipOut.play());
    }

    // ══════════════════════════════════════════════════════════════
    //  VICTORY SCREEN
    // ══════════════════════════════════════════════════════════════

    public void showVictoryScreen(String winnerName, String team, int timeTaken, int score) {
        if (mediaPlayer != null) { mediaPlayer.stop(); mediaPlayer.dispose(); mediaPlayer = null; }
        ScoreManager.saveScore(winnerName, team, timeTaken, score);
        if (stage.getScene() != null) stage.getScene().setOnKeyPressed(null);

        // ── Load images ───────────────────────────────────────────────────────
        javafx.scene.image.Image imgClosed  = loadImageDirect("victory_door_closed.png");
        javafx.scene.image.Image imgOpening = loadImageDirect("victory_door_opening.png");
        javafx.scene.image.Image imgOpen    = loadImageDirect("victory_door_open.png");

        String monsterFile = "sulley.png";
        if      (winnerName.contains("Randall"))    monsterFile = "randall.png";
        else if (winnerName.contains("Roz"))        monsterFile = "roz.png";
        else if (winnerName.contains("Waternoose")) monsterFile = "waternoose.png";
        else if (winnerName.contains("Mike"))       monsterFile = "mike.png";
        else if (winnerName.contains("Celia"))      monsterFile = "celia.png";
        else if (winnerName.contains("Fungus"))     monsterFile = "fungus.png";
        else if (winnerName.contains("Yeti"))       monsterFile = "yeti.png";
        javafx.scene.image.Image imgMonster = loadImageDirect(monsterFile);

        // ── Door views (same height, stacked) ────────────────────────────────
        double doorH = 380;
        ImageView ivClosed  = makeIV(imgOpening, doorH); // red-button closed door
        ImageView ivOpening = makeIV(imgClosed,  doorH); // door swinging ajar
        ImageView ivOpen    = makeIV(imgOpen,    doorH);
        // Only closed door visible at start
        if (ivOpening != null) ivOpening.setOpacity(0);
        if (ivOpen    != null) ivOpen.setOpacity(0);

        // Monster sized at 58% of door height, starts hidden below
        double monsterH = doorH * 0.58;
        ImageView ivMonster = makeIV(imgMonster, monsterH);
        if (ivMonster != null) ivMonster.setOpacity(0);

        // Single stack: door layers + monster all together, bottom-aligned
        // Monster sits at BOTTOM_CENTER so its feet rest on the mat
        StackPane doorWithMonster = new StackPane();
        doorWithMonster.setAlignment(Pos.BOTTOM_CENTER);
        if (ivClosed  != null) doorWithMonster.getChildren().add(ivClosed);
        if (ivOpening != null) doorWithMonster.getChildren().add(ivOpening);
        if (ivOpen    != null) doorWithMonster.getChildren().add(ivOpen);
        if (ivMonster != null) {
            StackPane.setAlignment(ivMonster, Pos.BOTTOM_CENTER);
            // Small upward nudge so feet sit exactly on the mat stripe
            ivMonster.setTranslateY(-8);
            doorWithMonster.getChildren().add(ivMonster);
        }

        // ── Text ──────────────────────────────────────────────────────────────
        Label victoryLabel = new Label("🏆  VICTORY!");
        victoryLabel.setFont(Font.font("Impact", FontWeight.BOLD, 60));
        victoryLabel.setTextFill(Color.GOLD);
        victoryLabel.setStyle("-fx-effect: dropshadow(gaussian,rgba(255,215,0,0.4),12,0.3,0,0);");
        victoryLabel.setOpacity(0);

        Label detailsLabel = new Label(winnerName + " reached Boo's Door!\nFinal Energy: " + score);
        detailsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        detailsLabel.setTextFill(Color.WHITE);
        detailsLabel.setAlignment(javafx.geometry.Pos.CENTER);
        detailsLabel.setOpacity(0);

        Button viewScoreboardBtn = createStyledButton("VIEW SCOREBOARD");
        viewScoreboardBtn.setOnAction(e -> showScoreboardScreen());
        viewScoreboardBtn.setOpacity(0);

        Button mainMenuBtn = createStyledButton("RETURN TO MAIN MENU");
        mainMenuBtn.setOnAction(e -> showMainMenu());
        mainMenuBtn.setOpacity(0);

        VBox textBox = new VBox(14, victoryLabel, detailsLabel, viewScoreboardBtn, mainMenuBtn);
        textBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(10, doorWithMonster, textBox);
        layout.setAlignment(Pos.CENTER);

        // ── Root — show immediately with closed door visible ──────────────────
        StackPane root = new StackPane(layout);
        root.setStyle("-fx-background-color: #0a0a0a;");
        stage.getScene().setRoot(root);

        // ── Fade helper ───────────────────────────────────────────────────────
        java.util.function.BiConsumer<javafx.scene.Node, Double> fadeTo = (node, val) -> {
            if (node == null) return;
            FadeTransition ft = new FadeTransition(Duration.millis(500), node);
            ft.setToValue(val); ft.play();
        };

        // ── SEQUENCE ─────────────────────────────────────────────────────────
        // Phase 0: play fanfare immediately + start animation chain
        try {
            String uri = resolveSoundUri("victory_fanfare.mpeg");
            if (uri != null) {
                MediaPlayer fanfare = new MediaPlayer(new Media(uri));
                fanfare.setVolume(1.0); fanfare.play();
            }
        } catch (Exception ex) { System.err.println("Fanfare: " + ex.getMessage()); }

        // Phase 1 (800ms): show closed door (already visible), then cross-fade → opening
        new Timeline(new KeyFrame(Duration.millis(800), e1 -> {
            fadeTo.accept(ivClosed,  0.0);
            fadeTo.accept(ivOpening, 1.0);

            // Phase 2 (900ms): opening → fully open golden glow
            new Timeline(new KeyFrame(Duration.millis(900), e2 -> {
                fadeTo.accept(ivOpening, 0.0);
                fadeTo.accept(ivOpen,    1.0);

                // Phase 3 (600ms): monster rises onto mat from below
                new Timeline(new KeyFrame(Duration.millis(600), e3 -> {
                    if (ivMonster != null) {
                        FadeTransition fm = new FadeTransition(Duration.millis(600), ivMonster);
                        fm.setToValue(1); fm.play();
                        TranslateTransition rise = new TranslateTransition(Duration.millis(600), ivMonster);
                        rise.setFromY(60);   // starts below mat
                        rise.setToY(-8);     // lands on mat
                        rise.play();
                    }
                    // Phase 4 (700ms): victory text fades in
                    new Timeline(new KeyFrame(Duration.millis(700), e4 -> {
                        fadeTo.accept(victoryLabel,      1.0);
                        fadeTo.accept(detailsLabel,      1.0);
                        fadeTo.accept(viewScoreboardBtn, 1.0);
                        fadeTo.accept(mainMenuBtn,       1.0);
                    })).play();
                })).play();
            })).play();
        })).play();
    }

    /** Load an image directly from the working directory or classpath. */
    private javafx.scene.image.Image loadImageDirect(String filename) {
        try {
            File f = new File(filename);
            if (f.exists()) return new javafx.scene.image.Image(f.toURI().toString());
            InputStream is = getClass().getResourceAsStream(filename);
            if (is == null) is = getClass().getResourceAsStream("/" + filename);
            if (is != null) return new javafx.scene.image.Image(is);
        } catch (Exception e) { System.err.println("loadImageDirect failed: " + filename + " — " + e.getMessage()); }
        return null;
    }

    /** Create an ImageView with a fixed height, preserving ratio. */
    private ImageView makeIV(javafx.scene.image.Image img, double height) {
        if (img == null) return null;
        ImageView iv = new ImageView(img);
        iv.setFitHeight(height); iv.setPreserveRatio(true); iv.setSmooth(true);
        return iv;
    }

    // ══════════════════════════════════════════════════════════════
    //  UTILITY METHODS
    // ══════════════════════════════════════════════════════════════

    // ── Music ─────────────────────────────────────────────────────────────────
    // ── Monster Sounds ────────────────────────────────────────────────────────
    private void playMonsterSound(String monsterName) {
        playMonsterSound(monsterName, null);
    }

    private void playMonsterSound(String monsterName, Runnable onFinished) {
        try {
            String soundFile = null;
            if (monsterName.contains("Sullivan") || monsterName.contains("Sulley")) soundFile = "sulley.mp3";
            else if (monsterName.contains("Randall"))    soundFile = "randall.mp3";
            else if (monsterName.contains("Roz"))        soundFile = "roz.mp3";
            else if (monsterName.contains("Waternoose")) soundFile = "waternoose.mp3";
            else if (monsterName.contains("Mike"))       soundFile = "mike.mp3";
            else if (monsterName.contains("Celia"))      soundFile = "celia.mp3";
            else if (monsterName.contains("Fungus"))     soundFile = "fungus.mp3";
            else if (monsterName.contains("Yeti"))       soundFile = "yeti.mp3";

            if (soundFile == null) { if (onFinished != null) Platform.runLater(onFinished); return; }

            File f = new File(soundFile);
            String uri;
            if (f.exists()) {
                uri = f.toURI().toString();
            } else {
                java.net.URL res = getClass().getResource(soundFile);
                if (res == null) res = getClass().getResource("/" + soundFile);
                if (res == null) {
                    System.err.println("Warning: sound not found: " + soundFile);
                    if (onFinished != null) Platform.runLater(onFinished);
                    return;
                }
                uri = res.toExternalForm();
            }
            Media media = new Media(uri);
            MediaPlayer sfx = new MediaPlayer(media);
            sfx.setVolume(1.0);
            // Advance ONLY when the voice line fully finishes — no timeout
            final boolean[] advanced = {false};
            Runnable advance = () -> {
                if (!advanced[0]) {
                    advanced[0] = true;
                    try { sfx.stop(); sfx.dispose(); } catch (Exception ignored) {}
                    if (onFinished != null) Platform.runLater(onFinished);
                }
            };
            sfx.setOnEndOfMedia(advance::run);
            // Only skip forward if there is an actual error (not a stall or timeout)
            sfx.setOnError(() -> {
                System.err.println("Monster sound error: " + sfx.getError());
                advance.run();
            });
            sfx.play();
        } catch (Exception e) {
            System.err.println("Warning: could not play monster sound: " + e.getMessage());
            if (onFinished != null) Platform.runLater(onFinished);
        }
    }

    // ── Resolve a sound file to a URI string (checks working dir then classpath) ──
    private String resolveSoundUri(String filename) {
        File f = new File(filename);
        if (f.exists()) return f.toURI().toString();
        java.net.URL res = getClass().getResource(filename);
        if (res == null) res = getClass().getResource("/" + filename);
        return (res != null) ? res.toExternalForm() : null;
    }

    /** Start looping the random SFX (character-selection roulette). */
    private void startRandomSfx() {
        stopRandomSfx();
        try {
            String uri = resolveSoundUri(SFX_RANDOM);
            if (uri == null) return;
            MediaPlayer p = new MediaPlayer(new Media(uri));
            p.setCycleCount(MediaPlayer.INDEFINITE);
            p.setVolume(0.75);
            p.play();
            randomSfxPlayer = p;
        } catch (Exception e) {
            System.err.println("Warning: could not play random sfx: " + e.getMessage());
        }
    }

    /** Stop the looping random SFX (character chosen). */
    private void stopRandomSfx() {
        if (randomSfxPlayer != null) {
            randomSfxPlayer.stop();
            randomSfxPlayer.dispose();
            randomSfxPlayer = null;
        }
    }

    /** Play the dice rolling/falling sound once. */
    private void playDiceSfx() {
        stopBoardSfx(diceSfxPlayer);
        diceSfxPlayer = null;
        try {
            String uri = resolveSoundUri(SFX_DICE);
            if (uri == null) return;
            MediaPlayer p = new MediaPlayer(new Media(uri));
            p.setCycleCount(1);
            p.setVolume(0.9);
            p.play();
            diceSfxPlayer = p;
        } catch (Exception e) {
            System.err.println("Warning: could not play dice sfx: " + e.getMessage());
        }
    }

    /** Play a one-shot board SFX by filename, replacing any current board sfx. */
    private void playBoardSfx(String filename) {
        stopBoardSfx(boardSfxPlayer);
        boardSfxPlayer = null;
        try {
            String uri = resolveSoundUri(filename);
            if (uri == null) return;
            MediaPlayer p = new MediaPlayer(new Media(uri));
            p.setCycleCount(1);
            p.setVolume(0.85);
            p.play();
            boardSfxPlayer = p;
        } catch (Exception e) {
            System.err.println("Warning: could not play board sfx (" + filename + "): " + e.getMessage());
        }
    }

    /** Play a door sound on its own dedicated player so it is never cut short. */
    private void playDoorSfx(String filename) {
        stopBoardSfx(doorSfxPlayer);
        doorSfxPlayer = null;
        try {
            String uri = resolveSoundUri(filename);
            if (uri == null) { System.err.println("Door sfx not found: " + filename); return; }
            Media media = new Media(uri);
            MediaPlayer p = new MediaPlayer(media);
            p.setCycleCount(1);
            p.setVolume(1.0);
            // Play immediately — works if media is already prepared
            p.play();
            // Also set onReady in case media needs time to buffer
            p.setOnReady(() -> {
                if (p.getStatus() != MediaPlayer.Status.PLAYING) p.play();
            });
            p.setOnError(() -> System.err.println("Door sfx error: " + p.getError()));
            doorSfxPlayer = p;
        } catch (Exception e) {
            System.err.println("Warning: could not play door sfx (" + filename + "): " + e.getMessage());
        }
    }

    private void stopBoardSfx(MediaPlayer p) {
        if (p != null) { try { p.stop(); p.dispose(); } catch (Exception ignored) {} }
    }

    private void playBackgroundMusic() {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }
            File musicFile = new File(MUSIC_FILE);
            String musicUri;
            if (musicFile.exists()) {
                musicUri = musicFile.toURI().toString();
            } else {
                java.net.URL res = getClass().getResource(MUSIC_FILE);
                if (res == null) res = getClass().getResource("/" + MUSIC_FILE);
                if (res == null) {
                    System.err.println("Warning: Could not find music file: " + MUSIC_FILE);
                    return;
                }
                musicUri = res.toExternalForm();
            }
            Media media = new Media(musicUri);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // loop forever
            mediaPlayer.setVolume(0.7);
            mediaPlayer.play();
        } catch (Exception e) {
            System.err.println("Warning: Could not play music: " + e.getMessage());
        }
    }

    private ImageView getSafelyLoadedImage(String path) {
        try {
            Image img = null;
            File file = new File(path);
            if (file.exists()) {
                img = new Image(file.toURI().toString());
            } else {
                InputStream is = getClass().getResourceAsStream(path);
                if (is == null) is = getClass().getResourceAsStream("/" + path);
                if (is != null) img = new Image(is);
            }
            if (img != null) return new ImageView(img);
        } catch (Exception e) {
            System.err.println("Warning: Could not load image: " + path);
        }
        return null;
    }

    private Button createStyledButton(String text) {
        Button btn = new Button(text);
        btn.setPrefSize(260, 50); btn.setFont(Font.font("Arial", FontWeight.BOLD, 18)); btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: linear-gradient(#b5651d, #8b4513); -fx-background-radius: 8;" +
                     " -fx-border-color: #5c2c16; -fx-border-width: 2; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(#cd853f, #a0522d); -fx-background-radius: 8;" +
            " -fx-border-color: #5c2c16; -fx-border-width: 2; -fx-scale-x: 1.05; -fx-scale-y: 1.05;"));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(#b5651d, #8b4513); -fx-background-radius: 8;" +
            " -fx-border-color: #5c2c16; -fx-border-width: 2;"));
        return btn;
    }

    private Button createSmallBackButton(Runnable action) {
        Button backBtn = new Button("◀ BACK (Backspace)");
        backBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14)); backBtn.setTextFill(Color.WHITE);
        backBtn.setStyle("-fx-background-color: rgba(50,50,50,0.8); -fx-background-radius: 5; -fx-cursor: hand;");
        backBtn.setOnAction(e -> action.run());
        return backBtn;
    }
}
