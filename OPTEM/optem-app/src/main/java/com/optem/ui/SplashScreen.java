package com.optem.ui;

import java.util.prefs.Preferences;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration; 

public class SplashScreen {

    public interface OnLoadingComplete { void run(); }

    public void show(Stage stage, OnLoadingComplete callback) {
        
        Preferences prefs = Preferences.userNodeForPackage(DashboardView.class);
        String lastActive = prefs.get("LAST_ACTIVE_ACCOUNT", "");
        boolean isDark = prefs.getBoolean("PREF_DARK_MODE_" + lastActive, false);

        // Variables de color dinámico según el modo oscuro
        String bgRoot = isDark ? "#121212" : "white";
        String textTitle = isDark ? "#f8f9fa" : "#1B263B";
        String textSlogan = isDark ? "#A0A0A0" : "#52796F"; 
        String textStatus = isDark ? "#84A98C" : "#2D463E"; 

        AnchorPane root = new AnchorPane();
        root.setPrefSize(900, 600);
        // Se aplica el color de fondo dinámico
        root.setStyle("-fx-background-color: " + bgRoot + "; -fx-background-radius: 20;");

        //  CÍRCULOS DE FONDO (Intactos)
        addAnimatedCircle(root, 150, "#B38E5D", 0.6, -100, 50, 150, 100, 10); 
        addAnimatedCircle(root, 100, "#2D463E", 0.8, 400, -50, 450, 20, 12);  
        addAnimatedCircle(root, 130, "#84A98C", 0.7, 750, 450, 800, 400, 8);  
        addAnimatedCircle(root, 110, "#52796F", 0.6, 50, 500, 120, 450, 9);   
        addAnimatedCircle(root, 90, "#354F52", 0.9, 800, 100, 750, 50, 15);  

        // CONTENEDOR PRINCIPAL 
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPrefSize(900, 600);
        content.setStyle("-fx-background-color: transparent;");

        // Logos 
        HBox logos = new HBox(40); 
        logos.setAlignment(Pos.CENTER);
        try {
            ImageView logoUaem = new ImageView(new Image(getClass().getResourceAsStream("/images/uaem_escudo.png")));
            logoUaem.setFitWidth(100); 
            logoUaem.setPreserveRatio(true);
            
            ImageView logoOptem = new ImageView(new Image(getClass().getResourceAsStream("/images/logo_optem.png")));
            logoOptem.setFitWidth(200); 
            logoOptem.setPreserveRatio(true);
            
            logos.getChildren().addAll(logoUaem, logoOptem);
        } catch (Exception e) { System.out.println("Error al cargar logos en resources/images/"); }

        Label lblOptem = new Label("OPTEM");
        // Se aplica el color de texto dinámico para el título
        lblOptem.setStyle("-fx-font-size: 55; -fx-font-weight: bold; -fx-text-fill: " + textTitle + ";");

        Label lblSlogan = new Label("Agenda Virtual Inteligente · UAEMéx");
        // Se aplica el color de texto dinámico para el eslogan
        lblSlogan.setStyle("-fx-font-size: 16; -fx-text-fill: " + textSlogan + ";");

        // SPINNER DE CARGA
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(60, 60);
        // Se aplica el color dinámico al spinner
        pi.setStyle("-fx-progress-color: " + textStatus + ";");

        Label lblStatus = new Label("Iniciando...");
        // Se aplica el color de texto dinámico para el status
        lblStatus.setStyle("-fx-font-size: 13; -fx-text-fill: " + textStatus + "; -fx-font-weight: bold;");

        content.getChildren().addAll(logos, lblOptem, lblSlogan, pi, lblStatus);
        root.getChildren().add(content);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.show();

        Thread loadingThread = new Thread(() -> {
            try {
                Thread.sleep(2000); 
                Platform.runLater(() -> {
                    stage.close();
                    callback.run();
                });
            } catch (Exception e) { e.printStackTrace(); }
        });
        loadingThread.setDaemon(true);
        loadingThread.start();
    }

    private void addAnimatedCircle(AnchorPane root, double radius, String color, double opacity, double x, double y, double tx, double ty, int duration) {
        Circle c = new Circle(radius, Color.web(color, opacity));
        c.setLayoutX(x);
        c.setLayoutY(y);
        root.getChildren().add(c);

        TranslateTransition tt = new TranslateTransition(Duration.seconds(duration), c);
        tt.setToX(tx - x);
        tt.setToY(ty - y);
        tt.setAutoReverse(true);
        tt.setCycleCount(TranslateTransition.INDEFINITE);
        tt.play();
    }
}