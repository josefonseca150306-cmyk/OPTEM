package com.optem.ui;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;

import com.optem.logic.ActividadManager;
import com.optem.models.Actividad;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class DashboardView {

    private boolean isSidebarExpanded = true;
    private static final double EXPANDED_WIDTH = 260;
    private static final double COLLAPSED_WIDTH = 75;
    
    private final Preferences prefs = Preferences.userNodeForPackage(DashboardView.class);
    private Label lblCurrentBook;
    private Button btnResumeBook;
    private Timeline mediaTrackerTimeline;
    private ProgressBar xpBar; 

    private boolean isChatOpen = false;
    private VBox chatWindow;
    private Button btnChatToggle;
    private TextArea txtChatHistory; 
    private double dragStartX = 0;
    private double dragStartY = 0;

    private Circle userPic;
    private Label lblName;
    private String nombreEstudianteActivo;
    private String correoActualGlobal;
    
    private List<Animation> hexAnimations = new ArrayList<>();
    private ImageView ivEscudoGlobal;
    private Button btnToggle; 

    // Botones globales
    private Button btnInicio;
    private Button btnAgenda;
    private Button btnActividades;
    private Button btnPomodoro;
    private Button btnLogros;
    private Button btnReinscripcion;
    private Button btnAjustes;
    
    private BorderPane root;
    private ScrollPane scroll;

    private TableView<Actividad> tableActivities;

    // Componentes de Voz
    private VBox voiceOverlay;
    private Label lblVoiceStatus;
    private TextField txtVoiceMock;
    private PauseTransition voiceExecutionTimer;
    private List<ScaleTransition> voiceWaves = new ArrayList<>();

    public void show(Stage stage, String correoUsuario, String fileKey) {
        ActividadManager.getInstance().setUsuarioActual(correoUsuario);
        prefs.put("LAST_ACTIVE_ACCOUNT", correoUsuario);
        this.correoActualGlobal = correoUsuario;

        String listaCuentas = prefs.get("ACCOUNTS_LIST", "");
        if (!listaCuentas.contains(correoUsuario)) {
            if (listaCuentas.isEmpty()) {
                listaCuentas = correoUsuario;
            } else {
                listaCuentas = listaCuentas + "," + correoUsuario;
            }
            prefs.put("ACCOUNTS_LIST", listaCuentas);
        }

        this.nombreEstudianteActivo = prefs.get("NAME_" + correoUsuario, "Alumno UAEMéx");

        String colorFuerte = prefs.get("PREF_ACCENT_COLOR_" + correoUsuario, "#3D5A4D");
        String colorClaro = prefs.get("PREF_ACCENT_LIGHT_" + correoUsuario, "#E9EDC9");
        boolean animacionesActivas = prefs.getBoolean("PREF_ANIMATIONS_" + correoUsuario, true);
        String sizePref = prefs.get("PREF_FONT_SIZE_" + correoUsuario, "Normal");
        
        String fontBase = "14";
        if (sizePref.equals("Pequeño")) {
            fontBase = "12";
        } else if (sizePref.equals("Grande")) {
            fontBase = "16";
        }
        
        StackPane mainRoot = new StackPane();
        root = new BorderPane();
        root.setStyle("-fx-background-color: -color-bg-base; -fx-font-size: " + fontBase + "px;");

        // --- 1. SIDEBAR RETRÁCTIL ---
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(EXPANDED_WIDTH);
        sidebar.setMinWidth(COLLAPSED_WIDTH);
        sidebar.setMaxWidth(EXPANDED_WIDTH);
        sidebar.setPadding(new Insets(15, 20, 15, 20));
        sidebar.setStyle("-fx-background-color: -color-bg-panel; -fx-border-color: -color-border; -fx-border-width: 0 1 0 0;");

        btnToggle = new Button("≡");
        btnToggle.setStyle("-fx-background-color: transparent; -fx-font-size: 26; -fx-font-weight: bold; -fx-cursor: hand; -fx-text-fill: -color-text-muted; -fx-padding: 0 0 10 5;");
        btnToggle.setAlignment(Pos.CENTER_LEFT);
        applyAccessibility(btnToggle, "Botón de Menú lateral");

        VBox userBox = new VBox(10);
        userBox.setAlignment(Pos.CENTER);
        userBox.setPadding(new Insets(10, 0, 20, 0));
        
        userPic = new Circle(35);
        userPic.setFill(Color.web(colorFuerte));
        userPic.setStyle("-fx-cursor: hand;");
        
        String savedPhotoPath = prefs.get("USER_PHOTO_PATH_" + correoUsuario, "");
        if (!savedPhotoPath.isEmpty()) {
            File photoFile = new File(savedPhotoPath);
            if (photoFile.exists()) {
                try { 
                    Image rawImg = new Image(photoFile.toURI().toString());
                    userPic.setFill(new ImagePattern(getSquareImage(rawImg))); 
                } catch (Exception ex) {}
            }
        }

        lblName = new Label(nombreEstudianteActivo);
        lblName.setStyle("-fx-font-weight: bold; -fx-font-size: 15; -fx-text-fill: -color-text-main;");
        userBox.getChildren().addAll(userPic, lblName);
        applyAccessibility(userPic, "Opciones de Perfil");

        ContextMenu profileMenu = new ContextMenu();
        profileMenu.getStyleClass().add("menu-dominio-oro"); 

        MenuItem mnuCambiarFoto = new MenuItem("📷  Cambiar foto de perfil");
        MenuItem mnuCambiarCuenta = new MenuItem("🔄  Cambiar de usuario");
        MenuItem mnuCerrarSesion = new MenuItem("🚪  Cerrar sesión");
        
        profileMenu.getItems().addAll(mnuCambiarFoto, mnuCambiarCuenta, mnuCerrarSesion);

        mnuCambiarFoto.setOnAction(e -> {
            if (btnAjustes != null) {
                btnAjustes.fire(); 
            }
        });
        
        mnuCambiarCuenta.setOnAction(e -> {
            mostrarVentanaMultiCuentas(stage, correoUsuario, fileKey, colorFuerte, colorClaro);
        });
        
        mnuCerrarSesion.setOnAction(e -> { 
            try { 
                if (mediaTrackerTimeline != null) {
                    mediaTrackerTimeline.stop();
                }
                prefs.put("LAST_ACTIVE_ACCOUNT", "");
                LoginView loginView = new LoginView();
                loginView.show(stage); 
            } catch (Exception ex) {} 
        });

        userPic.setOnMouseClicked(evt -> {
            profileMenu.show(userPic, evt.getScreenX(), evt.getScreenY());
        });

        // --- 3. BOTONES DEL MENÚ ---
        VBox menuButtonsBox = new VBox(12);

        Runnable themeUpdater = () -> { 
            show(stage, correoUsuario, fileKey); 
        };

        btnInicio = createMenuButton("🏠", "Inicio", true, colorFuerte, colorClaro);
        btnInicio.setOnAction(e -> {
            if (tableActivities != null) {
                // CORRECCIÓN 1: Se agrega LocalDate.now()
                int totalItems = ActividadManager.getInstance().getActividadesDelDia(LocalDate.now()).size(); 
                double fixedHeight = (Math.max(totalItems, 1) * 45) + 55; 
                tableActivities.setPrefHeight(fixedHeight); 
                tableActivities.setMinHeight(fixedHeight); 
                tableActivities.setMaxHeight(fixedHeight);
            }
            if (xpBar != null) {
                xpBar.setProgress(ActividadManager.getInstance().calcularProgresoDelDia());
            }
            root.setCenter(scroll); 
            actualizarSeleccionMenu(btnInicio);
            speak("Pantalla de Inicio abierta");
        });

        btnAgenda = createMenuButton("📅", "Mi Agenda", false, colorFuerte, colorClaro);
        btnAgenda.setOnAction(e -> {
            abrirAgenda();
            actualizarSeleccionMenu(btnAgenda);
        });

        btnActividades = createMenuButton("🎯", "Actividades", false, colorFuerte, colorClaro);
        btnActividades.setOnAction(e -> {
            cargarVistaActividades();
            actualizarSeleccionMenu(btnActividades);
        });

        btnPomodoro = createMenuButton("⏱", "Pomodoro", false, colorFuerte, colorClaro);
        btnPomodoro.setOnAction(e -> {
            cargarVistaPomodoro(); 
            actualizarSeleccionMenu(btnPomodoro);
        });

        btnLogros = createMenuButton("🏆", "Logros", false, colorFuerte, colorClaro);
        btnLogros.setOnAction(e -> {
            cargarVistaLogros();
            actualizarSeleccionMenu(btnLogros);
        });

        btnReinscripcion = createMenuButton("📑", "Reinscripción", false, colorFuerte, colorClaro);
        btnReinscripcion.setOnAction(e -> {
            cargarVistaReinscripcion();
            actualizarSeleccionMenu(btnReinscripcion);
        });

        btnAjustes = createMenuButton("⚙", "Ajustes", false, colorFuerte, colorClaro);
        btnAjustes.setOnAction(e -> {
            AjustesView vistaAjustes = new AjustesView(themeUpdater, correoUsuario); 
            root.setCenter(vistaAjustes.getView());
            actualizarSeleccionMenu(btnAjustes);
            speak("Sección de Ajustes abierta");
        });

        menuButtonsBox.getChildren().addAll(btnInicio, btnAgenda, btnActividades, btnPomodoro, btnLogros, btnReinscripcion, btnAjustes);
        sidebar.getChildren().addAll(btnToggle, userBox, menuButtonsBox);

        btnToggle.setOnAction(e -> {
            isSidebarExpanded = !isSidebarExpanded;
            double targetWidth = isSidebarExpanded ? EXPANDED_WIDTH : COLLAPSED_WIDTH;
            
            sidebar.setCache(true); 
            sidebar.setCacheHint(CacheHint.SPEED);
            if (root.getCenter() != null) { 
                root.getCenter().setCache(true); 
                root.getCenter().setCacheHint(CacheHint.SPEED); 
            }

            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(sidebar.prefWidthProperty(), sidebar.getWidth()), 
                    new KeyValue(userPic.radiusProperty(), userPic.getRadius())
                ),
                new KeyFrame(Duration.millis(200), 
                    new KeyValue(sidebar.prefWidthProperty(), targetWidth), 
                    new KeyValue(userPic.radiusProperty(), isSidebarExpanded ? 35 : 22)
                )
            );
            
            timeline.setOnFinished(evt -> {
                if (!isSidebarExpanded) { 
                    sidebar.setPadding(new Insets(15, 10, 15, 10)); 
                    userBox.getChildren().remove(lblName); 
                    toggleButtonTexts(false, btnInicio, btnAgenda, btnActividades, btnPomodoro, btnLogros, btnReinscripcion, btnAjustes); 
                } else { 
                    sidebar.setPadding(new Insets(15, 20, 15, 20)); 
                    if (!userBox.getChildren().contains(lblName)) {
                        userBox.getChildren().add(lblName); 
                    }
                    toggleButtonTexts(true, btnInicio, btnAgenda, btnActividades, btnPomodoro, btnLogros, btnReinscripcion, btnAjustes); 
                }
                sidebar.setCache(false);
                if (root.getCenter() != null) {
                    root.getCenter().setCache(false);
                }
            });
            timeline.play();
            speak("Menú lateral " + (isSidebarExpanded ? "desplegado" : "contraído"));
        });

        // --- 2. ÁREA DE CONTENIDO PRINCIPAL ---
        VBox mainContent = new VBox(25);
        mainContent.setPadding(new Insets(30, 35, 30, 35));
        scroll = new ScrollPane(mainContent);
        scroll.setFitToWidth(true);

        // --- BANNER HEXÁGONOS ---
        StackPane bannerContainer = new StackPane(); 
        bannerContainer.setPrefHeight(170); 
        bannerContainer.setMinHeight(170);
        
        Pane bannerBackground = new Pane(); 
        bannerBackground.setStyle("-fx-background-color: linear-gradient(to right, " + colorFuerte + ", derive(" + colorFuerte + ", -20%)); -fx-background-radius: 30;");
        
        Pane hexagonBackgroundPane = new Pane(); 
        hexagonBackgroundPane.setMouseTransparent(true);
        
        double hexRadius = 22; 
        double hSpacing = hexRadius * Math.sqrt(3); 
        double vSpacing = hexRadius * 1.5; 
        double baseCalculatedWidth = 1150; 

        Platform.runLater(() -> {
            for (double y = -hexRadius; y < 170 + hexRadius; y += vSpacing) {
                boolean rowOffset = ((int)(y / vSpacing) % 2 == 0);
                for (double x = -hexRadius; x < baseCalculatedWidth + hexRadius; x += hSpacing) {
                    double finalX = x + (rowOffset ? hSpacing / 2 : 0); 
                    double factorOpacidad = 1.0 - (finalX / baseCalculatedWidth);
                    double calculatedOpacity = 0.01 + (Math.max(0, Math.min(1, factorOpacidad)) * 0.12);
                    
                    HexagonPolygon hex = new HexagonPolygon(hexRadius, calculatedOpacity); 
                    hex.setLayoutX(finalX); 
                    hex.setLayoutY(y);
                    hexagonBackgroundPane.getChildren().add(hex);
                    
                    RotateTransition rt = new RotateTransition(Duration.seconds(14 + (Math.random() * 8)), hex); 
                    rt.setByAngle(360); 
                    rt.setInterpolator(Interpolator.LINEAR); 
                    rt.setCycleCount(Animation.INDEFINITE); 
                    
                    hexAnimations.add(rt); 
                    if (animacionesActivas) {
                        rt.play();
                    }
                }
            }
        });
        
        Rectangle bannerClip = new Rectangle(); 
        bannerClip.setArcWidth(60); 
        bannerClip.setArcHeight(60);
        bannerContainer.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> { 
            bannerClip.setWidth(newVal.getWidth()); 
            bannerClip.setHeight(newVal.getHeight()); 
        });
        
        bannerContainer.setClip(bannerClip); 
        bannerBackground.getChildren().add(hexagonBackgroundPane);
        
        HBox topBannerContent = new HBox(); topBannerContent.setPadding(new Insets(20, 40, 20, 40)); topBannerContent.setAlignment(Pos.CENTER_LEFT);
        VBox greetBox = new VBox(12); greetBox.setAlignment(Pos.CENTER_LEFT);
        
        Label lblGreet = new Label(getDynamicGreetingText()); lblGreet.setStyle("-fx-text-fill: white; -fx-font-size: 34; -fx-font-weight: bold;");
        applyAccessibility(lblGreet, "Mensaje de bienvenida: " + lblGreet.getText());
        
        xpBar = new ProgressBar(ActividadManager.getInstance().calcularProgresoDelDia()); 
        xpBar.setPrefWidth(300); xpBar.setPrefHeight(10);
        xpBar.setStyle("-fx-accent: " + colorClaro + "; -fx-control-inner-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        applyAccessibility(xpBar, "Barra de progreso de experiencia");
        
        greetBox.getChildren().addAll(lblGreet, xpBar);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        
        VBox clockContainer = new VBox(-10); clockContainer.setAlignment(Pos.CENTER_RIGHT);
        Label lblClock = new Label(); lblClock.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.9); -fx-font-size: 90; -fx-font-weight: 100; -fx-font-family: 'Segoe UI Light', 'Helvetica Neue', 'Arial'; -fx-letter-spacing: -3;");
        Label lblDateGlass = new Label(); lblDateGlass.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7); -fx-font-size: 16; -fx-font-weight: 300; -fx-font-family: 'Segoe UI Light'; -fx-text-transform: uppercase; -fx-letter-spacing: 2;");
        applyAccessibility(lblClock, "Reloj del sistema");
        
        InnerShadow innerGlow = new InnerShadow(2, 1, 1, Color.rgb(255, 255, 255, 0.4)); 
        DropShadow glassShadow = new DropShadow(15, 0, 6, Color.rgb(0, 0, 0, 0.25)); glassShadow.setInput(innerGlow);
        lblClock.setEffect(glassShadow); lblDateGlass.setEffect(glassShadow);
        initClock(lblClock, lblDateGlass); 
        
        clockContainer.getChildren().addAll(lblClock, lblDateGlass); 
        topBannerContent.getChildren().addAll(greetBox, spacer, clockContainer); 
        bannerContainer.getChildren().addAll(bannerBackground, topBannerContent);

        // --- 3. GALLERY VIEW ---
        GridPane galleryGrid = new GridPane(); galleryGrid.setHgap(25); galleryGrid.setVgap(25); galleryGrid.setAlignment(Pos.CENTER);
        galleryGrid.add(createSectionCard("Notas", "Tus apuntes", "/images/card_notes.jpg", -50), 0, 0); 
        VBox cardAgenda = createSectionCard("Agenda", "Horario semanal", "/images/card_agenda.jpg", -140);
        cardAgenda.setOnMouseClicked(e -> abrirAgenda());
        galleryGrid.add(cardAgenda, 1, 0);
        galleryGrid.add(createSectionCard("Tareas", "Lista de pendientes", "/images/card_tasks.jpg", -90), 2, 0);
        galleryGrid.add(createSectionCard("Pomodoro", "Concentración", "/images/card_pomodoro.jpg", 0), 0, 1); 
        galleryGrid.add(createSectionCard("Logros", "XP y rachas", "/images/card_achievements.jpg", -100), 1, 1); 
        galleryGrid.add(createSectionCard("Recursos", "Material de apoyo", "/images/card_resources.jpg", -60), 2, 1);

        // --- 4. MONITOR DE SISTEMA ---
        VBox currentlyPane = new VBox(15); currentlyPane.setPadding(new Insets(25)); currentlyPane.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 25; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.04), 10, 0, 0, 4);");
        Label lblCurrentlyTitle = new Label("En este momento..."); lblCurrentlyTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: " + colorFuerte + "; -fx-font-family: 'Segoe UI';");
        applyAccessibility(lblCurrentlyTitle, "Sección En este momento");

        GridPane currentlyGrid = new GridPane(); currentlyGrid.setHgap(40); currentlyGrid.setVgap(18);
        Label lblMusicHead = new Label("🎵 Escuchando:"); lblMusicHead.setStyle("-fx-font-size: 14; -fx-text-fill: -color-text-muted;");
        Label lblMusicTrack = new Label("Detectando reproductor activo..."); lblMusicTrack.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: -color-text-main;");
        startSystemMediaTracker(lblMusicTrack); 
        currentlyGrid.add(lblMusicHead, 0, 0); currentlyGrid.add(lblMusicTrack, 1, 0);

        Label lblReadingHead = new Label("📖 Leyendo:"); lblReadingHead.setStyle("-fx-font-size: 14; -fx-text-fill: -color-text-muted;");
        lblCurrentBook = new Label("Seleccionar documento de estudio..."); lblCurrentBook.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + colorFuerte + "; -fx-underline: true; -fx-cursor: hand;");
        applyAccessibility(lblCurrentBook, "Seleccionar documento PDF");

        btnResumeBook = new Button("Continuar leyendo"); btnResumeBook.setStyle("-fx-background-color: " + colorClaro + "; -fx-text-fill: " + colorFuerte + "; -fx-background-radius: 10; -fx-font-size: 12; -fx-font-weight: bold; -fx-cursor: hand;"); btnResumeBook.setVisible(false);
        applyAccessibility(btnResumeBook, "Continuar leyendo documento");

        String lastBookPath = prefs.get("LAST_BOOK_PATH", "");
        if (!lastBookPath.isEmpty()) {
            File lastBookFile = new File(lastBookPath);
            if (lastBookFile.exists()) {
                lblCurrentBook.setText(lastBookFile.getName() + " (Pág. " + prefs.getInt("LAST_BOOK_PAGE", 1) + ")"); 
                lblCurrentBook.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: -color-text-main; -fx-underline: false;"); 
                btnResumeBook.setVisible(true);
            }
        }

        lblCurrentBook.setOnMouseClicked(e -> {
            FileChooser fileChooser = new FileChooser(); fileChooser.setTitle("Seleccionar documento (PDF)"); fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos PDF", "*.pdf"));
            File selectedFile = fileChooser.showOpenDialog(stage);
            if (selectedFile != null) { 
                prefs.put("LAST_BOOK_PATH", selectedFile.getAbsolutePath()); prefs.putInt("LAST_BOOK_PAGE", 1); lblCurrentBook.setText(selectedFile.getName() + " (Pág. 1)"); lblCurrentBook.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: -color-text-main; -fx-underline: false;"); btnResumeBook.setVisible(true); openSystemFileAsync(selectedFile); 
            }
        });

        btnResumeBook.setOnAction(e -> { 
            String path = prefs.get("LAST_BOOK_PATH", ""); 
            if (!path.isEmpty()) {
                File savedFile = new File(path);
                if (savedFile.exists()) { 
                    openSystemFileAsync(savedFile); int currentPage = prefs.getInt("LAST_BOOK_PAGE", 1) + 1; prefs.putInt("LAST_BOOK_PAGE", currentPage); lblCurrentBook.setText(savedFile.getName() + " (Pág. " + currentPage + ")"); 
                }
            } 
        });

        HBox readingBox = new HBox(15, lblCurrentBook, btnResumeBook); readingBox.setAlignment(Pos.CENTER_LEFT); 
        currentlyGrid.add(lblReadingHead, 0, 1); currentlyGrid.add(readingBox, 1, 1);

        Label lblWorkingHead = new Label("💻 Trabajando en:"); lblWorkingHead.setStyle("-fx-font-size: 14; -fx-text-fill: -color-text-muted;");
        Label lblTaskLink = new Label("Proyecto de compilador JODA - Sprint 2"); lblTaskLink.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: " + colorFuerte + "; -fx-underline: true;"); 
        applyAccessibility(lblTaskLink, "Proyecto actual en curso");
        currentlyGrid.add(lblWorkingHead, 0, 2); currentlyGrid.add(lblTaskLink, 1, 2); 
        currentlyPane.getChildren().addAll(lblCurrentlyTitle, currentlyGrid);

        // --- 5. SECCIÓN TABLA DE ACTIVIDADES DE HOY ---
        VBox agendaPane = new VBox(15); agendaPane.setPadding(new Insets(25)); agendaPane.setStyle("-fx-background-color: -color-bg-panel-trans; -fx-background-radius: 30; -fx-border-color: -color-border; -fx-border-width: 1.5; -fx-border-radius: 30; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 15, 0, 0, 5);");
        Label lblAgendaTitle = new Label("📋 Vista rápida de actividades de hoy"); lblAgendaTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: " + colorFuerte + ";"); 
        applyAccessibility(lblAgendaTitle, "Tabla de actividades del día");

        tableActivities = new TableView<>(); 
        tableActivities.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); 
        tableActivities.setFixedCellSize(45); 
        
        // CORRECCIÓN 2: Se agrega LocalDate.now()
        int totalItems = ActividadManager.getInstance().getActividadesDelDia(LocalDate.now()).size(); 
        double fixedHeight = (Math.max(totalItems, 1) * 45) + 55; 
        
        tableActivities.setPrefHeight(fixedHeight); 
        tableActivities.setMinHeight(fixedHeight); 
        tableActivities.setMaxHeight(fixedHeight); 
        tableActivities.setStyle("-fx-background-color: transparent;");

        tableActivities.setRowFactory(tv -> {
            TableRow<Actividad> row = new TableRow<>();
            row.setOnDragDetected(event -> { 
                if (!row.isEmpty()) { 
                    Actividad actividad = row.getItem(); 
                    Dragboard db = row.startDragAndDrop(TransferMode.COPY); 
                    ClipboardContent content = new ClipboardContent(); 
                    content.putString("ACT|" + actividad.getNombre() + "|" + actividad.getTipo() + "|" + actividad.getDescripcion() + "|" + actividad.getHoraVencimiento() + "|" + actividad.getFecha().toString()); 
                    db.setContent(content); 
                    event.consume(); 
                } 
            });
            return row;
        });

        TableColumn<Actividad, String> colNombre = new TableColumn<>("actividad"); colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre")); colNombre.setStyle("-fx-font-size: 14; -fx-font-weight: 500; -fx-alignment: CENTER-LEFT; -fx-padding: 0 0 0 15; -fx-text-fill: -color-text-main;");
        TableColumn<Actividad, String> colTipo = new TableColumn<>("tipo"); colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTipo.setCellFactory(column -> new TableCell<Actividad, String>() {
            @Override 
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty); 
                if (empty || item == null) { setGraphic(null); } else { 
                    Label badge = new Label(item); badge.setPadding(new Insets(5, 15, 5, 15)); badge.setFont(javafx.scene.text.Font.font("Segoe UI", javafx.scene.text.FontWeight.BOLD, 11));
                    switch (item.toLowerCase()) { 
                        case "estudio": badge.setStyle("-fx-background-color: #E2ECE9; -fx-text-fill: #2D6A4F; -fx-background-radius: 12;"); break; 
                        case "cultural": badge.setStyle("-fx-background-color: #E0EBF1; -fx-text-fill: #2B6CB0; -fx-background-radius: 12;"); break; 
                        case "personal": badge.setStyle("-fx-background-color: #F7EBE6; -fx-text-fill: #C05621; -fx-background-radius: 12;"); break; 
                        case "reunión": badge.setStyle("-fx-background-color: #EDE7F6; -fx-text-fill: #673AB7; -fx-background-radius: 12;"); break; 
                        case "deporte": badge.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100; -fx-background-radius: 12;"); break; 
                        default: badge.setStyle("-fx-background-color: #EEEEEE; -fx-text-fill: #616161; -fx-background-radius: 12;"); break; 
                    }
                    setGraphic(badge); setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<Actividad, LocalTime> colHora = new TableColumn<>("hora"); colHora.setCellValueFactory(new PropertyValueFactory<>("horaVencimiento"));
        colHora.setCellFactory(column -> new TableCell<Actividad, LocalTime>(){
            private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
            @Override 
            protected void updateItem(LocalTime item, boolean empty) { 
                super.updateItem(item, empty); 
                if (empty || item == null) { setText(null); } else { 
                    setText(item.format(timeFormatter)); setStyle("-fx-font-size: 13; -fx-text-fill: -color-text-muted; -fx-font-weight: 600;"); setAlignment(Pos.CENTER); 
                } 
            }
        });

        TableColumn<Actividad, Boolean> colHecho = new TableColumn<>("echo"); colHecho.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().isHecho()));
        colHecho.setCellFactory(column -> new TableCell<Actividad, Boolean>() {
            private final Circle statusCircle = new Circle(8);
            @Override 
            protected void updateItem(Boolean hecho, boolean empty) {
                super.updateItem(hecho, empty); 
                if (empty || hecho == null) { setGraphic(null); } else { 
                    if (hecho) { statusCircle.setFill(Color.web(colorFuerte)); statusCircle.setStroke(Color.web(colorFuerte)); statusCircle.setStrokeWidth(1); } else { statusCircle.setFill(Color.web("#FFFFFF", 0.1)); statusCircle.setStroke(Color.web("#ccc")); statusCircle.setStrokeWidth(2); } 
                    setGraphic(statusCircle); setAlignment(Pos.CENTER); 
                }
            }
        });

        tableActivities.getColumns().addAll(colNombre, colTipo, colHora, colHecho); 
        // CORRECCIÓN 3: Se agrega LocalDate.now()
        tableActivities.setItems(ActividadManager.getInstance().getActividadesDelDia(LocalDate.now())); 
        agendaPane.getChildren().addAll(lblAgendaTitle, tableActivities);

        VBox institutionalFooter = createAnimatedShieldFooter(animacionesActivas);
        mainContent.getChildren().addAll(bannerContainer, galleryGrid, currentlyPane, agendaPane, institutionalFooter);

        root.setLeft(sidebar); root.setCenter(scroll); mainRoot.getChildren().add(root);

        // --- 7. BURBUJA CHAT ---
        btnChatToggle = new Button("💬"); btnChatToggle.setStyle("-fx-background-color: " + colorFuerte + "; -fx-text-fill: white; -fx-font-size: 24; -fx-background-radius: 50; -fx-pref-width: 60; -fx-pref-height: 60; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 12, 0, 0, 6);");
        btnChatToggle.setTranslateX(550); btnChatToggle.setTranslateY(320);
        applyAccessibility(btnChatToggle, "Botón de Chatbot");

        btnChatToggle.setOnMousePressed(evt -> { dragStartX = evt.getSceneX() - btnChatToggle.getTranslateX(); dragStartY = evt.getSceneY() - btnChatToggle.getTranslateY(); });
        btnChatToggle.setOnMouseDragged(evt -> { btnChatToggle.setTranslateX(evt.getSceneX() - dragStartX); btnChatToggle.setTranslateY(evt.getSceneY() - dragStartY); if (isChatOpen) { chatWindow.setTranslateX(btnChatToggle.getTranslateX() - 160); chatWindow.setTranslateY(btnChatToggle.getTranslateY() - 270); } });
        btnChatToggle.setOnMouseClicked(evt -> { if (evt.isStillSincePress()) { toggleChatWindow(); } });

        // --- 8. VENTANA CHAT ---
        chatWindow = new VBox(10); chatWindow.setMaxSize(380, 480); chatWindow.setPadding(new Insets(15));
        chatWindow.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 20; -fx-border-color: -color-border; -fx-border-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 20, 0, 0, 8);");
        chatWindow.setVisible(false); chatWindow.setOpacity(0);

        HBox chatHeader = new HBox(); chatHeader.setAlignment(Pos.CENTER_LEFT); chatHeader.setStyle("-fx-padding: 0 0 5 0; -fx-border-color: -color-border; -fx-border-width: 0 0 1 0;");
        Label lblChatTitle = new Label("Optem Inteligencia Artificial"); lblChatTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: " + colorFuerte + ";");
        Region headerSpacer = new Region(); HBox.setHgrow(headerSpacer, Priority.ALWAYS); 
        Button btnCloseChat = new Button("✕"); btnCloseChat.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-font-size: 14; -fx-cursor: hand;");
        chatHeader.getChildren().addAll(chatPicContainer(colorFuerte), lblChatTitle, headerSpacer, btnCloseChat);

        txtChatHistory = new TextArea(); txtChatHistory.setEditable(false); txtChatHistory.setWrapText(true); VBox.setVgrow(txtChatHistory, Priority.ALWAYS);
        txtChatHistory.setStyle("-fx-control-inner-background: -color-bg-base; -fx-background-color: transparent; -fx-text-fill: -color-text-main;");
        txtChatHistory.appendText("Optem Bot: ¡Hola " + nombreEstudianteActivo + "! Soy tu asistente. Puedes arrastrar actividades de la tabla aquí para analizarlas. 🚀\n\n");

        txtChatHistory.setOnDragOver(evt -> { if (evt.getDragboard().hasString()) { evt.acceptTransferModes(TransferMode.COPY); } evt.consume(); });
        txtChatHistory.setOnDragDropped(evt -> { 
            Dragboard db = evt.getDragboard(); boolean success = false; 
            if (db.hasString()) { 
                String datosActividad = db.getString(); txtChatHistory.appendText("Tú: [Arrastró] " + datosActividad + "\n"); String respuestaAnalisis = procesarActividadArrastrada(datosActividad); 
                Platform.runLater(() -> { txtChatHistory.appendText("Optem Bot: " + respuestaAnalisis + "\n\n"); txtChatHistory.setScrollTop(Double.MAX_VALUE); }); success = true; 
            } 
            evt.setDropCompleted(success); evt.consume(); 
        });

        HBox chatInputArea = new HBox(8); TextField txtChatInput = new TextField(); txtChatInput.setPromptText("Escribe o arrastra una tarea aquí..."); HBox.setHgrow(txtChatInput, Priority.ALWAYS);
        txtChatInput.setStyle("-fx-background-color: -color-bg-panel; -fx-text-fill: -color-text-main; -fx-background-radius: 12; -fx-padding: 8 12; -fx-border-color: -color-border; -fx-border-radius: 12;");
        Button btnSendChat = new Button("➤"); btnSendChat.setStyle("-fx-background-color: " + colorFuerte + "; -fx-text-fill: white; -fx-background-radius: 12; -fx-pref-width: 40;");

        chatInputArea.getChildren().addAll(txtChatInput, btnSendChat); chatWindow.getChildren().addAll(chatHeader, txtChatHistory, chatInputArea); 
        
        crearAsistenteDeVozOverlay(colorFuerte); 
        mainRoot.getChildren().addAll(chatWindow, btnChatToggle, voiceOverlay);

        Runnable ejecutarEnvio = () -> { 
            String prompt = txtChatInput.getText().trim(); 
            if (!prompt.isEmpty()) { 
                txtChatHistory.appendText("Tú: " + prompt + "\n"); txtChatInput.clear(); String respuestaBot = obtenerRespuestaDinamicaConRecursos(prompt); 
                Thread simThread = new Thread(() -> { 
                    try { Thread.sleep(500); } catch (Exception ex) {} 
                    Platform.runLater(() -> { txtChatHistory.appendText("Optem Bot: " + respuestaBot + "\n\n"); txtChatHistory.setScrollTop(Double.MAX_VALUE); }); 
                }); 
                simThread.setDaemon(true); simThread.start(); 
            } 
        };
        
        btnSendChat.setOnAction(e -> ejecutarEnvio.run()); txtChatInput.setOnAction(e -> ejecutarEnvio.run()); btnCloseChat.setOnAction(e -> toggleChatWindow());

        Scene scene = new Scene(mainRoot, 1300, 850);
        aplicarTemaGlobal(scene, correoUsuario);
        configurarNavegacionPorTecladoGlobal(scene); 

        stage.setOnCloseRequest(e -> { if (mediaTrackerTimeline != null) { mediaTrackerTimeline.stop(); } });
        stage.setScene(scene); stage.setMaximized(false); stage.show();
        Platform.runLater(() -> { stage.setMaximized(true); stage.toFront(); });
    }

    // =========================================================
    // LÓGICA DE ACCESIBILIDAD (TECLADO, VOZ Y TTS)
    // =========================================================
    private void speak(String text) {
        if (prefs.getBoolean("PREF_ACC_TTS_" + correoActualGlobal, false)) {
            System.out.println("🗣 [Lector de Pantalla]: " + text);
            Thread ttsThread = new Thread(() -> {
                try {
                    String cleanText = text.replace("'", "").replace("\"", "");
                    String cmd = "PowerShell -Command \"Add-Type -AssemblyName System.Speech; (New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('" + cleanText + "');\"";
                    Runtime.getRuntime().exec(cmd);
                } catch (Exception e) {}
            });
            ttsThread.setDaemon(true); ttsThread.start();
        }
    }

    private void applyAccessibility(Node node, String description) {
        node.setOnMouseEntered(e -> speak(description));
        node.focusedProperty().addListener((obs, oldVal, newVal) -> { if (newVal) speak(description); });
    }

    private void configurarNavegacionPorTecladoGlobal(Scene scene) {
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            boolean isKeyboardActive = prefs.getBoolean("PREF_ACC_KEYBOARD_" + correoActualGlobal, false);
            boolean isVoiceActive = prefs.getBoolean("PREF_ACC_VOICE_" + correoActualGlobal, false);
            if (isKeyboardActive && e.getCode() == KeyCode.CONTROL) { btnToggle.fire(); e.consume(); }
            if (isVoiceActive && e.getCode() == KeyCode.F2) { abrirAsistenteDeVoz(); e.consume(); }
        });
    }

    private void crearAsistenteDeVozOverlay(String colorFuerte) {
        voiceOverlay = new VBox(15); voiceOverlay.setAlignment(Pos.CENTER); voiceOverlay.setMaxSize(400, 150); 
        voiceOverlay.setStyle("-fx-background-color: rgba(30, 30, 30, 0.95); -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 10);"); 
        StackPane.setAlignment(voiceOverlay, Pos.BOTTOM_CENTER); StackPane.setMargin(voiceOverlay, new Insets(0, 0, 40, 0)); voiceOverlay.setVisible(false); voiceOverlay.setOpacity(0);
        
        lblVoiceStatus = new Label("Asistente activo..."); lblVoiceStatus.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold;");
        HBox waves = new HBox(8); waves.setAlignment(Pos.CENTER);
        for (int i = 0; i < 5; i++) { 
            Rectangle bar = new Rectangle(8, 20, Color.web(colorFuerte)); bar.setArcWidth(4); bar.setArcHeight(4); 
            ScaleTransition st = new ScaleTransition(Duration.millis(300 + (Math.random() * 200)), bar); st.setByY(1.5); st.setAutoReverse(true); st.setCycleCount(Animation.INDEFINITE); 
            voiceWaves.add(st); waves.getChildren().add(bar); 
        }
        
        txtVoiceMock = new TextField(); txtVoiceMock.setPromptText("Presiona Win + H para dictar con tu voz..."); 
        txtVoiceMock.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: " + colorFuerte + "; -fx-border-width: 0 0 2 0; -fx-alignment: center; -fx-font-size: 14;");
        
        txtVoiceMock.setOnAction(e -> {
            for (ScaleTransition st : voiceWaves) st.play();
            lblVoiceStatus.setText("Procesando comando..."); ejecutarComandoVoz(txtVoiceMock.getText().toLowerCase()); txtVoiceMock.clear();
        });

        Button btnCerrarVoz = new Button("✕ Cerrar Asistente"); btnCerrarVoz.setStyle("-fx-background-color: transparent; -fx-text-fill: #888; -fx-cursor: hand;"); btnCerrarVoz.setOnAction(e -> cerrarAsistenteDeVoz());
        voiceOverlay.getChildren().addAll(lblVoiceStatus, waves, txtVoiceMock, btnCerrarVoz);
    }

    private void abrirAsistenteDeVoz() { 
        voiceOverlay.setVisible(true); FadeTransition ft = new FadeTransition(Duration.millis(300), voiceOverlay); ft.setToValue(1); ft.play(); txtVoiceMock.clear(); txtVoiceMock.requestFocus(); lblVoiceStatus.setText("Escuchando..."); speak("Asistente activado. Presiona la tecla Windows más Hache para dictar tu comando."); 
    }

    private void cerrarAsistenteDeVoz() { 
        FadeTransition ft = new FadeTransition(Duration.millis(200), voiceOverlay); ft.setToValue(0); ft.setOnFinished(e -> voiceOverlay.setVisible(false)); ft.play(); for (ScaleTransition st : voiceWaves) st.pause(); speak("Asistente cerrado.");
    }

    private void ejecutarComandoVoz(String comando) {
        speak("Ejecutando: " + comando);
        if (comando.contains("inicio")) { btnInicio.fire(); lblVoiceStatus.setText("Cargando Inicio..."); } 
        else if (comando.contains("ajuste")) { btnAjustes.fire(); lblVoiceStatus.setText("Cargando Ajustes..."); } 
        else if (comando.contains("modo oscuro")) { prefs.putBoolean("PREF_DARK_MODE_" + correoActualGlobal, true); btnAjustes.fire(); lblVoiceStatus.setText("Modo oscuro activado"); } 
        else if (comando.contains("modo claro")) { prefs.putBoolean("PREF_DARK_MODE_" + correoActualGlobal, false); btnAjustes.fire(); lblVoiceStatus.setText("Modo claro activado"); } 
        else if (comando.contains("abre menú") || comando.contains("abrir menú")) { if (!isSidebarExpanded) btnToggle.fire(); lblVoiceStatus.setText("Menú abierto"); } 
        else if (comando.contains("cierra menú") || comando.contains("cerrar menú")) { if (isSidebarExpanded) btnToggle.fire(); lblVoiceStatus.setText("Menú cerrado"); } 
        else if (comando.contains("perfil") || comando.contains("foto")) { javafx.scene.input.MouseEvent event = new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, true, true, true, true, true, true, true, true, true, true, null); javafx.event.Event.fireEvent(userPic, event); lblVoiceStatus.setText("Abriendo opciones de perfil..."); } 
        else if (comando.contains("salir") || comando.contains("cerrar sesión")) { prefs.put("LAST_ACTIVE_ACCOUNT", ""); new LoginView().show((Stage) root.getScene().getWindow()); } 
        else if (comando.contains("apagar") || comando.contains("cerrar asistente") || comando.contains("adiós")) { cerrarAsistenteDeVoz(); return; } 
        else { lblVoiceStatus.setText("Comando no reconocido."); speak("No encontré una acción para ese comando."); }

        PauseTransition pt = new PauseTransition(Duration.seconds(1.5)); pt.setOnFinished(e -> { for (ScaleTransition st : voiceWaves) st.pause(); lblVoiceStatus.setText("Esperando siguiente comando..."); }); pt.play();
    }

    private void startSystemMediaTracker(Label label) {
        mediaTrackerTimeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            try {
                File musicFile = new File("reproduccion_actual.txt");
                if (musicFile.exists()) {
                    BufferedReader reader = new BufferedReader(new FileReader(musicFile)); String track = reader.readLine(); reader.close();
                    if (track != null && !track.isEmpty()) label.setText(track + " 🎵"); else label.setText("lo-fi hip hop 🎵");
                } else { label.setText("lo-fi hip hop 🎵"); }
            } catch (Exception ex) { label.setText("lo-fi hip hop 🎵"); }
        }));
        mediaTrackerTimeline.setCycleCount(Animation.INDEFINITE); mediaTrackerTimeline.play();
    }

    public static void aplicarTemaGlobal(Scene scene, String correoUsuario) {
        Preferences prefs = Preferences.userNodeForPackage(DashboardView.class);
        boolean isDark = prefs.getBoolean("PREF_DARK_MODE_" + correoUsuario, false);
        String colorFuerte = prefs.get("PREF_ACCENT_COLOR_" + correoUsuario, "#3D5A4D");
        Color c = Color.web(colorFuerte);
        String accentLight = String.format("rgba(%d,%d,%d,0.15)", (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
        
        String bgBase = isDark ? "#121212" : "#f8f9fa"; String bgPanel = isDark ? "#1e1e1e" : "#ffffff"; String textMain = isDark ? "#f8f9fa" : "#1B263B"; String textMuted = isDark ? "#aaaaaa" : "#666666"; String borderCol = isDark ? "#333333" : "#eeeeee"; String bgPanelTrans = isDark ? "rgba(30, 30, 30, 0.8)" : "rgba(255, 255, 255, 0.45)"; String headerBg = isDark ? "rgba(255, 255, 255, 0.05)" : "rgba(220, 225, 222, 0.7)";

        String css = ".root { -color-bg-base: " + bgBase + "; -color-bg-panel: " + bgPanel + "; -color-bg-panel-trans: " + bgPanelTrans + "; -color-text-main: " + textMain + "; -color-text-muted: " + textMuted + "; -color-border: " + borderCol + "; -color-accent: " + colorFuerte + "; -color-accent-light: " + accentLight + "; -color-header-bg: " + headerBg + "; } " +
            ".menu-dominio-oro { -fx-background-color: -color-bg-panel; -fx-background-radius: 10; -fx-border-color: -color-border; -fx-border-radius: 10; } .menu-dominio-oro .menu-item .label { -fx-text-fill: -color-text-main; } .menu-dominio-oro .menu-item:focused { -fx-background-color: -color-accent-light; } .menu-dominio-oro .menu-item:focused .label { -fx-text-fill: -color-accent; -fx-font-weight: bold; } " +
            ".table-view { -fx-background-color: transparent; -fx-padding: 5; } .table-view .column-header-background { -fx-background-color: transparent; -fx-padding: 0 0 15 0; } .table-view .column-header { -fx-background-color: -color-header-bg; -fx-background-radius: 15; -fx-padding: 8; } .table-view .column-header .label { -fx-text-fill: -color-accent; -fx-font-weight: bold; } " +
            ".table-row-cell { -fx-background-color: transparent; -fx-border-color: -color-border; -fx-border-width: 0 0 1 0; -fx-padding: 8; } .table-row-cell:empty { -fx-background-color: transparent; -fx-border-color: transparent; } .table-row-cell:selected { -fx-background-color: -color-accent-light !important; -fx-background-radius: 10; } .table-row-cell:selected .table-cell { -fx-text-fill: -color-accent !important; } .table-row-cell:selected .table-cell text { -fx-fill: -color-accent !important; -fx-font-weight: bold; } " +
            ".table-view .scroll-bar:vertical, .table-view .scroll-bar:horizontal { -fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0; } .scroll-pane { -fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent; } .scroll-pane > .scroll-bar:vertical { -fx-background-color: transparent; -fx-pref-width: 8; } .scroll-pane > .scroll-bar:vertical > .track { -fx-background-color: transparent; } .scroll-pane > .scroll-bar:vertical > .thumb { -fx-background-color: " + (isDark ? "#555555" : "#AAAAAA") + "; -fx-background-radius: 10; } .scroll-pane > .scroll-bar:vertical > .thumb:hover { -fx-background-color: " + (isDark ? "#777777" : "#666666") + "; } .progress-bar { -fx-background-color: transparent; } .progress-bar .track { -fx-background-color: transparent; -fx-border-color: rgba(255,255,255,0.3); -fx-border-radius: 10; } .progress-bar .bar { -fx-background-radius: 10; } .text-area .scroll-pane { -fx-background-color: transparent; }";

        scene.getStylesheets().removeIf(s -> s.startsWith("data:text/css")); scene.getStylesheets().add("data:text/css," + css.replace(" ", "%20").replace("#", "%23"));
    }

    private Image getSquareImage(Image original) {
        if (original == null || original.isError()) return original;
        int w = (int) original.getWidth(); int h = (int) original.getHeight(); int size = Math.min(w, h); int x = (w - size) / 2; int y = (h - size) / 2;
        return new WritableImage(original.getPixelReader(), x, y, size, size);
    }

    private void toggleButtonTexts(boolean showText, Button... buttons) {
        for (Button btn : buttons) {
            String icon = (String) btn.getUserData();
            if (showText) { btn.setText(icon + "  " + btn.getId()); btn.setAlignment(Pos.CENTER_LEFT); } else { btn.setText(icon); btn.setAlignment(Pos.CENTER); }
        }
    }

    private void mostrarVentanaMultiCuentas(Stage mainStage, String correoActual, String fileKey, String colorFuerte, String colorClaro) {
        Stage popStage = new Stage(); popStage.initStyle(StageStyle.TRANSPARENT);
        VBox layout = new VBox(15); layout.setPadding(new Insets(25)); layout.setAlignment(Pos.CENTER); layout.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 20; -fx-border-color: -color-border; -fx-border-radius: 20; -fx-border-width: 1.2; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4);");

        Label title = new Label("Cuentas en este Dispositivo"); title.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: -color-accent; -fx-font-family: 'Segoe UI';");
        Button btnCerrar = new Button("✕"); btnCerrar.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-font-size: 16; -fx-cursor: hand; -fx-font-weight: bold;"); btnCerrar.setOnAction(e -> popStage.close());

        HBox header = new HBox(title, new Region(), btnCerrar); HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS); header.setAlignment(Pos.CENTER);
        VBox accountsBox = new VBox(8); accountsBox.setAlignment(Pos.CENTER);

        Button btnCuenta1 = new Button("👤  " + nombreEstudianteActivo + " (Activa)"); btnCuenta1.setMaxWidth(Double.MAX_VALUE); btnCuenta1.setStyle("-fx-background-color: -color-accent-light; -fx-background-radius: 12; -fx-padding: 11; -fx-text-fill: -color-accent; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';"); accountsBox.getChildren().add(btnCuenta1);
        
        String listaCuentas = prefs.get("ACCOUNTS_LIST", "");
        for(String email : listaCuentas.split(",")) {
            if(email.isEmpty() || email.equalsIgnoreCase(correoActual)) continue;
            String nom = prefs.get("NAME_" + email, email); Button btnCuentaExtra = new Button("👤  " + nom); btnCuentaExtra.setMaxWidth(Double.MAX_VALUE); btnCuentaExtra.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; -fx-padding: 11; -fx-text-fill: -color-text-main; -fx-font-family: 'Segoe UI'; -fx-cursor: hand; -fx-border-color: -color-border; -fx-border-radius: 12;");
            btnCuentaExtra.setOnAction(evt -> { popStage.close(); show(mainStage, email, fileKey); }); accountsBox.getChildren().add(btnCuentaExtra);
        }

        Button btnAdministrar = new Button("⚙ Administrar cuentas"); btnAdministrar.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-font-size: 13; -fx-cursor: hand; -fx-underline: true; -fx-font-family: 'Segoe UI';"); btnAdministrar.setOnAction(e -> { popStage.close(); mostrarVentanaAdministrarCuentas(mainStage, correoActual, fileKey); });
        Separator sep = new Separator(); sep.setStyle("-fx-background-color: -color-border;");
        Button btnVincular = new Button("➕  Vincular nueva cuenta"); btnVincular.setMaxWidth(Double.MAX_VALUE); btnVincular.setStyle("-fx-background-color: -color-accent; -fx-background-radius: 12; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 11; -fx-font-family: 'Segoe UI';");

        btnVincular.setOnAction(e -> {
            popStage.close(); AddAccountDialog addDialog = new AddAccountDialog(mainStage); AddAccountDialog.UserData data = addDialog.showAndWaitDialog(correoActual);
            if (data != null && !data.user.equalsIgnoreCase(correoActual)) {
                prefs.put("NAME_" + data.user, data.nombre); String listAnt = prefs.get("ACCOUNTS_LIST", "");
                if (!listAnt.contains(data.user)) { if(listAnt.isEmpty()) prefs.put("ACCOUNTS_LIST", data.user); else prefs.put("ACCOUNTS_LIST", listAnt + "," + data.user); }
                show(mainStage, data.user, fileKey);
            }
        });

        layout.getChildren().addAll(header, accountsBox, btnAdministrar, sep, btnVincular);
        Scene popScene = new Scene(layout, 360, 310); popScene.setFill(Color.TRANSPARENT); popStage.setScene(popScene); popStage.initOwner(mainStage); DashboardView.aplicarTemaGlobal(popScene, correoActual); popStage.show();
    }

    private void mostrarVentanaAdministrarCuentas(Stage mainStage, String correoActual, String fileKey) {
        Stage popStage = new Stage(); popStage.initStyle(StageStyle.TRANSPARENT);
        VBox layout = new VBox(15); layout.setPadding(new Insets(25)); layout.setAlignment(Pos.CENTER); layout.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 20; -fx-border-color: -color-border; -fx-border-radius: 20; -fx-border-width: 1.2; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 4);");

        Label title = new Label("Eliminar Cuentas"); title.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: -color-accent; -fx-font-family: 'Segoe UI';");
        Button btnAtras = new Button("✕"); btnAtras.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-font-size: 16; -fx-cursor: hand; -fx-font-weight: bold;");
        btnAtras.setOnAction(e -> { popStage.close(); String c1 = prefs.get("PREF_ACCENT_COLOR_" + correoActual, "#3D5A4D"); String c2 = prefs.get("PREF_ACCENT_LIGHT_" + correoActual, "#E9EDC9"); mostrarVentanaMultiCuentas(mainStage, correoActual, fileKey, c1, c2); });

        HBox header = new HBox(title, new Region(), btnAtras); HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS); header.setAlignment(Pos.CENTER);
        VBox accountsBox = new VBox(8); accountsBox.setAlignment(Pos.CENTER);

        String listaCuentas = prefs.get("ACCOUNTS_LIST", ""); boolean hayCuentasExtras = false;
        for(String email : listaCuentas.split(",")) {
            if(email.isEmpty() || email.equalsIgnoreCase(correoActual)) continue;
            hayCuentasExtras = true; String nombreSegunda = prefs.get("NAME_" + email, email);
            HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT); row.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; -fx-padding: 11; -fx-border-color: -color-border; -fx-border-radius: 12;");
            Label lblNom = new Label("👤  " + nombreSegunda); lblNom.setStyle("-fx-text-fill: -color-text-main; -fx-font-family: 'Segoe UI';");
            Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
            Button btnDelete = new Button("🗑"); btnDelete.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 14;");
            
            btnDelete.setOnAction(e -> {
                prefs.remove("NAME_" + email); prefs.remove("PREF_ACCENT_COLOR_" + email); prefs.remove("PREF_ACCENT_LIGHT_" + email); prefs.remove("PREF_ANIMATIONS_" + email); prefs.remove("PREF_DARK_MODE_" + email); prefs.remove("PREF_ACC_TTS_" + email); prefs.remove("PREF_ACC_VOICE_" + email); prefs.remove("PREF_ACC_KEYBOARD_" + email);
                String nuevaLista = prefs.get("ACCOUNTS_LIST", "").replace(email, "").replace(",,", ",");
                if (nuevaLista.startsWith(",")) nuevaLista = nuevaLista.substring(1); if (nuevaLista.endsWith(",")) nuevaLista = nuevaLista.substring(0, nuevaLista.length() - 1);
                prefs.put("ACCOUNTS_LIST", nuevaLista); accountsBox.getChildren().remove(row);
                if(accountsBox.getChildren().isEmpty()) { Label lblEmptyDynamic = new Label("No hay cuentas guardadas para eliminar."); lblEmptyDynamic.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 13; -fx-font-family: 'Segoe UI';"); accountsBox.getChildren().add(lblEmptyDynamic); }
            });
            row.getChildren().addAll(lblNom, spacer, btnDelete); accountsBox.getChildren().add(row);
        }
        if (!hayCuentasExtras) { Label lblEmpty = new Label("No hay cuentas guardadas para eliminar."); lblEmpty.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 13; -fx-font-family: 'Segoe UI';"); accountsBox.getChildren().add(lblEmpty); }

        layout.getChildren().addAll(header, accountsBox);
        Scene popScene = new Scene(layout, 360, 250); popScene.setFill(javafx.scene.paint.Color.TRANSPARENT); popStage.setScene(popScene); popStage.initOwner(mainStage); DashboardView.aplicarTemaGlobal(popScene, correoActual); popStage.show();
    }

    private class AddAccountDialog extends Stage {
        public static class UserData { public String nombre, user; public UserData(String n, String u) { nombre=n; user=u; } }
        private UserData result;
        public AddAccountDialog(Stage owner) { initOwner(owner); initStyle(StageStyle.TRANSPARENT); }
        public UserData showAndWaitDialog(String correoUsuario) {
            VBox root = new VBox(20); root.setPadding(new Insets(30)); root.setAlignment(Pos.CENTER); root.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 20; -fx-border-color: -color-border; -fx-border-radius: 20; -fx-border-width: 1.5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 6);");
            Label lblTitle = new Label("Vincular nueva cuenta"); lblTitle.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: -color-text-main;");

            TextField txtNombre = new TextField(); txtNombre.setPromptText("Nombre completo"); txtNombre.setStyle("-fx-background-color: -color-bg-base; -fx-text-fill: -color-text-main; -fx-prompt-text-fill: -color-text-muted; -fx-border-color: -color-border; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12;");
            TextField txtCorreo = new TextField(); txtCorreo.setPromptText("Correo institucional (ej. usuario@uaemex.mx)"); txtCorreo.setStyle(txtNombre.getStyle());

            ContextMenu domainMenu = new ContextMenu(); domainMenu.getStyleClass().add("menu-dominio-oro"); 
            MenuItem optAlumno = new MenuItem("@alumno.uaemex.mx"); MenuItem optUaemex = new MenuItem("@uaemex.mx"); domainMenu.getItems().addAll(optAlumno, optUaemex);

            txtCorreo.textProperty().addListener((obs, oldVal, newVal) -> { if (newVal.endsWith("@")) { double x = txtCorreo.localToScreen(txtCorreo.getBoundsInLocal()).getMinX(); double y = txtCorreo.localToScreen(txtCorreo.getBoundsInLocal()).getMaxY(); domainMenu.show(txtCorreo, x, y); } else if (!newVal.contains("@")) { domainMenu.hide(); } });
            optAlumno.setOnAction(e -> { txtCorreo.setText(txtCorreo.getText() + "alumno.uaemex.mx"); Platform.runLater(txtCorreo::end); });
            optUaemex.setOnAction(e -> { txtCorreo.setText(txtCorreo.getText() + "uaemex.mx"); Platform.runLater(txtCorreo::end); });

            Button btnVincular = new Button("Vincular Cuenta"); btnVincular.setMaxWidth(Double.MAX_VALUE); btnVincular.setStyle("-fx-background-color: -color-accent; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 12; -fx-cursor: hand;");
            btnVincular.setOnAction(e -> { String nombre = txtNombre.getText().trim(); String correo = txtCorreo.getText().trim(); if(!nombre.isEmpty() && !correo.isEmpty() && correo.contains("@")){ result = new UserData(nombre, correo); close(); } else { lblTitle.setText("Datos invalidos..."); lblTitle.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #D32F2F;"); } });

            Button btnCancelar = new Button("Cancelar"); btnCancelar.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-cursor: hand; -fx-underline: true;"); btnCancelar.setOnAction(e -> close());
            root.getChildren().addAll(lblTitle, txtNombre, txtCorreo, btnVincular, btnCancelar);

            Scene scene = new Scene(root); scene.setFill(Color.TRANSPARENT); setScene(scene); DashboardView.aplicarTemaGlobal(scene, correoUsuario); showAndWait(); return result;
        }
    }

    private VBox createAnimatedShieldFooter(boolean animacionesActivas) {
        VBox footerRoot = new VBox(15); footerRoot.setAlignment(Pos.CENTER); footerRoot.setPadding(new Insets(35, 0, 20, 0));
        try {
            InputStream is = getClass().getResourceAsStream("/images/escudo_uaemex.png");
            if (is != null) {
                ivEscudoGlobal = new ImageView(new Image(is)); ivEscudoGlobal.setPreserveRatio(true); ivEscudoGlobal.setFitHeight(110);
                if (animacionesActivas) {
                    FadeTransition breathingAnimation = new FadeTransition(Duration.seconds(4.5), ivEscudoGlobal); breathingAnimation.setFromValue(0.12); breathingAnimation.setToValue(0.55); breathingAnimation.setCycleCount(Animation.INDEFINITE); breathingAnimation.setAutoReverse(true); breathingAnimation.setInterpolator(Interpolator.EASE_BOTH); breathingAnimation.play();
                } else { ivEscudoGlobal.setOpacity(0.55); }
                footerRoot.getChildren().add(ivEscudoGlobal);
            }
        } catch (Exception ex) { Label lblFallback = new Label("UNIVERSIDAD AUTÓNOMA DEL ESTADO DE MÉXICO"); lblFallback.setStyle("-fx-text-fill: rgba(61, 90, 77, 0.4); -fx-font-weight: bold;"); footerRoot.getChildren().add(lblFallback); }
        return footerRoot;
    }

    private void openSystemFileAsync(File file) {
        Thread openThread = new Thread(() -> { try { if (java.awt.Desktop.isDesktopSupported()) { java.awt.Desktop.getDesktop().open(file); } } catch (Exception e) {} }); openThread.setDaemon(true); openThread.start();
    }

    private String procesarActividadArrastrada(String datos) {
        if (datos.startsWith("DAY|")) {
            String fecha = datos.replace("DAY|", "");
            java.time.LocalDate date = java.time.LocalDate.parse(fecha);
            int total = ActividadManager.getInstance().getActividadesDelDia(date).size();
            return "📅 **Resumen del Día (" + fecha + ")**\n" +
                   "Tienes " + total + " actividades programadas para esta fecha. Te sugiero revisar la vista de 'Día' en tu Agenda para organizar tus bloques Pomodoro.";
        } 
        else if (datos.startsWith("ACT|")) {
            String[] partes = datos.split("\\|");
            String nombre = partes.length > 1 ? partes[1] : "Desconocido";
            String tipo = partes.length > 2 ? partes[2] : "General";
            String desc = partes.length > 3 ? partes[3] : "Sin descripción";
            String hora = partes.length > 4 ? partes[4] : "Sin hora";

            StringBuilder sb = new StringBuilder();
            sb.append("📋 **Análisis de Actividad**\n");
            sb.append("Asignatura/Título: ").append(nombre).append("\n");
            sb.append("Hora: ").append(hora).append("\n\n");
            
            sb.append("📌 *Recomendación Optem:* ");

            // INTELIGENCIA CONTEXTUAL DE ACUERDO AL TIPO Y NOMBRE
            if (tipo.equalsIgnoreCase("Estudio")) {
                if (desc.toUpperCase().contains("VIRTUAL")) {
                    sb.append("Es una clase virtual. Verifica tu conexión a internet, prueba tu audio y entra 5 minutos antes al enlace.");
                } else if (nombre.toLowerCase().contains("compiladores") || nombre.toLowerCase().contains("software")) {
                    sb.append("Te sugiero optimizar el rendimiento de tu ASUS Vivobook cerrando apps en segundo plano para compilar el proyecto JODA más rápido. Revisa tus libros de referencia y apuntes previos.");
                } else {
                    sb.append("Revisa tus notas de la sesión anterior. Te sugiero un bloque de enfoque de 25 mins antes de entrar.");
                }
            } else if (tipo.equalsIgnoreCase("Tarea")) {
                sb.append("No dejes esto para el último minuto. Divide la tarea en subtareas más pequeñas. Puedes consultar la biblioteca digital para referencias.");
            } else if (tipo.equalsIgnoreCase("Deporte")) {
                sb.append("¡Excelente! Mantente hidratado, lleva tu botella de agua y no olvides estirar antes para cuidar tu ritmo cardíaco.");
            } else if (tipo.equalsIgnoreCase("Cultural")) {
                sb.append("Aprovecha para despejar la mente. Toma algunas fotos y disfruta el evento, es bueno para reducir el estrés académico.");
            } else if (tipo.equalsIgnoreCase("Reunión")) {
                sb.append("Lleva una libreta de apuntes. Define los puntos clave a discutir antes de iniciar la reunión para optimizar el tiempo.");
            } else {
                sb.append("Actividad agendada. Asegúrate de cumplirla a tiempo para subir tu XP del día.");
            }
            return sb.toString();
        }
        return "No pude procesar el formato de esta actividad.";
    }

    private String obtenerRespuestaDinamicaConRecursos(String consulta) {
        String query = consulta.toLowerCase();
        if (query.contains("ayuda") || query.contains("recursos")) { return "Por supuesto. Analizando tu carga de trabajo, te recomiendo revisar el libro de C. Fischer en tu sección de Material de Apoyo."; }
        if (query.contains("hola")) { return "Hola " + nombreEstudianteActivo + ". Estoy listo. Puedes escribirme tus dudas sobre cualquier clase o arrastrar una tarea directamente aquí."; }
        return "Entendido. He procesado tu consulta dentro del contexto de Optem.";
    }

    private void toggleChatWindow() {
        isChatOpen = !isChatOpen;
        if (isChatOpen) {
            chatWindow.setTranslateX(btnChatToggle.getTranslateX() - 160); chatWindow.setTranslateY(btnChatToggle.getTranslateY() - 270); chatWindow.setVisible(true);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), chatWindow); fadeIn.setToValue(1.0); fadeIn.play();
        } else {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(150), chatWindow); fadeOut.setToValue(0.0); fadeOut.setOnFinished(evt -> chatWindow.setVisible(false)); fadeOut.play();
        }
    }

    private StackPane chatPicContainer(String colorFuerte) {
        StackPane container = new StackPane(); container.setPadding(new Insets(0, 8, 0, 0)); Circle pic = new Circle(12, Color.web(colorFuerte)); Label letter = new Label("O"); letter.setStyle("-fx-text-fill: white; -fx-font-size: 10; font-weight: bold;"); container.getChildren().addAll(pic, letter); return container;
    }

    private Button createMenuButton(String icon, String text, boolean active, String colorFuerte, String colorClaro) {
        Button btn = new Button(icon + "  " + text); btn.setId(text); btn.setUserData(icon); btn.setMaxWidth(Double.MAX_VALUE); btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: " + (active ? colorClaro : "transparent") + "; -fx-background-radius: 12; -fx-padding: 12 15; -fx-cursor: hand; -fx-text-fill: " + (active ? colorFuerte : "-color-text-muted") + "; -fx-font-weight: " + (active ? "bold" : "normal") + ";");
        applyAccessibility(btn, "Sección " + text); return btn;
    }

    private String getDynamicGreetingText() {
        int hora = LocalTime.now().getHour();
        if (hora >= 6 && hora < 12) return "¡Buenos días!"; else if (hora >= 12 && hora < 19) return "¡Buenas tardes!"; else return "¡Buenas noches!";
    }

    private void initClock(Label lblClock, Label lblDate) {
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm"); DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", new Locale("es", "ES"));
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> { LocalDateTime now = LocalDateTime.now(); lblClock.setText(now.format(timeFmt)); lblDate.setText(now.format(dateFmt)); }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE); clock.play();
    }

    private VBox createSectionCard(String title, String sub, String imgPath, double offsetY) {
        VBox card = new VBox(0); card.setPrefSize(280, 210); card.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 12, 0, 0, 6); -fx-cursor: hand;");
        Pane imgContainer = new Pane(); imgContainer.setPrefSize(280, 130);
        try {
            InputStream is = getClass().getResourceAsStream(imgPath);
            if (is != null) {
                ImageView iv = new ImageView(new Image(is)); iv.setPreserveRatio(true); iv.setFitWidth(280); iv.setLayoutY(offsetY); 
                Rectangle clip = new Rectangle(280, 130); clip.setArcWidth(40); clip.setArcHeight(40); imgContainer.setClip(clip); imgContainer.getChildren().add(iv);
            }
        } catch(Exception e) { imgContainer.setStyle("-fx-background-color: -color-border;"); }
        
        VBox info = new VBox(3); info.setPadding(new Insets(12, 15, 12, 15));
        Label t = new Label(title); t.setStyle("-fx-font-weight: bold; -fx-font-size: 1.1em; -fx-text-fill: -color-text-main;");
        Label s = new Label(sub); s.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 0.85em;");
        
        info.getChildren().addAll(t, s); card.getChildren().addAll(imgContainer, info);
        applyAccessibility(card, "Tarjeta de acceso a: " + title);
        
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), card); scaleIn.setToX(1.03); scaleIn.setToY(1.03);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), card); scaleOut.setToX(1.0); scaleOut.setToY(1.0);
        card.setOnMouseEntered(e -> scaleIn.playFromStart()); card.setOnMouseExited(e -> scaleOut.playFromStart());
        return card;
    }

    class HexagonPolygon extends Polygon {
        HexagonPolygon(double radius, double opacity) {
            for (int i = 0; i < 6; i++) { double angle = 2 * Math.PI / 6 * i; getPoints().addAll(radius * Math.cos(angle), radius * Math.sin(angle)); }
            setFill(Color.web("#FFFFFF", opacity)); setStroke(Color.web("#FFFFFF", opacity * 1.5)); setStrokeWidth(1.2);
        }
    }

    private void abrirAgenda() {
        AgendaView agenda = new AgendaView(); root.setCenter(agenda.getView()); actualizarSeleccionMenu(btnAgenda); speak("Agenda abierta");
    }

    private void actualizarSeleccionMenu(Button botonSeleccionado) {
        Button[] botones = {btnInicio, btnAgenda, btnActividades, btnPomodoro, btnLogros, btnReinscripcion, btnAjustes};
        String colorFuerte = prefs.get("PREF_ACCENT_COLOR_" + correoActualGlobal, "#3D5A4D");
        String colorClaro = prefs.get("PREF_ACCENT_LIGHT_" + correoActualGlobal, "#E9EDC9");

        for (Button b : botones) {
            if (b == botonSeleccionado) {
                b.setStyle("-fx-background-color: " + colorClaro + "; -fx-text-fill: " + colorFuerte + "; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 12 15;");
            } else {
                b.setStyle("-fx-background-color: transparent; -fx-text-fill: -color-text-muted; -fx-font-weight: normal; -fx-padding: 12 15;");
            }
        }
    }

    public void cargarVistaActividades() { ActividadesView actividadesView = new ActividadesView(); root.setCenter(actividadesView); }
    public void cargarVistaPomodoro() { PomodoroView pomodoroView = new PomodoroView(); root.setCenter(pomodoroView); }
    public void cargarVistaLogros() { LogrosView logrosView = new LogrosView(); root.setCenter(logrosView); }
    public void cargarVistaReinscripcion() { ReinscripcionView reinscripcionView = new ReinscripcionView(); root.setCenter(reinscripcionView); }
}