package supermarket;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.io.File;
import javafx.scene.control.ScrollPane;

public class Dashboard {

    private static final String BASE = "C:\\Users\\PAL WEB\\OneDrive\\سطح المكتب\\1_1230027_1231232\\supermarket\\images";
    private static final String IMG_HOME_STORE  = BASE + "home_store.jpeg";
    private static final String IMG_INFO_LOGO   = BASE + "info_logo.jpeg";
    private static final String IMG_SUPERMARKET = BASE + "supermarket.jpeg";
    private static final String IMG_BAKERY      = BASE + "bakery.jpeg";
    private static final String IMG_INVENTORY   = BASE + "inventory.jpeg";
    private static final String IMG_SALES       = BASE + "sales.jpeg";
    private static final String IMG_REPORTS     = BASE + "chart.jpeg";

    
    
    private BorderPane root;
    private StackPane contentArea;

    private Button btnHome;
    private Button btnBlog;
    private Button btnInfo;

    public Dashboard() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a1a;");

        buildNavBar();

        contentArea = new StackPane();
        root.setCenter(contentArea);

        showHome();
    }

    public Parent getRoot() {
        return root;
    }
//bar
    private void buildNavBar() {
        HBox nav = new HBox(0);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPrefHeight(60);
        nav.setStyle(
            "-fx-background-color: #1b4332;" +
            "-fx-border-color: #2d6a4f;" +
            "-fx-border-width: 0 0 2 0;"
        );

        HBox logoBox = new HBox(10);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(0, 30, 0, 20));

        Label logoIcon = new Label("🌾");
        logoIcon.setStyle("-fx-font-size: 24px;");

        Label logoText = new Label("NISHAN");
        logoText.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f4d35e;" +
            "-fx-font-family: 'Georgia';"
        );

        logoBox.getChildren().addAll(logoIcon, logoText);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnHome = createNavButton("🏠  Home");
        btnBlog = createNavButton("📋  Blog");
        btnInfo = createNavButton("ℹ  Info");

        btnHome.setOnAction(e -> { showHome(); setActiveNav(btnHome); });
        btnBlog.setOnAction(e -> { showBlog(); setActiveNav(btnBlog); });
        btnInfo.setOnAction(e -> { showInfo(); setActiveNav(btnInfo); });

        HBox navButtons = new HBox(5, btnHome, btnBlog, btnInfo);
        navButtons.setAlignment(Pos.CENTER_RIGHT);
        navButtons.setPadding(new Insets(0, 20, 0, 0));

        nav.getChildren().addAll(logoBox, spacer, navButtons);
        root.setTop(nav);

        setActiveNav(btnHome);
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #d8f3dc;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;" +
            "-fx-background-radius: 5;"
        );
        btn.setOnMouseEntered(e -> {
            if (!btn.getStyle().contains("#f4d35e")) {
                btn.setStyle(
                    "-fx-background-color: #2d6a4f;" +
                    "-fx-text-fill: #ffffff;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10 20 10 20;" +
                    "-fx-cursor: hand;" +
                    "-fx-background-radius: 5;"
                );
            }
        });
        btn.setOnMouseExited(e -> {
            if (!btn.getStyle().contains("#f4d35e")) {
                btn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #d8f3dc;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10 20 10 20;" +
                    "-fx-cursor: hand;" +
                    "-fx-background-radius: 5;"
                );
            }
        });
        return btn;
    }

    private void setActiveNav(Button active) {
        for (Button btn : new Button[]{btnHome, btnBlog, btnInfo}) {
            btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #d8f3dc;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 5;"
            );
        }
        active.setStyle(
            "-fx-background-color: #f4d35e;" +
            "-fx-text-fill: #1b4332;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;" +
            "-fx-background-radius: 5;"
        );
    }

    // home page
    private void showHome() {
        contentArea.getChildren().clear();

        StackPane homePage = new StackPane();

        ImageView bgImage = loadImage(IMG_HOME_STORE, 1300, 700);
        bgImage.setPreserveRatio(false);
        bgImage.fitWidthProperty().bind(contentArea.widthProperty());
        bgImage.fitHeightProperty().bind(contentArea.heightProperty());

        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(contentArea.widthProperty());
        overlay.heightProperty().bind(contentArea.heightProperty());
        overlay.setFill(Color.rgb(0, 0, 0, 0.45));

        VBox textBox = new VBox(15);
        textBox.setAlignment(Pos.CENTER);

        Label mainTitle = new Label("مخبز ونيشان سوبر ماركت");
        mainTitle.setStyle(
            "-fx-font-size: 52px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f4d35e;" +
            "-fx-effect: dropshadow(gaussian, black, 10, 0.8, 0, 2);"
        );

        Label subTitle = new Label("NISHAN'S BAKERY & SUPERMARKET");
        subTitle.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-effect: dropshadow(gaussian, black, 8, 0.6, 0, 1);"
        );

        Label tagline = new Label("Baked with Love & Groceries");
        tagline.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-text-fill: #d8f3dc;" +
            "-fx-effect: dropshadow(gaussian, black, 6, 0.5, 0, 1);"
        );

        Button exploreBtn = new Button("📋  Explore Our Sections");
        exploreBtn.setStyle(
            "-fx-background-color: #f4d35e;" +
            "-fx-text-fill: #1b4332;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 30 12 30;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;"
        );
        exploreBtn.setOnAction(e -> { showBlog(); setActiveNav(btnBlog); });

        textBox.getChildren().addAll(mainTitle, subTitle, tagline, exploreBtn);
        StackPane.setAlignment(textBox, Pos.CENTER);

        homePage.getChildren().addAll(bgImage, overlay, textBox);
        contentArea.getChildren().add(homePage);
    }

//blog page 
    private void showBlog() {
        contentArea.getChildren().clear();

        VBox blogPage = new VBox(10);
        blogPage.setAlignment(Pos.TOP_CENTER);
        blogPage.setPadding(new Insets(5, 40, 0, 40));
        blogPage.setStyle("-fx-background-color: #f8f9fa;");

        Label pageTitle = new Label("Our Sections");
        pageTitle.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1b4332;"
        );

        Label pageSub = new Label("Choose a section to manage");
        pageSub.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #555555;"
        );

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        StackPane card1 = buildCard("🏪 Supermarket",  IMG_SUPERMARKET,
            "Manage all supermarket products", () -> {
                ProductPage page = new ProductPage();
                contentArea.getChildren().clear();
                contentArea.getChildren().add(page.getRoot());
            });

        StackPane card2 = buildCard("🥐 Bakery Line",  IMG_BAKERY,
            "Manage bakery production & items", () -> {
                BakeryPage page = new BakeryPage();
                contentArea.getChildren().clear();
                contentArea.getChildren().add(page.getRoot());
            });

        StackPane card3 = buildCard("🏭 Inventory",    IMG_INVENTORY,
            "Track warehouse stock & transfers", () -> {
                InventoryPage page = new InventoryPage();
                contentArea.getChildren().clear();
                contentArea.getChildren().add(page.getRoot());
            });

        StackPane card4 = buildCard("🛒 Sales",        IMG_SALES,
            "View and record sales transactions", () -> {
                SalesPage page = new SalesPage();
                contentArea.getChildren().clear();
                contentArea.getChildren().add(page.getRoot());
            });

        grid.add(card1, 0, 0);
        grid.add(card2, 1, 0);
        grid.add(card3, 0, 1);
        grid.add(card4, 1, 1);

        StackPane card5 = buildCard("📊 Reports", IMG_REPORTS,
            "Analytics, charts & advanced reports", () -> {
                ReportsPage page = new ReportsPage();
                contentArea.getChildren().clear();
                contentArea.getChildren().add(page.getRoot());
            });
        grid.add(card5, 0, 2);

        blogPage.getChildren().addAll(pageTitle, pageSub, grid);
        blogPage.setPadding(new Insets(20, 40, 40, 40));

        ScrollPane scrollPane = new ScrollPane(blogPage);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: #f8f9fa; -fx-background: #f8f9fa; -fx-border-color: transparent;");
        scrollPane.setOnScroll(event -> {
            double delta = event.getDeltaY() * 0.003;
            scrollPane.setVvalue(scrollPane.getVvalue() - delta);
        });

        contentArea.getChildren().add(scrollPane);
    }

    private StackPane buildCard(String title, String imgPath,
                                String subtitle, Runnable onClick) {
        StackPane card = new StackPane();
        card.setPrefSize(480, 230);
        card.setStyle(
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);" +
            "-fx-cursor: hand;"
        );
        ImageView img = loadImage(imgPath, 480, 230);
        img.setFitWidth(480);
        img.setFitHeight(230);
        img.setPreserveRatio(false);

        Rectangle clip = new Rectangle(480, 230);
        clip.setArcWidth(30);
        clip.setArcHeight(30);
        img.setClip(clip);

        Rectangle grad = new Rectangle(480, 230);
        grad.setArcWidth(30);
        grad.setArcHeight(30);
        grad.setFill(Color.rgb(0, 0, 0, 0.50));

        VBox textBox = new VBox(8);
        textBox.setAlignment(Pos.BOTTOM_LEFT);
        textBox.setPadding(new Insets(0, 0, 25, 25));

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-effect: dropshadow(gaussian, black, 8, 0.6, 0, 1);"
        );

        Label subLbl = new Label(subtitle);
        subLbl.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #eeeeee;"
        );

        Button enterBtn = new Button("Get Started →");
        enterBtn.setStyle(
            "-fx-background-color: #f4d35e;" +
            "-fx-text-fill: #1b4332;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20 8 20;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        );

        if (onClick != null) {
            enterBtn.setOnAction(e -> onClick.run());
            card.setOnMouseClicked(e -> onClick.run());
        }

        textBox.getChildren().addAll(titleLbl, subLbl, enterBtn);
        StackPane.setAlignment(textBox, Pos.BOTTOM_LEFT);

        card.getChildren().addAll(img, grad, textBox);

        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(27,67,50,0.6), 25, 0, 0, 8);" +
            "-fx-cursor: hand;" +
            "-fx-scale-x: 1.02;" +
            "-fx-scale-y: 1.02;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);" +
            "-fx-cursor: hand;" +
            "-fx-scale-x: 1.0;" +
            "-fx-scale-y: 1.0;"
        ));

        return card;
    }

  //info page
    private void showInfo() {
        contentArea.getChildren().clear();

        VBox infoPage = new VBox(0);
        infoPage.setAlignment(Pos.TOP_CENTER);
        infoPage.setStyle("-fx-background-color: #1b4332;");
        infoPage.prefWidthProperty().bind(contentArea.widthProperty());
        infoPage.prefHeightProperty().bind(contentArea.heightProperty());

        ImageView logoImg = loadImage(IMG_INFO_LOGO, 1400, 700);
        logoImg.setPreserveRatio(false);
        logoImg.fitWidthProperty().bind(contentArea.widthProperty());
        logoImg.setFitHeight(420);

        VBox detailsBox = new VBox(15);
        detailsBox.setAlignment(Pos.CENTER);
        detailsBox.setPadding(new Insets(40, 60, 40, 60));
        detailsBox.setStyle(
            "-fx-background-color: #1b4332;" +
            "-fx-border-color: #f4d35e;" +
            "-fx-border-width: 3 0 0 0;"
        );

        Label infoTitle = new Label("📍 About Nishan Market");
        infoTitle.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f4d35e;"
        );

        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(12);
        details.setAlignment(Pos.CENTER);

        details.add(makeDetailLabel("🏪 Business:", true),  0, 1);
        details.add(makeDetailLabel("Nishan Supermarket", false), 1, 1);

        details.add(makeDetailLabel("📍 Location:", true),  0, 2);
        details.add(makeDetailLabel("Ramallah / AL-Tira - Birzeit", false), 1, 2);

        details.add(makeDetailLabel("📞 Phone:", true),  0, 3);
        details.add(makeDetailLabel("0593191988", false), 1, 3);

        details.add(makeDetailLabel("📧 Email:", true),  0, 4);
        details.add(makeDetailLabel("nishan@gmail.com", false), 1, 4);

        detailsBox.getChildren().addAll(infoTitle, details);

        infoPage.getChildren().addAll(logoImg, detailsBox);
        contentArea.getChildren().add(infoPage);
    }
    private Label makeDetailLabel(String text, boolean isKey) {
        Label lbl = new Label(text);
        if (isKey) {
            lbl.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #f4d35e;"
            );
        } else {
            lbl.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #d8f3dc;"
            );
        }
        return lbl;
    }

    private ImageView loadImage(String absolutePath, double w, double h) {
        ImageView iv = new ImageView();
        try {
            File f = new File(absolutePath);
            if (f.exists()) {
                iv.setImage(new Image(f.toURI().toString(), w, h, true, true));
            } else {
                System.err.println("[Dashboard] Image not found: " + absolutePath);
            }
        } catch (Exception e) {
            System.err.println("[Dashboard] Could not load: " + absolutePath + " — " + e.getMessage());
        }
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        return iv;
    }
}