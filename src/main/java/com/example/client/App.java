package com.example.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.example.shared.*;
import java.rmi.Naming;
import java.util.List;

public class App extends Application {
    private IServer server;
    private AppClient clientCallback;
    private String nickname;
    private Stage primaryStage;

    private VBox chatContainer = new VBox(15);
    private ScrollPane scrollPane = new ScrollPane(chatContainer);
    private TextField inputField = new TextField();
    private ComboBox<String> userList = new ComboBox<>();
    private Button vibeBtn = new Button("PASS VIBE CHECK");
    private VBox mainLayout = new VBox(15);

    private String btnStyle = "-fx-background-radius: 20; -fx-background-color: #FF69B4; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 10 20 10 20;";
    private String inputStyle = "-fx-background-radius: 15; -fx-border-radius: 15; -fx-border-color: #FFB6C1; -fx-padding: 10; -fx-background-color: white; -fx-font-size: 14px;";
    private String adminBtnStyle = "-fx-background-color: #8A2BE2; -fx-text-fill: white; -fx-background-radius: 10;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showLoginScreen();
    }

    private void showLoginScreen() {
        VBox loginLayout = new VBox(20);
        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setPadding(new Insets(40));
        loginLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF0F5, #FFB6C1);");

        Label logo = new Label("ploteczki");
        logo.setFont(Font.font("System", FontWeight.BOLD, 32));
        logo.setTextFill(Color.DEEPPINK);

        Label subTitle = new Label("w środy piszemy na różowo");
        subTitle.setStyle("-fx-text-fill: #C71585; -fx-font-style: italic;");

        TextField nickInput = new TextField();
        nickInput.setPromptText("nickname:");
        nickInput.setStyle(inputStyle);
        nickInput.setMaxWidth(300);

        Button loginBtn = new Button("SLAY & ENTER");
        loginBtn.setStyle(btnStyle + "-fx-font-size: 16px;");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        loginBtn.setOnAction(e -> {
            String nick = nickInput.getText().trim();
            if (nick.isEmpty()) {
                errorLabel.setText("nickname nie może być pusty, kochana!");
            } else {
                tryConnect(nick);
            }
        });

        nickInput.setOnAction(e -> loginBtn.fire());
        loginLayout.getChildren().addAll(logo, subTitle, nickInput, loginBtn, errorLabel);

        Scene loginScene = new Scene(loginLayout, 500, 700);
        primaryStage.setScene(loginScene);
        primaryStage.setTitle("ploteczki");
        primaryStage.show();
    }

    private void tryConnect(String nick) {
        try {
            server = (IServer) Naming.lookup("rmi://localhost/GossipServer");
            this.nickname = nick;
            clientCallback = new AppClient(nickname);
            server.register(clientCallback);

            showMainChat();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "serwer nie odpowiada");
            alert.showAndWait();
        }
    }

    private void showMainChat() {
        chatContainer.setPadding(new Insets(15));
        chatContainer.setStyle("-fx-background-color: transparent;");

        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(450);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-viewport-background: transparent; -fx-padding: 0;");

        VBox chatWrapper = new VBox(scrollPane);
        chatWrapper.setStyle(
                "-fx-background-color: #FFF5F8; " +
                        "-fx-background-radius: 25; " +
                        "-fx-border-radius: 25; " +
                        "-fx-border-color: #FFB6C1; " +
                        "-fx-border-width: 2;"
        );

        chatContainer.heightProperty().addListener((obs, oldVal, newVal) -> scrollPane.setVvalue(1.0));

        inputField.setPromptText("napisz coś tutaj...");
        inputField.setStyle(inputStyle);

        Button sendBtn = new Button("send");
        sendBtn.setStyle(btnStyle);
        sendBtn.setOnAction(e -> sendMessage(false));
        inputField.setOnAction(e -> sendMessage(false));

        Button secretBtn = new Button("sekret");
        secretBtn.setStyle(btnStyle.replace("#FF69B4", "#9370DB"));
        secretBtn.setOnAction(e -> sendMessage(true));

        Button mcBtn = new Button("MAIN CHARACTER MODE");
        mcBtn.setStyle(btnStyle.replace("#FF69B4", "#FF1493") + "-fx-font-size: 14px;");
        mcBtn.setMaxWidth(Double.MAX_VALUE);
        mcBtn.setOnAction(e -> { try { server.activateMainCharacter(nickname); } catch(Exception ex){} });

        userList.setStyle("-fx-background-radius: 15;");
        userList.setPromptText("Target");

        Button glitterBtn = new Button("GLITTER BOMB!");
        glitterBtn.setStyle(btnStyle.replace("#FF69B4", "linear-gradient(to right, #FF69B4, #00CED1)"));
        glitterBtn.setOnAction(e -> {
            try {
                String target = userList.getValue();
                if(target != null) server.sendGlitterBomb(target);
            } catch(Exception ex){}
        });

        vibeBtn.setVisible(false);
        vibeBtn.setStyle("-fx-background-color: #32CD32; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 18px; -fx-font-weight: bold;");
        vibeBtn.setMaxWidth(Double.MAX_VALUE);
        vibeBtn.setOnAction(e -> {
            try { server.respondVibeCheck(nickname); vibeBtn.setVisible(false); } catch(Exception ex){}
        });

        VBox adminContent = new VBox(8,
                createAdminBtn("toggle gen-z", a -> { try { server.setGenZTranslator(true); } catch(Exception ex){} }),
                createAdminBtn("toggle retrogradacja merkurego", a -> { try { server.setMercuryRetrograde(true); } catch(Exception ex){} }),
                createAdminBtn("start vibe check", a -> { try { server.startVibeCheck(); } catch(Exception ex){} }),
                createAdminBtn("kick", a -> { try { server.sendPinkSlip(userList.getValue()); } catch(Exception ex){} })
        );
        adminContent.setPadding(new Insets(10));
        TitledPane adminPanel = new TitledPane("GODMODE", adminContent);
        adminPanel.setExpanded(false);

        HBox inputRow = new HBox(10, inputField, sendBtn, secretBtn);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        HBox targetRow = new HBox(10, new Label("cel:"), userList, glitterBtn);
        targetRow.setAlignment(Pos.CENTER_LEFT);

        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF0F5, #FFB6C1);");
        mainLayout.getChildren().addAll(
                new Label("plotki") {{ setFont(Font.font("System", FontWeight.BOLD, 24)); setTextFill(Color.DEEPPINK); }},
                chatWrapper, inputRow, targetRow, mcBtn, vibeBtn, adminPanel
        );

        clientCallback.setOnMessageReceived(msg -> Platform.runLater(() -> addMessageBubble(msg)));
        clientCallback.setOnGlitterBomb(() -> Platform.runLater(() -> handleGlitterBomb()));
        clientCallback.setOnVibeCheck(() -> Platform.runLater(() -> {
            vibeBtn.setVisible(true);
            addSystemMessage("VIBE CHECK!!!");
        }));
        clientCallback.setOnForceLogout(reason -> Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.WARNING, reason);
            a.showAndWait();
            System.exit(0);
        }));

        Scene mainScene = new Scene(mainLayout, 550, 800);
        primaryStage.setScene(mainScene);
        primaryStage.setTitle("ploteczki - " + nickname);

        primaryStage.setOnCloseRequest(e -> {
            try { server.unregister(nickname); } catch(Exception ex){}
            System.exit(0);
        });

        new Thread(() -> {
            while(true) {
                Platform.runLater(this::refreshUserList);
                try { Thread.sleep(5000); } catch(Exception e){}
            }
        }).start();
    }

    private void addMessageBubble(Message msg) {
        VBox bubbleWrapper = new VBox(4);
        Label nameLabel = new Label(msg.sender());
        nameLabel.setFont(Font.font("Arial", FontWeight.BLACK, 14));

        if (msg.sender().equals(nickname)) {
            nameLabel.setStyle("-fx-text-fill: #C71585;");
            bubbleWrapper.setAlignment(Pos.CENTER_RIGHT);
        } else {
            nameLabel.setStyle("-fx-text-fill: #000000;");
            bubbleWrapper.setAlignment(Pos.CENTER_LEFT);
        }

        Label contentLabel = new Label(msg.content());
        contentLabel.setWrapText(true);
        contentLabel.setMaxWidth(350);
        contentLabel.setPadding(new Insets(10, 15, 10, 15));

        String style = "-fx-background-radius: 18; -fx-font-size: 14px; ";
        if (msg.isMainCharacter()) {
            style += "-fx-background-color: #000000; " +
                    "-fx-text-fill: #FF69B4; " +
                    "-fx-font-weight: bold; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(255,20,147,0.9), 15, 0, 0, 0);";
        } else if (msg.isSecret()) {
            style += "-fx-background-color: #9370DB; -fx-text-fill: white; -fx-font-style: italic;";
        } else if (msg.sender().contains("SYSTEM")) {
            style += "-fx-background-color: #333333; -fx-text-fill: white;";
        } else {
            style += "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: #FFB6C1; -fx-border-radius: 18;";
        }

        contentLabel.setStyle(style);
        bubbleWrapper.getChildren().addAll(nameLabel, contentLabel);

        HBox alignmentRow = new HBox(bubbleWrapper);
        alignmentRow.setAlignment(msg.sender().equals(nickname) ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        chatContainer.getChildren().add(alignmentRow);
    }

    private void handleGlitterBomb() {
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom right, #FF69B4, #00CED1, #FFFF00);");
        addSystemMessage("YOU GOT GLITTER BOMBED!");
        new Thread(() -> {
            try { Thread.sleep(3000); } catch(Exception e){}
            Platform.runLater(() -> mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF0F5, #FFB6C1);"));
        }).start();
    }

    private void addSystemMessage(String text) {
        Label sysLabel = new Label(text);
        sysLabel.setStyle("-fx-text-fill: #555555; -fx-font-weight: bold; -fx-padding: 10;");
        VBox center = new VBox(sysLabel);
        center.setAlignment(Pos.CENTER);
        chatContainer.getChildren().add(center);
    }

    private Button createAdminBtn(String text, javafx.event.EventHandler<javafx.event.ActionEvent> a) {
        Button b = new Button(text);
        b.setStyle(adminBtnStyle);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(a);
        return b;
    }

    private void sendMessage(boolean secret) {
        try {
            if(inputField.getText().isEmpty()) return;
            if(secret) server.sendSecret(nickname, inputField.getText());
            else server.broadcastGossip(nickname, inputField.getText());
            inputField.clear();
        } catch(Exception e) {}
    }

    private void refreshUserList() {
        try {
            List<String> users = server.getActiveUsers();
            users.remove(nickname);
            userList.setItems(FXCollections.observableArrayList(users));
        } catch(Exception e) {}
    }

    public static void main(String[] args) { launch(args); }
}