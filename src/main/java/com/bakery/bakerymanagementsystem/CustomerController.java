package com.bakery.bakerymanagementsystem;


import bus.AuthBUS;
import bus.CakeBUS;
import bus.OrderBUS;
import dao.ICakeDAO;
import dao.IOrderDAO;
import dao.postgres.PostgresCakeDAO;
import dao.postgres.PostgresOrderDAO;
import dto.Cake;
import dto.Customer;
import dto.Order;
import dto.OrderDetail;
import dto.OrderStatus;
import exception.BakeryException;


import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Bounds;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.stage.StageStyle;


import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


public class CustomerController {
    @FXML private FlowPane productGrid;
    @FXML private FlowPane collectionGrid;
    @FXML private StackPane pageStack;
    @FXML private VBox homePage;
    @FXML private VBox collectionPage;
    @FXML private VBox ordersPage;
    @FXML private VBox accountPage;
    @FXML private TextField accountNameField;
    @FXML private TextField accountPhoneField;
    @FXML private TextField accountEmailField;
    @FXML private Button accountEditButton;
    @FXML private Button accountSaveButton;
    @FXML private Button accountCancelButton;
    @FXML private Label accountStatusLabel;
    @FXML private VBox ordersListBox;
    @FXML private TextField searchField;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private ComboBox<String> ingredientFilter;
    @FXML private Label filterCountLabel;
    @FXML private ScrollPane mainCartScroll;
    @FXML private ScrollPane collectionCartScroll;
    @FXML private Label cartCountLabel;
    @FXML private Label cartTotalLabel;
    @FXML private VBox cartItemsBox;
    @FXML private Label collectionCartTotalLabel;
    @FXML private VBox collectionCartItemsBox;
    @FXML private Label pageTitleLabel;
    @FXML private Label welcomeLabel;
    @FXML private HBox categorySlider;
    @FXML private ScrollPane categorySliderScroll;
    @FXML private ScrollPane storefrontScroll;
    @FXML private StackPane homeBannerFrame;
    @FXML private ImageView homeBannerImage;
    @FXML private ImageView brandLogoImage;
    @FXML private ImageView heroLogoImage;
    @FXML private ImageView accountLogoImage;
    @FXML private Label homeBannerFallback;
    @FXML private StackPane welcomeOverlay;
    @FXML private ImageView welcomePosterImage;
    @FXML private Label posterPlaceholderLabel;


    private final ICakeDAO cakeDAO = new PostgresCakeDAO();
    private final IOrderDAO orderDAO = new PostgresOrderDAO();
    private final CakeBUS cakeBUS = new CakeBUS(cakeDAO);
    private final OrderBUS orderBUS = new OrderBUS(orderDAO, cakeDAO);
    private final dao.IUserDAO userDAO = new dao.postgres.PostgresUserDAO();


    private final ObservableList<Product> cart = FXCollections.observableArrayList();
    private final List<Product> products = new ArrayList<>();
    private final Map<String, Integer> productIdToCakeId = new HashMap<>();
    private String activeCategory = "All";
    private final NumberFormat money = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private final List<Image> homeBanners = new ArrayList<>();
    private int activeBannerIndex = 0;
    private Timeline bannerTimeline;
    private final List<UiOrder> uiOrders = new ArrayList<>();
    private int nextUiOrderNumber = 1;
    private String savedAccountName = "Guest Customer";
    private String savedAccountPhone = "";
    private String savedAccountEmail = "";
    private boolean accountEditMode = false;
    private double lastStableStorefrontV = 0.0;
    private double pendingStorefrontPixelOffset = Double.NaN;
    private double pendingMainCartPixelOffset = Double.NaN;
    private double pendingCollectionCartPixelOffset = Double.NaN;


    @FXML
    public void initialize() {
        money.setMaximumFractionDigits(0);
        syncAccountFromSession();
        loadProducts();
        buildCategorySlider();
        renderProducts();
        if (productGrid != null && productGrid.getParent() instanceof Region) {
            productGrid.prefWrapLengthProperty().bind(((Region) productGrid.getParent()).widthProperty());
        }
        if (collectionGrid != null && collectionGrid.getParent() instanceof Region) {
            collectionGrid.prefWrapLengthProperty().bind(((Region) collectionGrid.getParent()).widthProperty());
        }
        showHome();
        if (storefrontScroll != null) {
            storefrontScroll.setFocusTraversable(true);
            storefrontScroll.vvalueProperty().addListener((obs, oldValue, newValue) -> {
                if (newValue != null && Double.isFinite(newValue.doubleValue())) {
                    lastStableStorefrontV = newValue.doubleValue();
                }
            });
        }
        loadBrandLogos();
        loadHomeBanners();
        loadWelcomePoster();
        if (storefrontScroll != null) {
            storefrontScroll.setVisible(true);
            storefrontScroll.setManaged(true);
        }
        if (welcomeOverlay != null) {
            welcomeOverlay.setVisible(true);
            welcomeOverlay.setManaged(true);
            welcomeOverlay.setStyle("-fx-background-color: transparent;");
            welcomeOverlay.setPickOnBounds(false);
        }
        refreshCart();
        if (searchField != null) searchField.textProperty().addListener((obs, oldValue, newValue) -> renderProducts());
        if (ingredientFilter != null) {
            ingredientFilter.getItems().setAll("All ingredients", "Almond", "Banana", "Blueberry", "Butter", "Cheese", "Chocolate", "Coconut", "Coffee", "Egg", "Lemon", "Matcha", "Milk", "Oat", "Orange", "Raisin", "Red bean", "Strawberry", "Vanilla", "Wheat");
            ingredientFilter.setValue("All ingredients");
            ingredientFilter.valueProperty().addListener((obs, oldValue, newValue) -> renderProducts());
        }
        if (minPriceField != null) minPriceField.textProperty().addListener((obs, oldValue, newValue) -> renderProducts());
        if (maxPriceField != null) maxPriceField.textProperty().addListener((obs, oldValue, newValue) -> renderProducts());

        javafx.application.Platform.runLater(() -> {
            if (welcomeOverlay != null) {
                welcomeOverlay.setVisible(true);
                welcomeOverlay.setManaged(true);
                welcomeOverlay.toFront();
                if (welcomeOverlay.getParent() instanceof javafx.scene.Parent parent) {
                    parent.applyCss();
                    parent.layout();
                }
                welcomeOverlay.requestFocus();
            }
        });

    }


    private void syncAccountFromSession() {
        if (AuthBUS.currentUser != null) {
            if (AuthBUS.currentUser.getFullName() != null && !AuthBUS.currentUser.getFullName().isBlank()) {
                savedAccountName = AuthBUS.currentUser.getFullName();
            }
            if (AuthBUS.currentUser.getPhone() != null) {
                savedAccountPhone = AuthBUS.currentUser.getPhone();
            }
            if (AuthBUS.currentUser.getEmail() != null && !AuthBUS.currentUser.getEmail().isBlank()) {
                savedAccountEmail = AuthBUS.currentUser.getEmail();
            } else if (savedAccountEmail == null || savedAccountEmail.isBlank() || savedAccountEmail.startsWith("Points:")) {
                String username = AuthBUS.currentUser.getUsername();
                savedAccountEmail = (username != null && !username.isBlank())
                        ? (username.contains("@") ? username : username.toLowerCase(Locale.ROOT) + "@lvtmaison.com")
                        : "customer@lvtmaison.com";
            }
        }
    }


    private void loadBrandLogos() {
        URL logoUrl = firstExistingResource(
                "/com/bakery/bakerymanagementsystem/images/lvt-maison-logo.png",
                "/images/lvt-maison-logo.png"
        );
        if (logoUrl == null) {
            logoUrl = findImageOnDisk("lvt-maison-logo", ".png");
        }
        if (logoUrl == null) {
            System.err.println("LVT Maison logo not found. Place lvt-maison-logo.png in " +
                    "src/main/resources/com/bakery/bakerymanagementsystem/images/");
            return;
        }


        try {
            Image logo = new Image(logoUrl.toExternalForm(), false);
            if (logo.isError()) {
                System.err.println("LVT Maison logo failed to load: " + logo.getException());
                return;
            }
            for (ImageView view : Arrays.asList(brandLogoImage, heroLogoImage, accountLogoImage)) {
                if (view != null) {
                    view.setImage(logo);
                    view.setPreserveRatio(true);
                    view.setSmooth(true);
                }
            }
        } catch (RuntimeException ex) {
            System.err.println("Could not load LVT Maison logo: " + ex.getMessage());
        }
    }


    private void loadWelcomePoster() {
        if (welcomePosterImage == null || welcomeOverlay == null) return;

        welcomePosterImage.setPreserveRatio(true);
        welcomePosterImage.setSmooth(true);
        welcomePosterImage.fitWidthProperty().unbind();
        welcomePosterImage.fitHeightProperty().unbind();
        welcomePosterImage.setFitWidth(620);
        welcomePosterImage.setFitHeight(450);


        URL posterUrl = firstExistingResource(
                "/com/bakery/bakerymanagementsystem/images/welcome-poster.png",
                "/com/bakery/bakerymanagementsystem/images/welcome-poster.jpg",
                "/com/bakery/bakerymanagementsystem/images/banners/banner-01.jpg",
                "/com/bakery/bakerymanagementsystem/images/banners/banner-01.png"
        );
        if (posterUrl == null) {
            posterUrl = findImageOnDisk("welcome-poster", ".png", ".jpg", ".jpeg");
            if (posterUrl == null) posterUrl = findImageOnDisk("banner-01", ".jpg", ".png", ".jpeg");
        }


        if (posterUrl != null) {
            Image poster = new Image(posterUrl.toExternalForm(), true);
            poster.errorProperty().addListener((obs, wasError, isError) -> {
                if (isError) System.err.println("Welcome poster failed to load: " + poster.getException());
            });
            welcomePosterImage.setImage(poster);
            if (posterPlaceholderLabel != null) {
                posterPlaceholderLabel.setVisible(false);
                posterPlaceholderLabel.setManaged(false);
            }
        } else {
            welcomePosterImage.setImage(null);
            if (posterPlaceholderLabel != null) {
                posterPlaceholderLabel.setText("LVT MAISON");
                posterPlaceholderLabel.setVisible(true);
                posterPlaceholderLabel.setManaged(true);
            }
        }
    }


    private void loadHomeBanners() {
        if (homeBannerImage == null || homeBannerFrame == null) return;


        homeBannerImage.setPreserveRatio(true);
        homeBannerImage.setSmooth(true);
        homeBannerImage.fitWidthProperty().bind(homeBannerFrame.widthProperty());
        homeBannerImage.fitHeightProperty().bind(homeBannerFrame.heightProperty());


        for (int i = 1; i <= 5; i++) {
            String fileName = String.format(Locale.ROOT, "banner-%02d", i);
            URL bannerUrl = firstExistingResource(
                    "/com/bakery/bakerymanagementsystem/images/banners/" + fileName + ".jpg",
                    "/com/bakery/bakerymanagementsystem/images/banners/" + fileName + ".jpeg",
                    "/com/bakery/bakerymanagementsystem/images/banners/" + fileName + ".png"
            );
            if (bannerUrl == null) {
                bannerUrl = findImageOnDisk(fileName, ".jpg", ".jpeg", ".png");
            }
            if (bannerUrl != null) {
                Image banner = new Image(bannerUrl.toExternalForm(), true);
                banner.errorProperty().addListener((obs, wasError, isError) -> {
                    if (isError) System.err.println("Home banner failed to load: " + banner.getException());
                });
                homeBanners.add(banner);
            }
        }


        if (homeBanners.isEmpty()) {
            homeBannerImage.setImage(null);
            if (homeBannerFallback != null) {
                homeBannerFallback.setVisible(true);
                homeBannerFallback.setManaged(true);
            }
            return;
        }


        if (homeBannerFallback != null) {
            homeBannerFallback.setVisible(false);
            homeBannerFallback.setManaged(false);
        }
        showBanner(0);


        if (homeBanners.size() > 1) {
            bannerTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
                activeBannerIndex = (activeBannerIndex + 1) % homeBanners.size();
                showBanner(activeBannerIndex);
            }));
            bannerTimeline.setCycleCount(Timeline.INDEFINITE);
            bannerTimeline.play();
        }
    }


    private void showBanner(int index) {
        if (homeBannerImage != null && !homeBanners.isEmpty()) {
            activeBannerIndex = Math.floorMod(index, homeBanners.size());
            homeBannerImage.setImage(homeBanners.get(activeBannerIndex));
        }
    }


    private URL findImageOnDisk(String baseName, String... extensions) {
        Path project = Paths.get(System.getProperty("user.dir"));
        Path[] folders = {
                project.resolve("src/main/resources/com/bakery/bakerymanagementsystem/images"),
                project.resolve("src/main/java/com/bakery/bakerymanagementsystem/images"),
                project.resolve("src/main/resources/images"),
                project.resolve("images"),
                project.resolve("src/main/resources/com/bakery/bakerymanagementsystem/images/banners"),
                project.resolve("src/main/java/com/bakery/bakerymanagementsystem/images/banners"),
                project.resolve("src/main/resources/com/bakery/bakerymanagementsystem/images"),
                project.resolve("src/main/java/com/bakery/bakerymanagementsystem/images")
        };
        for (Path folder : folders) {
            for (String extension : extensions) {
                Path candidate = folder.resolve(baseName + extension);
                if (Files.isRegularFile(candidate)) {
                    try { return candidate.toUri().toURL(); }
                    catch (Exception ignored) { }
                }
            }
        }
        return null;
    }


    private URL firstExistingResource(String... paths) {
        for (String path : paths) {
            URL url = getClass().getResource(path);
            if (url != null) return url;
        }
        return null;
    }


    @FXML private void enterMaison() {
        if (welcomeOverlay != null) {
            welcomeOverlay.setVisible(false);
            welcomeOverlay.setManaged(false);
        }
        if (storefrontScroll != null) {
            storefrontScroll.setVisible(true);
            storefrontScroll.setManaged(true);
        }
    }


    private void buildCategorySlider() {
        if (categorySlider == null) return;
        categorySlider.getChildren().clear();
        String[][] categories = {
                {"All", "All pastries", "33 SIGNATURE TREATS", "M101"},
                {"Sponge Cake", "Sponge cakes", "6 DELICATE SLICES", "M101"},
                {"Cheesecake", "Cheesecakes", "5 CREAMY FAVOURITES", "M201"},
                {"Croissant", "Croissants", "5 FLAKY CLASSICS", "M301"},
                {"Milk Bread", "Milk breads", "5 SOFT & FRESH", "M401"},
                {"Cookies", "Cookies", "4 LITTLE INDULGENCES", "M501"},
                {"Muffins", "Muffins", "4 BAKED TREATS", "M601"},
                {"Tarts", "Tarts", "4 ELEGANT TARTS", "M701"}
        };
        for (String[] data : categories) {
            VBox tile = new VBox(5);
            tile.getStyleClass().add("category-tile");
            tile.setPrefWidth(145);
            tile.setMinWidth(145);
            tile.setMaxWidth(145);
            StackPane photo = new StackPane();
            photo.getStyleClass().add("category-tile-photo");
            photo.setPrefSize(133, 78);
            ImageView image = new ImageView();
            image.setFitWidth(133);
            image.setFitHeight(78);
            image.setPreserveRatio(false);
            URL imageUrl = findProductImage(data[3]);
            if (imageUrl != null) {
                Image loaded = new Image(imageUrl.toExternalForm(), 133, 78, false, true, true);
                if (!loaded.isError()) image.setImage(loaded);
            }
            if (image.getImage() != null) photo.getChildren().add(image);
            else {
                Label fallback = new Label("✦  LVT MAISON");
                fallback.getStyleClass().add("category-tile-fallback");
                photo.getChildren().add(fallback);
            }
            Label name = new Label(data[1]);
            name.getStyleClass().add("category-tile-name");
            Label note = new Label(data[2]);
            note.getStyleClass().add("category-tile-note");
            tile.getChildren().addAll(photo, name, note);
            tile.setOnMouseClicked(event -> {
                activeCategory = data[0];
                if (pageTitleLabel != null) pageTitleLabel.setText(data[0].equals("All") ? "Our Pâtisserie" : data[1]);
                renderProducts();
            });
            categorySlider.getChildren().add(tile);
        }
    }


    private void loadProducts() {
        products.clear();
        productIdToCakeId.clear();


        List<Cake> dbCakes = cakeBUS.getMenu();
        if (dbCakes != null && !dbCakes.isEmpty()) {
            Pattern codePattern = Pattern.compile("\\b(M\\d{3})\\b", Pattern.CASE_INSENSITIVE);
            for (int i = 0; i < dbCakes.size(); i++) {
                Cake c = dbCakes.get(i);
                String code = extractProductCode(c, i, codePattern);
                products.add(new Product(code, c.getName(), c.getCategory(), (int) Math.round(c.getPrice())));
                productIdToCakeId.put(code, c.getId());
            }
            return;
        }


        add("M101","Vanilla Sponge Cake Slice","Sponge Cake","35,000");
        add("M102","Chocolate Sponge Cake Slice","Sponge Cake","38,000");
        add("M103","Matcha Sponge Cake Slice","Sponge Cake","42,000");
        add("M104","Strawberry Sponge Cake Slice","Sponge Cake","42,000");
        add("M105","Coffee Sponge Cake Slice","Sponge Cake","40,000");
        add("M106","Orange Sponge Cake Slice","Sponge Cake","38,000");
        add("M201","Classic Cheesecake Slice","Cheesecake","40,000");
        add("M202","Blueberry Cheesecake Slice","Cheesecake","45,000");
        add("M203","Matcha Cheesecake Slice","Cheesecake","45,000");
        add("M204","Oreo Cheesecake Slice","Cheesecake","45,000");
        add("M205","Strawberry Cheesecake Slice","Cheesecake","45,000");
        add("M301","Butter Croissant","Croissant","32,000");
        add("M302","Almond Croissant","Croissant","42,000");
        add("M303","Chocolate Croissant","Croissant","38,000");
        add("M304","Cheese Croissant","Croissant","38,000");
        add("M305","Matcha Croissant","Croissant","40,000");
        add("M401","Plain Milk Bread","Milk Bread","25,000");
        add("M402","Cheese Milk Bread","Milk Bread","32,000");
        add("M403","Red Bean Milk Bread","Milk Bread","32,000");
        add("M404","Coconut Milk Bread","Milk Bread","30,000");
        add("M405","Raisin Milk Bread","Milk Bread","30,000");
        add("M501","Chocolate Chip Cookie","Cookies","15,000");
        add("M502","Oatmeal Raisin Cookie","Cookies","15,000");
        add("M503","Matcha White Chocolate Cookie","Cookies","18,000");
        add("M504","Double Chocolate Cookie","Cookies","18,000");
        add("M601","Blueberry Muffin","Muffins","28,000");
        add("M602","Chocolate Chip Muffin","Muffins","25,000");
        add("M603","Banana Muffin","Muffins","25,000");
        add("M604","Lemon Muffin","Muffins","25,000");
        add("M701","Egg Custard Tart","Tarts","25,000");
        add("M702","Lemon Curd Tart","Tarts","30,000");
        add("M703","Strawberry Cream Tart","Tarts","35,000");
        add("M704","Chocolate Ganache Tart","Tarts","35,000");
    }


    private String extractProductCode(Cake cake, int index, Pattern codePattern) {
        String source = (cake.getImagePath() != null ? cake.getImagePath() + " " : "")
                + (cake.getDescription() != null ? cake.getDescription() : "");
        Matcher m = codePattern.matcher(source);
        if (m.find()) {
            return m.group(1).toUpperCase(Locale.ROOT);
        }
        return "C" + String.format(Locale.ROOT, "%03d", cake.getId() > 0 ? cake.getId() : index + 1);
    }


    private int resolveCakeId(Product product) {
        Integer mapped = productIdToCakeId.get(product.id);
        if (mapped != null) return mapped;
        Cake byCode = cakeBUS.getCakeByCode(product.id);
        return byCode != null ? byCode.getId() : -1;
    }


    private void add(String id, String name, String category, String price) {
        products.add(new Product(id, name, category, Integer.parseInt(price.replace(",", ""))));
    }


    @FXML private void showHome() {
        if (pageStack != null) {
            homePage.setVisible(true); homePage.setManaged(true);
            collectionPage.setVisible(false); collectionPage.setManaged(false);
            ordersPage.setVisible(false); ordersPage.setManaged(false);
            accountPage.setVisible(false); accountPage.setManaged(false);
        }
        if (storefrontScroll != null) storefrontScroll.setVvalue(0);
    }


    @FXML private void showCollection() {
        activeCategory = "All";
        if (pageStack != null) {
            homePage.setVisible(false); homePage.setManaged(false);
            collectionPage.setVisible(true); collectionPage.setManaged(true);
            ordersPage.setVisible(false); ordersPage.setManaged(false);
            accountPage.setVisible(false); accountPage.setManaged(false);
        }
        renderProducts();
        if (storefrontScroll != null) storefrontScroll.setVvalue(0);
    }


    @FXML private void showAll() { activeCategory = "All"; pageTitleLabel.setText("Our Pâtisserie"); renderProducts(); }
    @FXML private void showSponge() { setCategory("Sponge Cake"); }
    @FXML private void showCheesecake() { setCategory("Cheesecake"); }
    @FXML private void showCroissant() { setCategory("Croissant"); }
    @FXML private void showBread() { setCategory("Milk Bread"); }
    @FXML private void showCookies() { setCategory("Cookies"); }
    @FXML private void showMuffins() { setCategory("Muffins"); }
    @FXML private void showTarts() { setCategory("Tarts"); }


    private void setCategory(String category) {
        activeCategory = category;
        pageTitleLabel.setText(category);
        renderProducts();
    }


    private void renderProducts() {
        if (productGrid == null) return;
        productGrid.getChildren().clear();
        if (collectionGrid != null) collectionGrid.getChildren().clear();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        long minPrice = readPriceFilter(minPriceField, 0L);
        long maxPrice = readPriceFilter(maxPriceField, Long.MAX_VALUE);
        String ingredient = ingredientFilter == null || ingredientFilter.getValue() == null
                ? "All ingredients" : ingredientFilter.getValue();


        List<Product> filtered = products.stream()
                .filter(p -> activeCategory.equals("All") || p.category.equalsIgnoreCase(activeCategory))
                .filter(p -> query.isEmpty() || p.name.toLowerCase(Locale.ROOT).contains(query) || p.id.toLowerCase(Locale.ROOT).contains(query))
                .filter(p -> p.price >= minPrice && p.price <= maxPrice)
                .filter(p -> ingredient.equals("All ingredients") || productInfoFor(p.id).ingredients.toLowerCase(Locale.ROOT).contains(ingredient.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        if (filterCountLabel != null) filterCountLabel.setText(filtered.size() + " / " + products.size() + " pastries");


        for (Product product : filtered) {
            productGrid.getChildren().add(createProductCard(product));
            if (collectionGrid != null) collectionGrid.getChildren().add(createProductCard(product));
        }
        if (filtered.isEmpty()) {
            Label empty = new Label("No pastries found. Try another search.");
            empty.getStyleClass().add("empty-label");
            productGrid.getChildren().add(empty);
            if (collectionGrid != null) collectionGrid.getChildren().add(new Label("No pastries found. Try another search."));
        }
    }


    private long readPriceFilter(TextField field, long fallback) {
        if (field == null || field.getText() == null || field.getText().trim().isEmpty()) return fallback;
        try {
            String digits = field.getText().replaceAll("[^0-9]", "");
            return digits.isEmpty() ? fallback : Long.parseLong(digits);
        } catch (NumberFormatException ex) { return fallback; }
    }


    @FXML private void resetFilters() {
        if (searchField != null) searchField.clear();
        if (ingredientFilter != null) ingredientFilter.setValue("All ingredients");
        if (minPriceField != null) minPriceField.clear();
        if (maxPriceField != null) maxPriceField.clear();
        activeCategory = "All";
        if (pageTitleLabel != null) pageTitleLabel.setText("All Signature Pastries");
        renderProducts();
    }


    private VBox createProductCard(Product product) {
        VBox card = new VBox(9);
        card.getStyleClass().add("product-card");
        card.setPrefWidth(220);
        card.setMaxWidth(220);


        StackPane imageFrame = new StackPane();
        imageFrame.getStyleClass().add("product-image-frame");
        imageFrame.setPrefSize(200, 138);
        ImageView imageView = new ImageView();
        imageView.setFitWidth(200);
        imageView.setFitHeight(138);
        imageView.setPreserveRatio(false);
        URL imageUrl = findProductImage(product.id);
        if (imageUrl != null) {
            try {
                Image image = new Image(imageUrl.toExternalForm(), false);
                if (!image.isError()) imageView.setImage(image);
            } catch (Exception ex) {
                System.err.println("Could not load product image for " + product.id + ": " + ex.getMessage());
            }
        }
        if (imageView.getImage() == null) {
            VBox placeholder = new VBox(5);
            placeholder.setAlignment(javafx.geometry.Pos.CENTER);
            Label icon = new Label("✦");
            icon.getStyleClass().add("placeholder-icon");
            Label text = new Label("ADD PRODUCT PHOTO");
            text.getStyleClass().add("placeholder-text");
            Label code = new Label(product.id);
            code.getStyleClass().add("placeholder-code");
            placeholder.getChildren().addAll(icon, text, code);
            imageFrame.getChildren().add(placeholder);
        } else imageFrame.getChildren().add(imageView);


        Label category = new Label(product.category.toUpperCase(Locale.ROOT));
        category.getStyleClass().add("product-category");
        Label name = new Label(product.name);
        name.getStyleClass().add("product-name");
        name.setWrapText(true);
        Label code = new Label(product.id);
        code.getStyleClass().add("product-code");
        Label price = new Label("₫" + money.format(product.price));
        price.getStyleClass().add("product-price");
        Button addButton = new Button("ADD TO BAG  +");
        addButton.getStyleClass().add("add-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> addToCart(product, 1, addButton));


        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(event -> showProductDetails(product));
        addButton.addEventFilter(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);


        card.getChildren().addAll(imageFrame, category, name, code, price, addButton);
        return card;
    }


    private void showProductDetails(Product product) {
        final double pagePositionBeforeDialog = scrollPixelOffset(storefrontScroll);
        ProductInfo info = productInfoFor(product.id);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("LVT Maison | Product Details");
        dialog.setHeaderText("A CLOSER LOOK AT YOUR LITTLE TREAT");
        prepareMaisonDialog(dialog);
        dialog.getDialogPane().setPrefWidth(700);
        dialog.getDialogPane().setPrefHeight(455);


        HBox layout = new HBox(22);
        layout.setPadding(new Insets(20, 24, 20, 24));
        layout.setAlignment(javafx.geometry.Pos.TOP_LEFT);


        StackPane photoFrame = new StackPane();
        photoFrame.setMinSize(245, 285);
        photoFrame.setPrefSize(245, 285);
        photoFrame.setMaxSize(245, 285);
        photoFrame.getStyleClass().add("detail-photo-frame");
        photoFrame.setStyle("-fx-background-color: #EFE3D2; -fx-background-radius: 4px; -fx-border-color: #DCC7A9;");
        URL imageUrl = findProductImage(product.id);
        if (imageUrl != null) {
            ImageView detailImage = new ImageView(new Image(imageUrl.toExternalForm(), true));
            detailImage.setFitWidth(235);
            detailImage.setFitHeight(275);
            detailImage.setPreserveRatio(true);
            detailImage.setSmooth(true);
            photoFrame.getChildren().add(detailImage);
        } else {
            Label placeholder = new Label("LVT MAISON\n" + product.id);
            placeholder.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 18px; -fx-text-fill: #8B7254;");
            photoFrame.getChildren().add(placeholder);
        }


        VBox details = new VBox(9);
        details.setPrefWidth(390);
        details.getStyleClass().add("detail-copy");
        Label category = new Label(product.category.toUpperCase(Locale.ROOT) + "  ·  " + product.id);
        category.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952; -fx-letter-spacing: 1px;");
        Label name = new Label(product.name);
        name.setWrapText(true);
        name.getStyleClass().add("detail-product-name");
        Label price = new Label("₫" + money.format(product.price) + " / serving");
        price.getStyleClass().add("detail-product-price");
        Label description = new Label(info.description);
        description.setWrapText(true);
        description.getStyleClass().add("detail-description");
        Label ingredientsHeading = new Label("INGREDIENTS");
        ingredientsHeading.getStyleClass().add("detail-section-heading");
        Label ingredients = new Label(info.ingredients);
        ingredients.setWrapText(true);
        ingredients.getStyleClass().add("detail-body-copy");
        Label allergenHeading = new Label("POTENTIAL ALLERGENS");
        allergenHeading.getStyleClass().add("detail-section-heading");
        Label allergens = new Label(info.allergens);
        allergens.setWrapText(true);
        allergens.getStyleClass().add("detail-allergens");
        Spinner<Integer> quantity = new Spinner<>(1, 99, 1);
        quantity.setEditable(true);
        quantity.setPrefWidth(85);
        HBox quantityRow = new HBox(10, new Label("QUANTITY"), quantity);
        quantityRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        quantityRow.getChildren().get(0).setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952;");


        VBox detailText = new VBox(9, category, name, price, description, new Separator(),
                ingredientsHeading, ingredients, allergenHeading, allergens, quantityRow);
        detailText.getStyleClass().add("detail-text-panel");
        ScrollPane detailScroll = new ScrollPane(detailText);
        detailScroll.setFitToWidth(true);
        detailScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        detailScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        detailScroll.getStyleClass().add("detail-scroll");
        details.getChildren().add(detailScroll);
        VBox.setVgrow(detailScroll, Priority.ALWAYS);
        layout.getChildren().addAll(photoFrame, details);
        dialog.getDialogPane().setContent(layout);


        ButtonType addType = new ButtonType("ADD TO BAG  ✦", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CLOSE);
        Node addButton = dialog.getDialogPane().lookupButton(addType);
        Point2D[] detailBurstPoint = {null};
        if (addButton != null) {
            addButton.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                Point2D screen = addButton.localToScreen(addButton.getBoundsInLocal().getWidth() / 2.0,
                        addButton.getBoundsInLocal().getHeight() / 2.0);
                if (screen != null && productGrid.getScene() != null
                        && productGrid.getScene().getRoot() instanceof StackPane) {
                    detailBurstPoint[0] = ((StackPane) productGrid.getScene().getRoot()).screenToLocal(screen);
                }
            });
        }
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == addType) {
            int selectedQuantity;
            try { selectedQuantity = Math.max(1, quantity.getValue()); }
            catch (Exception ex) { selectedQuantity = 1; }
            addToCart(product, selectedQuantity, addButton, detailBurstPoint[0]);
        }
        restoreStorefrontPositionAfterDialog(pagePositionBeforeDialog);
    }


    private void restoreStorefrontPositionAfterDialog(double pixelOffset) {
        if (storefrontScroll == null) return;
        Platform.runLater(() -> Platform.runLater(() -> Platform.runLater(() -> {
            storefrontScroll.requestFocus();
            restoreScrollPixelOffset(storefrontScroll, pixelOffset);
            lastStableStorefrontV = storefrontScroll.getVvalue();
        })));
    }


    private ProductInfo productInfoFor(String id) {
        int cakeId = productIdToCakeId.getOrDefault(id, -1);
        if (cakeId > 0) {
            Cake dbCake = cakeBUS.getProductDetails(cakeId);
            if (dbCake != null && dbCake.getIngredients() != null && !dbCake.getIngredients().isEmpty()) {
                String ingText = String.join(", ", dbCake.getIngredients());
                String descText = (dbCake.getDescription() != null && !dbCake.getDescription().isBlank()
                        && !dbCake.getDescription().startsWith("Code: "))
                        ? dbCake.getDescription()
                        : defaultInfoByCode(id).description;
                return new ProductInfo(descText, ingText, defaultInfoByCode(id).allergens);
            }
        }
        return defaultInfoByCode(id);
    }


    private ProductInfo defaultInfoByCode(String id) {
        switch (id) {
            case "M101": return new ProductInfo("A soft vanilla sponge with a light, delicate crumb and gentle sweetness.", "Wheat flour, eggs, sugar, butter, milk, vanilla extract, baking powder.", "Wheat, egg, milk.");
            case "M102": return new ProductInfo("Moist chocolate sponge layered with a smooth cocoa finish.", "Wheat flour, eggs, sugar, cocoa powder, butter, milk, dark chocolate.", "Wheat, egg, milk, soy (if present in chocolate).");
            case "M103": return new ProductInfo("A tender sponge with fragrant matcha and a mellow, creamy finish.", "Wheat flour, eggs, sugar, butter, milk, matcha powder, cream.", "Wheat, egg, milk.");
            case "M104": return new ProductInfo("Light sponge paired with sweet strawberry notes.", "Wheat flour, eggs, sugar, butter, milk, strawberries, cream, strawberry jam.", "Wheat, egg, milk.");
            case "M105": return new ProductInfo("Aromatic coffee sponge with a soft and balanced finish.", "Wheat flour, eggs, sugar, butter, milk, coffee extract, cream.", "Wheat, egg, milk.");
            case "M106": return new ProductInfo("Bright orange flavour in a soft, buttery sponge.", "Wheat flour, eggs, sugar, butter, milk, orange zest, orange juice.", "Wheat, egg, milk.");
            case "M201": return new ProductInfo("Classic baked cheesecake with a rich, smooth centre and biscuit base.", "Cream cheese, wheat biscuits, butter, sugar, eggs, cream, vanilla.", "Milk, wheat, egg.");
            case "M202": return new ProductInfo("Creamy cheesecake finished with a fruity blueberry topping.", "Cream cheese, wheat biscuits, butter, sugar, eggs, cream, blueberries.", "Milk, wheat, egg.");
            case "M203": return new ProductInfo("Silky cheesecake with earthy matcha notes.", "Cream cheese, wheat biscuits, butter, sugar, eggs, cream, matcha powder.", "Milk, wheat, egg.");
            case "M204": return new ProductInfo("Creamy cheesecake with a chocolate cookie crumb and crunch.", "Cream cheese, chocolate sandwich cookies, butter, sugar, eggs, cream.", "Milk, wheat, egg, soy (depending on cookies).");
            case "M205": return new ProductInfo("Smooth cheesecake topped with sweet strawberry flavour.", "Cream cheese, wheat biscuits, butter, sugar, eggs, cream, strawberries.", "Milk, wheat, egg.");
            case "M301": return new ProductInfo("A classic laminated pastry with a crisp, golden outside and buttery layers.", "Wheat flour, butter, water, milk, yeast, sugar, salt.", "Wheat, milk.");
            case "M302": return new ProductInfo("Flaky butter pastry filled and topped with fragrant almond cream.", "Wheat flour, butter, milk, yeast, sugar, almond flour, eggs.", "Wheat, milk, almond, egg.");
            case "M303": return new ProductInfo("Golden croissant with a rich chocolate filling.", "Wheat flour, butter, milk, yeast, sugar, dark chocolate.", "Wheat, milk, soy (if present in chocolate).");
            case "M304": return new ProductInfo("A savoury-sweet croissant with a melted cheese centre.", "Wheat flour, butter, milk, yeast, sugar, cheese, salt.", "Wheat, milk.");
            case "M305": return new ProductInfo("Buttery laminated pastry with a fragrant matcha finish.", "Wheat flour, butter, milk, yeast, sugar, matcha powder, white chocolate (optional).", "Wheat, milk, soy (if present in chocolate).");
            case "M401": return new ProductInfo("Soft, gently sweet milk bread with a pillowy texture.", "Wheat flour, milk, butter, sugar, yeast, eggs, salt.", "Wheat, milk, egg.");
            case "M402": return new ProductInfo("Tender milk bread with a savoury cheese filling.", "Wheat flour, milk, butter, sugar, yeast, eggs, cheese, salt.", "Wheat, milk, egg.");
            case "M403": return new ProductInfo("Soft milk bread filled with lightly sweet red bean paste.", "Wheat flour, milk, butter, sugar, yeast, eggs, red beans, salt.", "Wheat, milk, egg.");
            case "M404": return new ProductInfo("Fluffy milk bread with a delicate coconut aroma.", "Wheat flour, milk, butter, sugar, yeast, eggs, coconut, salt.", "Wheat, milk, egg.");
            case "M405": return new ProductInfo("Soft milk bread with sweet raisins in every bite.", "Wheat flour, milk, butter, sugar, yeast, eggs, raisins, salt.", "Wheat, milk, egg.");
            case "M501": return new ProductInfo("A classic buttery cookie dotted with chocolate chips.", "Wheat flour, butter, brown sugar, white sugar, eggs, chocolate chips, vanilla.", "Wheat, milk, egg, soy (if present in chocolate).");
            case "M502": return new ProductInfo("A hearty cookie with oats and naturally sweet raisins.", "Wheat flour, rolled oats, butter, brown sugar, eggs, raisins, cinnamon.", "Wheat, milk, egg; oats may contain traces of gluten.");
            case "M503": return new ProductInfo("Earthy matcha cookie balanced with creamy white chocolate.", "Wheat flour, butter, sugar, eggs, matcha powder, white chocolate.", "Wheat, milk, egg, soy (if present in chocolate).");
            case "M504": return new ProductInfo("A rich cocoa cookie with an extra chocolate finish.", "Wheat flour, butter, sugar, eggs, cocoa powder, dark chocolate, chocolate chips.", "Wheat, milk, egg, soy (if present in chocolate).");
            case "M601": return new ProductInfo("A soft muffin filled with juicy blueberry flavour.", "Wheat flour, blueberries, sugar, eggs, milk, butter, baking powder.", "Wheat, egg, milk.");
            case "M602": return new ProductInfo("A tender muffin with generous chocolate chips.", "Wheat flour, sugar, eggs, milk, butter, chocolate chips, baking powder.", "Wheat, egg, milk, soy (if present in chocolate).");
            case "M603": return new ProductInfo("A moist banana muffin with a naturally sweet aroma.", "Wheat flour, ripe bananas, sugar, eggs, milk, butter, baking powder.", "Wheat, egg, milk.");
            case "M604": return new ProductInfo("A bright lemon muffin with a soft crumb and citrus fragrance.", "Wheat flour, lemon zest, lemon juice, sugar, eggs, milk, butter, baking powder.", "Wheat, egg, milk.");
            case "M701": return new ProductInfo("A crisp pastry shell filled with smooth, gently caramelised egg custard.", "Wheat flour, butter, eggs, milk, cream, sugar, vanilla.", "Wheat, egg, milk.");
            case "M702": return new ProductInfo("A buttery tart shell filled with tangy lemon curd.", "Wheat flour, butter, eggs, sugar, lemon juice, lemon zest.", "Wheat, egg, milk.");
            case "M703": return new ProductInfo("A delicate tart with fresh strawberry and a creamy filling.", "Wheat flour, butter, eggs, sugar, strawberries, cream, custard.", "Wheat, egg, milk.");
            case "M704": return new ProductInfo("A crisp tart shell filled with smooth, rich chocolate ganache.", "Wheat flour, butter, eggs, sugar, dark chocolate, cream.", "Wheat, egg, milk, soy (if present in chocolate).");
            default: return new ProductInfo("A freshly prepared LVT Maison treat.", "Please ask our team for the current ingredient list.", "Please confirm with our team before ordering.");
        }
    }


    private static class ProductInfo {
        final String description;
        final String ingredients;
        final String allergens;
        ProductInfo(String description, String ingredients, String allergens) {
            this.description = description;
            this.ingredients = ingredients;
            this.allergens = allergens;
        }
    }


    private URL findProductImage(String productId) {
        String resourceFolder = "/com/bakery/bakerymanagementsystem/images/products/";
        String[] extensions = {".jpg", ".jpeg", ".png", ".JPG", ".JPEG", ".PNG"};


        for (String extension : extensions) {
            URL exact = getClass().getResource(resourceFolder + productId + extension);
            if (exact != null) return exact;
        }


        URL folderUrl = getClass().getResource(resourceFolder);
        if (folderUrl != null && "file".equalsIgnoreCase(folderUrl.getProtocol())) {
            try {
                URL found = findMatchingFile(Paths.get(folderUrl.toURI()), productId);
                if (found != null) return found;
            } catch (Exception ignored) { }
        }


        Path project = Paths.get(System.getProperty("user.dir"));
        List<Path> possibleFolders = Arrays.asList(
                project.resolve("src/main/resources/com/bakery/bakerymanagementsystem/images/products"),
                project.resolve("src/main/java/com/bakery/bakerymanagementsystem/images/products"),
                project.resolve("src/main/resources/images/products"),
                project.resolve("images/products"),
                project.resolve("src/main/resources/com/bakery/bakerymanagementsystem/images"),
                project.resolve("src/main/java/com/bakery/bakerymanagementsystem/images")
        );


        for (Path folder : possibleFolders) {
            URL found = findMatchingFile(folder, productId);
            if (found != null) return found;
        }


        System.err.println("Product image not found for " + productId
                + ". Expected it in images/products with a filename starting with " + productId);
        return null;
    }


    private URL findMatchingFile(Path folder, String productId) {
        if (folder == null || !Files.isDirectory(folder)) return null;
        try (java.util.stream.Stream<Path> files = Files.list(folder)) {
            Optional<Path> match = files
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String filename = path.getFileName().toString().toLowerCase(Locale.ROOT);
                        boolean supported = filename.endsWith(".jpg")
                                || filename.endsWith(".jpeg")
                                || filename.endsWith(".png");
                        return supported && filename.startsWith(productId.toLowerCase(Locale.ROOT));
                    })
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().length()))
                    .findFirst();
            return match.map(path -> {
                try { return path.toUri().toURL(); }
                catch (Exception ignored) { return null; }
            }).orElse(null);
        } catch (Exception ex) {
            System.err.println("Could not scan image folder " + folder + ": " + ex.getMessage());
            return null;
        }
    }


    private void prepareMaisonDialog(Dialog<?> dialog) {
        String headingText = dialog.getDialogPane().getHeaderText();
        String heading = (headingText == null || headingText.trim().isEmpty())
                ? "A LITTLE MOMENT AT THE MAISON" : headingText;


        dialog.initStyle(StageStyle.TRANSPARENT);
        if (productGrid != null && productGrid.getScene() != null
                && productGrid.getScene().getWindow() != null) {
            dialog.initOwner(productGrid.getScene().getWindow());
        }
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);


        DialogPane pane = dialog.getDialogPane();
        URL maisonStyles = CustomerController.class.getResource("customer.css");
        if (maisonStyles != null && !pane.getStylesheets().contains(maisonStyles.toExternalForm())) {
            pane.getStylesheets().add(maisonStyles.toExternalForm());
        }
        pane.getStyleClass().add("maison-dialog");
        pane.setGraphic(null);
        pane.setHeaderText(null);


        Label brand = new Label("LVT  ·  MAISON PÂTISSERIE");
        brand.getStyleClass().add("maison-dialog-brand");
        Label title = new Label(heading);
        title.getStyleClass().add("maison-dialog-heading");
        VBox customHeader = new VBox(7, brand, title);
        customHeader.getStyleClass().add("maison-dialog-header");
        customHeader.setPadding(new Insets(17, 24, 17, 24));
        customHeader.setStyle("-fx-background-color: #3A1118; -fx-background-radius: 12px 12px 0 0; "
                + "-fx-border-color: transparent transparent #B99A6B transparent; -fx-border-width: 0 0 1px 0;");
        brand.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 9px; -fx-font-weight: bold; "
                + "-fx-text-fill: #D6B98F;");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 21px; -fx-font-weight: normal; "
                + "-fx-text-fill: #FFF8EE;");
        pane.setHeader(customHeader);
        pane.setPadding(Insets.EMPTY);
        pane.setStyle("-fx-background-color: #F8EFE3; -fx-border-color: transparent; "
                + "-fx-border-width: 0; -fx-border-insets: 0; -fx-background-insets: 0; "
                + "-fx-padding: 0; -fx-background-radius: 12px; -fx-border-radius: 12px; "
                + "-fx-effect: dropshadow(gaussian, rgba(48,17,22,0.28), 24, 0.18, 0, 9);");


        dialog.setOnShown(event -> Platform.runLater(() -> {
            if (pane.getScene() != null) {
                pane.getScene().setFill(Color.TRANSPARENT);
                Node sceneRoot = pane.getScene().getRoot();
                if (sceneRoot != null) {
                    sceneRoot.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; "
                            + "-fx-padding: 0;");
                }
            }
            Node contentNode = pane.lookup(".content");
            if (contentNode != null) {
                contentNode.setStyle("-fx-background-color: #F8EFE3; -fx-padding: 18px 22px;");
            }
            Node buttonBar = pane.lookup(".button-bar");
            if (buttonBar != null) {
                buttonBar.setStyle("-fx-background-color: #F8EFE3; -fx-padding: 10px 20px 18px 20px;");
            }
            for (Node buttonNode : pane.lookupAll(".button")) {
                if (buttonNode instanceof Button) {
                    Button dialogButton = (Button) buttonNode;
                    boolean isDefault = dialogButton.isDefaultButton();
                    dialogButton.setStyle(isDefault
                            ? "-fx-font-family: 'Avenir Next'; -fx-font-size: 12px; -fx-font-weight: bold; "
                            + "-fx-background-color: #3A1118; -fx-text-fill: #FFF8EE; "
                            + "-fx-border-color: #B99A6B; -fx-background-radius: 5px; -fx-border-radius: 5px; "
                            + "-fx-padding: 9px 18px;"
                            : "-fx-font-family: 'Avenir Next'; -fx-font-size: 12px; -fx-font-weight: bold; "
                            + "-fx-background-color: #EFE2D1; -fx-text-fill: #4A2027; "
                            + "-fx-border-color: #CBB28F; -fx-background-radius: 5px; -fx-border-radius: 5px; "
                            + "-fx-padding: 9px 18px;");
                }
            }
            Node alertMessage = pane.lookup(".content.label");
            if (alertMessage instanceof Label) {
                alertMessage.setStyle("-fx-font-family: 'Avenir Next'; -fx-font-size: 14px; "
                        + "-fx-text-fill: #493126; -fx-wrap-text: true;");
            }
        }));


        final double[] dragOffset = new double[2];
        customHeader.setOnMousePressed(event -> {
            if (pane.getScene() != null && pane.getScene().getWindow() != null) {
                dragOffset[0] = event.getScreenX() - pane.getScene().getWindow().getX();
                dragOffset[1] = event.getScreenY() - pane.getScene().getWindow().getY();
            }
        });
        customHeader.setOnMouseDragged(event -> {
            if (pane.getScene() != null && pane.getScene().getWindow() != null) {
                pane.getScene().getWindow().setX(event.getScreenX() - dragOffset[0]);
                pane.getScene().getWindow().setY(event.getScreenY() - dragOffset[1]);
            }
        });
    }


    @FXML
    private void showBag() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("LVT Maison | My Bag");
        dialog.setHeaderText("YOUR LITTLE TREATS");
        prepareMaisonDialog(dialog);
        dialog.getDialogPane().setPrefWidth(620);
        dialog.getDialogPane().setPrefHeight(Region.USE_COMPUTED_SIZE);
        dialog.getDialogPane().setMaxHeight(620);


        VBox content = new VBox(13);
        content.setPadding(new Insets(18, 22, 14, 22));
        Label title = new Label("Your shopping bag");
        title.getStyleClass().add("orders-title");
        Label subtitle = new Label(cart.isEmpty()
                ? "A little sweetness is waiting to be discovered."
                : "Everything you have chosen, gathered in one place.");
        subtitle.getStyleClass().add("orders-subtitle");


        VBox rows = new VBox(9);
        rows.getStyleClass().add("bag-dialog-rows");
        if (cart.isEmpty()) {
            VBox emptyCard = new VBox(8);
            emptyCard.setAlignment(javafx.geometry.Pos.CENTER);
            emptyCard.getStyleClass().add("orders-empty-card");
            Label mark = new Label("✦");
            mark.getStyleClass().add("orders-empty-mark");
            Label empty = new Label("Your bag is waiting for something sweet.");
            empty.getStyleClass().add("orders-empty-title");
            Label hint = new Label("Explore the collection and add your favourites.");
            hint.getStyleClass().add("orders-subtitle");
            emptyCard.getChildren().addAll(mark, empty, hint);
            rows.getChildren().add(emptyCard);
        } else {
            for (Product product : new ArrayList<>(cart)) {
                HBox row = new HBox(12);
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                row.getStyleClass().add("bag-dialog-row");


                VBox info = new VBox(4);
                Label name = new Label(product.name);
                name.getStyleClass().add("bag-dialog-name");
                Label unitPrice = new Label("₫" + money.format(product.price) + " / serving");
                unitPrice.getStyleClass().add("bag-dialog-price");
                info.getChildren().addAll(name, unitPrice);
                HBox.setHgrow(info, Priority.ALWAYS);


                Label quantity = new Label("× " + product.quantity);
                quantity.getStyleClass().add("bag-dialog-quantity");
                Button minus = new Button("−");
                minus.getStyleClass().add("quantity-button");
                minus.setOnAction(e -> {
                    product.quantity--;
                    if (product.quantity <= 0) cart.remove(product);
                    dialog.close();
                    refreshCart();
                    Platform.runLater(this::showBag);
                });
                Button plus = new Button("+");
                plus.getStyleClass().add("quantity-button");
                plus.setOnAction(e -> {
                    product.quantity++;
                    dialog.close();
                    refreshCart();
                    Platform.runLater(this::showBag);
                });
                Button remove = new Button("REMOVE");
                remove.getStyleClass().add("bag-dialog-remove");
                remove.setOnAction(e -> {
                    cart.remove(product);
                    dialog.close();
                    refreshCart();
                    Platform.runLater(this::showBag);
                });
                row.getChildren().addAll(info, quantity, minus, plus, remove);
                rows.getChildren().add(row);
            }
        }


        long total = cart.stream().mapToLong(p -> (long) p.price * p.quantity).sum();
        int count = cart.stream().mapToInt(p -> p.quantity).sum();
        HBox summary = new HBox();
        summary.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        summary.getStyleClass().add("bag-dialog-summary");
        Label countLabel = new Label("SERVINGS  " + count);
        countLabel.getStyleClass().add("bag-dialog-summary-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label totalLabel = new Label("₫" + money.format(total));
        totalLabel.getStyleClass().add("bag-dialog-total");
        summary.getChildren().addAll(countLabel, spacer, totalLabel);


        ScrollPane scroll = new ScrollPane(rows);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(Math.min(270, Math.max(105, rows.getChildren().size() * 82)));
        scroll.getStyleClass().add("orders-scroll");
        content.getChildren().addAll(title, subtitle, scroll, new Separator(), summary);
        dialog.getDialogPane().setContent(content);


        ButtonType closeType = new ButtonType("CONTINUE SHOPPING", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType checkoutType = new ButtonType("CONTINUE TO CHECKOUT  ✦", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(closeType, checkoutType);
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == checkoutType) {
            checkout();
        }
    }


    @FXML
    private void showMyOrders() {
        homePage.setVisible(false); homePage.setManaged(false);
        collectionPage.setVisible(false); collectionPage.setManaged(false);
        ordersPage.setVisible(true); ordersPage.setManaged(true);
        accountPage.setVisible(false); accountPage.setManaged(false);
        renderMyOrders();
        if (storefrontScroll != null) storefrontScroll.setVvalue(0);
    }


    private List<UiOrder> loadCustomerOrdersFromBus() {
        if (!AuthBUS.isCustomer()) {
            return new ArrayList<>(uiOrders);
        }
        List<Order> dbOrders = orderBUS.getMyOrderHistory();
        if (dbOrders == null || dbOrders.isEmpty()) {
            return new ArrayList<>(uiOrders);
        }
        Map<Integer, Product> byCakeId = new HashMap<>();
        for (Product p : products) {
            int cid = resolveCakeId(p);
            if (cid > 0) byCakeId.put(cid, p);
        }


        List<UiOrder> mapped = new ArrayList<>();
        for (Order o : dbOrders) {
            List<Product> lineItems = new ArrayList<>();
            if (o.getDetails() != null) {
                for (OrderDetail d : o.getDetails()) {
                    Product base = byCakeId.get(d.getCakeId());
                    String code = base != null ? base.id : ("C" + String.format(Locale.ROOT, "%03d", d.getCakeId()));
                    String cat = base != null ? base.category : "Pastry";
                    Product line = new Product(code, d.getCakeName(), cat, (int) Math.round(d.getUnitPrice()));
                    line.quantity = d.getQuantity();
                    lineItems.add(line);
                }
            }
            UiOrder ui = new UiOrder("LVT-" + String.format(Locale.ROOT, "%04d", o.getId()),
                    lineItems, Math.round(o.getTotalAmount()));
            ui.dbOrderId = o.getId();
            ui.status = o.getStatus() != null ? o.getStatus().name() : "PENDING";
            mapped.add(ui);
        }
        return mapped;
    }


    private void renderMyOrders() {
        ordersListBox.getChildren().clear();
        List<UiOrder> ordersToShow = loadCustomerOrdersFromBus();
        if (ordersToShow.isEmpty()) {
            VBox emptyCard = new VBox(10);
            emptyCard.setAlignment(javafx.geometry.Pos.CENTER);
            emptyCard.getStyleClass().add("orders-empty-card");
            Label mark = new Label("✦");
            mark.getStyleClass().add("orders-empty-mark");
            Label empty = new Label("Your story starts with something sweet.");
            empty.getStyleClass().add("orders-empty-title");
            Label hint = new Label("Your orders will appear here.");
            hint.getStyleClass().add("orders-subtitle");
            emptyCard.getChildren().addAll(mark, empty, hint);
            ordersListBox.getChildren().add(emptyCard);
            return;
        }


        for (UiOrder order : ordersToShow) {
            VBox card = new VBox(12);
            card.getStyleClass().add("order-history-card");
            HBox top = new HBox(12);
            top.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            VBox summary = new VBox(5);
            Label orderName = new Label(order.id);
            orderName.getStyleClass().add("order-history-id");
            Label itemSummary = new Label(order.items.size() + " product line(s) · " + order.items.stream().mapToInt(item -> item.quantity).sum() + " serving(s)");
            itemSummary.getStyleClass().add("order-history-meta");
            summary.getChildren().addAll(orderName, itemSummary);
            HBox.setHgrow(summary, Priority.ALWAYS);


            VBox totalBox = new VBox(5);
            totalBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            Label total = new Label("₫" + money.format(order.total));
            total.getStyleClass().add("order-history-total");
            Label status = new Label(order.status);
            status.getStyleClass().add("order-status-pill");
            status.getStyleClass().add("order-status-" + order.status.toLowerCase(Locale.ROOT));
            totalBox.getChildren().addAll(total, status);
            top.getChildren().addAll(summary, totalBox);


            VBox itemLines = new VBox(7);
            for (Product item : order.items) {
                Label line = new Label(item.name + "   ×   " + item.quantity);
                line.getStyleClass().add("order-history-item");
                itemLines.getChildren().add(line);
            }


            HBox bottom = new HBox();
            bottom.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            if ("PENDING".equals(order.status)) {
                Button cancel = new Button("CANCEL ORDER");
                cancel.getStyleClass().add("order-cancel-button");
                cancel.setOnAction(e -> {
                    Dialog<ButtonType> confirm = new Dialog<>();
                    confirm.setTitle("LVT Maison | Cancel Order");
                    confirm.setHeaderText("CANCEL THIS ORDER?");
                    prepareMaisonDialog(confirm);
                    Label message = new Label("Would you like to cancel " + order.id + "?");
                    message.getStyleClass().add("maison-dialog-message");
                    VBox confirmContent = new VBox(12, message);
                    confirmContent.setPadding(new Insets(18, 22, 14, 22));
                    confirm.getDialogPane().setContent(confirmContent);
                    ButtonType keep = new ButtonType("KEEP ORDER", ButtonBar.ButtonData.CANCEL_CLOSE);
                    ButtonType cancelOrder = new ButtonType("YES, CANCEL", ButtonBar.ButtonData.OK_DONE);
                    confirm.getDialogPane().getButtonTypes().setAll(keep, cancelOrder);
                    Optional<ButtonType> answer = confirm.showAndWait();
                    if (answer.isPresent() && answer.get() == cancelOrder) {
                        if (order.dbOrderId > 0 && AuthBUS.isLoggedIn()) {
                            try {
                                orderBUS.cancelOrder(order.dbOrderId);
                            } catch (BakeryException ex) {
                                Alert err = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                                prepareMaisonDialog(err);
                                err.showAndWait();
                                return;
                            }
                        }
                        order.status = "CANCELLED";
                        uiOrders.stream().filter(u -> u.id.equals(order.id)).forEach(u -> u.status = "CANCELLED");
                        renderMyOrders();
                    }
                });
                bottom.getChildren().add(cancel);
            }
            card.getChildren().addAll(top, new Separator(), itemLines, bottom);
            ordersListBox.getChildren().add(card);
        }
    }


    @FXML
    private void showMyAccount() {
        syncAccountFromSession();
        homePage.setVisible(false); homePage.setManaged(false);
        collectionPage.setVisible(false); collectionPage.setManaged(false);
        ordersPage.setVisible(false); ordersPage.setManaged(false);
        accountPage.setVisible(true); accountPage.setManaged(true);
        renderAccountProfile();
        setAccountEditMode(false);
        if (storefrontScroll != null) storefrontScroll.setVvalue(0);
    }


    @FXML
    private void enableAccountEdit() {
        setAccountEditMode(true);
        if (accountStatusLabel != null) accountStatusLabel.setText("Edit your details, then save or cancel your changes.");
        if (accountNameField != null) accountNameField.requestFocus();
    }


    @FXML
    private void cancelAccountEdit() {
        renderAccountProfile();
        setAccountEditMode(false);
        if (accountStatusLabel != null) accountStatusLabel.setText("Changes discarded. Your displayed profile is unchanged.");
    }


    @FXML
    private void saveAccountProfile() {
        String name = accountNameField == null ? "" : accountNameField.getText().trim();
        String phone = accountPhoneField == null ? "" : accountPhoneField.getText().trim();
        String email = accountEmailField == null ? "" : accountEmailField.getText().trim();


        if (name.isEmpty()) {
            showAccountValidationError("Please enter your full name.", accountNameField);
            return;
        }
        if (!phone.isEmpty() && !phone.matches("[0-9+()\\- ]{7,20}")) {
            showAccountValidationError("Please enter a valid phone number (7–20 characters, using digits and +, -, or parentheses).", accountPhoneField);
            return;
        }
        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showAccountValidationError("Please enter a valid email address.", accountEmailField);
            return;
        }


        if (AuthBUS.currentUser != null) {
            boolean ok = new AuthBUS(userDAO).updateProfile(name, phone, email);
            if (!ok) {
                showAccountValidationError("Could not save profile to database.", accountNameField);
                return;
            }
            AuthBUS.currentUser.setFullName(name);
            AuthBUS.currentUser.setPhone(phone);
            AuthBUS.currentUser.setEmail(email);
        }

        savedAccountName = name;
        savedAccountPhone = phone;
        savedAccountEmail = email;
        renderAccountProfile();
        setAccountEditMode(false);
        if (accountStatusLabel != null) accountStatusLabel.setText("Profile saved to database.");


        savedAccountName = name;
        savedAccountPhone = phone;
        savedAccountEmail = email;
        renderAccountProfile();
        setAccountEditMode(false);
        if (accountStatusLabel != null) accountStatusLabel.setText("Profile updated for this session.");
    }


    private void showAccountValidationError(String message, TextField field) {
        if (accountStatusLabel != null) accountStatusLabel.setText(message);
        if (field != null) {
            field.requestFocus();
            field.selectAll();
        }
    }


    private void renderAccountProfile() {
        if (accountNameField != null) accountNameField.setText(savedAccountName);
        if (accountPhoneField != null) accountPhoneField.setText(savedAccountPhone);
        if (accountEmailField != null) accountEmailField.setText(savedAccountEmail);
    }


    private void setAccountEditMode(boolean editing) {
        accountEditMode = editing;
        if (accountNameField != null) accountNameField.setEditable(editing);
        if (accountPhoneField != null) accountPhoneField.setEditable(editing);
        if (accountEmailField != null) accountEmailField.setEditable(editing);
        setAccountControlVisible(accountEditButton, !editing);
        setAccountControlVisible(accountSaveButton, editing);
        setAccountControlVisible(accountCancelButton, editing);
    }


    private void setAccountControlVisible(Control control, boolean visible) {
        if (control != null) {
            control.setVisible(visible);
            control.setManaged(visible);
        }
    }


    private void addToCart(Product product) {
        addToCart(product, 1, null);
    }


    private void addToCart(Product product, int quantity) {
        addToCart(product, quantity, null);
    }


    private void addToCart(Product product, int quantity, Node origin) {
        addToCart(product, quantity, origin, null);
    }


    private void addToCart(Product product, int quantity, Node origin, Point2D capturedPoint) {
        captureCartMutationScroll();
        int safeQuantity = Math.max(1, quantity);
        Optional<Product> existing = cart.stream().filter(p -> p.id.equals(product.id)).findFirst();
        if (existing.isPresent()) existing.get().quantity += safeQuantity;
        else {
            Product copy = product.copy();
            copy.quantity = safeQuantity;
            cart.add(copy);
        }
        refreshCart();
        playConfettiBurst(origin, capturedPoint);
    }


    private void playConfettiBurst(Node origin) {
        playConfettiBurst(origin, null);
    }


    private void playConfettiBurst(Node origin, Point2D capturedPoint) {
        if (productGrid == null || productGrid.getScene() == null) return;
        javafx.scene.Parent root = productGrid.getScene().getRoot();
        if (!(root instanceof StackPane)) return;
        StackPane layer = (StackPane) root;
        Point2D point = capturedPoint;
        if (point == null && origin != null && origin.getScene() == layer.getScene()) {
            Bounds bounds = origin.localToScene(origin.getBoundsInLocal());
            point = layer.sceneToLocal(bounds.getMinX() + bounds.getWidth() / 2.0,
                    bounds.getMinY() + bounds.getHeight() / 2.0);
        }
        if (point == null) {
            point = new Point2D(layer.getWidth() * 0.5, layer.getHeight() * 0.45);
        }


        Pane burstLayer = new Pane();
        burstLayer.setMouseTransparent(true);
        burstLayer.setPickOnBounds(false);
        burstLayer.setManaged(false);
        burstLayer.resizeRelocate(0, 0, layer.getWidth(), layer.getHeight());
        layer.getChildren().add(burstLayer);
        double centerX = point.getX();
        double centerY = point.getY();
        Color[] palette = {Color.web("#B99A6B"), Color.web("#7D3037"),
                Color.web("#D8C3A5"), Color.web("#E8EEF2"), Color.web("#D9A7A0")};
        Random random = new Random();
        ParallelTransition all = new ParallelTransition();
        for (int i = 0; i < 34; i++) {
            Shape particle;
            if (i % 4 == 0) {
                particle = new Circle(3.0 + random.nextDouble() * 2.0);
            } else {
                Rectangle piece = new Rectangle(6 + random.nextDouble() * 4,
                        9 + random.nextDouble() * 5);
                piece.setArcWidth(2.5);
                piece.setArcHeight(2.5);
                particle = piece;
            }
            particle.setFill(palette[random.nextInt(palette.length)]);
            particle.setRotate(random.nextInt(180));
            particle.setLayoutX(centerX + random.nextDouble() * 12 - 6);
            particle.setLayoutY(centerY + random.nextDouble() * 12 - 6);
            burstLayer.getChildren().add(particle);
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 75 + random.nextDouble() * 105;
            double dx = Math.cos(angle) * distance;
            double dy = Math.sin(angle) * distance;
            TranslateTransition move = new TranslateTransition(
                    Duration.millis(850 + random.nextInt(250)), particle);
            move.setByX(dx);
            move.setByY(dy);
            move.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
            FadeTransition fade = new FadeTransition(Duration.millis(950), particle);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            all.getChildren().add(new ParallelTransition(move, fade));
        }
        all.setOnFinished(event -> layer.getChildren().remove(burstLayer));
        all.play();
    }


    private void captureCartMutationScroll() {
        pendingStorefrontPixelOffset = scrollPixelOffset(storefrontScroll);
        pendingMainCartPixelOffset = scrollPixelOffset(mainCartScroll);
        pendingCollectionCartPixelOffset = scrollPixelOffset(collectionCartScroll);
        if (storefrontScroll != null) {
            lastStableStorefrontV = storefrontScroll.getVvalue();
        }
    }


    private double scrollPixelOffset(ScrollPane pane) {
        if (pane == null || pane.getContent() == null) return 0;
        double range = pane.getContent().getBoundsInLocal().getHeight() - pane.getViewportBounds().getHeight();
        return Math.max(0, pane.getVvalue()) * Math.max(0, range);
    }


    private void restoreScrollPixelOffset(ScrollPane pane, double offset) {
        if (pane == null || pane.getContent() == null) return;
        double range = pane.getContent().getBoundsInLocal().getHeight() - pane.getViewportBounds().getHeight();
        pane.setVvalue(range <= 0 ? 0 : Math.max(0, Math.min(1, offset / range)));
    }


    private void refreshCart() {
        final double pageOffset = Double.isNaN(pendingStorefrontPixelOffset)
                ? scrollPixelOffset(storefrontScroll) : pendingStorefrontPixelOffset;
        final double mainOffset = Double.isNaN(pendingMainCartPixelOffset)
                ? scrollPixelOffset(mainCartScroll) : pendingMainCartPixelOffset;
        final double collectionOffset = Double.isNaN(pendingCollectionCartPixelOffset)
                ? scrollPixelOffset(collectionCartScroll) : pendingCollectionCartPixelOffset;


        int count = cart.stream().mapToInt(p -> p.quantity).sum();
        long total = cart.stream().mapToLong(p -> (long) p.price * p.quantity).sum();
        if (cartCountLabel != null) cartCountLabel.setText(String.valueOf(count));
        if (cartTotalLabel != null) cartTotalLabel.setText("₫" + money.format(total));
        if (collectionCartTotalLabel != null) collectionCartTotalLabel.setText("₫" + money.format(total));


        renderCartItems(cartItemsBox);
        renderCartItems(collectionCartItemsBox);


        Platform.runLater(() -> Platform.runLater(() -> Platform.runLater(() -> {
            if (storefrontScroll != null) {
                storefrontScroll.requestFocus();
                restoreScrollPixelOffset(storefrontScroll, pageOffset);
                lastStableStorefrontV = storefrontScroll.getVvalue();
            }
            restoreScrollPixelOffset(mainCartScroll, mainOffset);
            restoreScrollPixelOffset(collectionCartScroll, collectionOffset);
            pendingStorefrontPixelOffset = Double.NaN;
            pendingMainCartPixelOffset = Double.NaN;
            pendingCollectionCartPixelOffset = Double.NaN;
        })));
    }


    private void renderCartItems(VBox target) {
        if (target == null) return;
        target.getChildren().clear();
        if (cart.isEmpty()) {
            Label empty = new Label("Your bag is waiting for something sweet.");
            empty.getStyleClass().add("cart-empty");
            empty.setWrapText(true);
            target.getChildren().add(empty);
            return;
        }
        for (Product p : cart) {
            HBox row = new HBox(8);
            row.getStyleClass().add("cart-row");
            VBox details = new VBox(3);
            Label name = new Label(p.name);
            name.getStyleClass().add("cart-item-name");
            Label price = new Label("₫" + money.format(p.price) + "  ×  " + p.quantity);
            price.getStyleClass().add("cart-item-price");
            details.getChildren().addAll(name, price);
            HBox.setHgrow(details, Priority.ALWAYS);
            Button minus = new Button("−");
            minus.getStyleClass().add("quantity-button");
            minus.setOnAction(e -> { captureCartMutationScroll(); p.quantity--; if (p.quantity <= 0) cart.remove(p); refreshCart(); });
            Button plus = new Button("+");
            plus.getStyleClass().add("quantity-button");
            plus.setOnAction(e -> { captureCartMutationScroll(); p.quantity++; refreshCart(); });
            Button remove = new Button("×");
            remove.getStyleClass().add("cart-remove-button");
            remove.setTooltip(new Tooltip("Remove item"));
            remove.setOnAction(e -> { captureCartMutationScroll(); cart.remove(p); refreshCart(); });
            row.getChildren().addAll(details, minus, plus, remove);
            target.getChildren().add(row);
        }
    }


    @FXML private void checkout() {
        if (cart.isEmpty()) {
            Alert empty = new Alert(Alert.AlertType.INFORMATION, "Your bag is empty. Please add a pastry first.");
            prepareMaisonDialog(empty);
            empty.showAndWait();
            return;
        }
        long total = cart.stream().mapToLong(p -> (long) p.price * p.quantity).sum();
        int itemCount = cart.stream().mapToInt(p -> p.quantity).sum();
        StringBuilder lines = new StringBuilder();
        for (Product p : cart) lines.append(p.name).append("  ×  ").append(p.quantity).append("\n");
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("LVT Maison | Review Order");
        confirm.setHeaderText("REVIEW YOUR LITTLE TREATS");
        prepareMaisonDialog(confirm);
        Label items = new Label(lines.toString());
        items.setWrapText(true);
        Label sum = new Label("Items: " + itemCount + "     Subtotal: ₫" + money.format(total));
        sum.setStyle("-fx-font-weight: bold; -fx-text-fill: #3A1118;");
        VBox body = new VBox(12, items, new Separator(), sum);
        body.getStyleClass().add("checkout-dialog-content");
        body.setPadding(new Insets(12));
        confirm.getDialogPane().setContent(body);
        confirm.getButtonTypes().setAll(ButtonType.CANCEL, new ButtonType("PLACE ORDER  ✦", ButtonBar.ButtonData.OK_DONE));
        ButtonType placeOrderType = confirm.getButtonTypes().stream()
                .filter(type -> "PLACE ORDER  ✦".equals(type.getText())).findFirst().orElse(null);
        Node placeOrderButton = placeOrderType == null ? null : confirm.getDialogPane().lookupButton(placeOrderType);
        Point2D[] checkoutBurstPoint = {null};
        if (placeOrderButton != null) {
            placeOrderButton.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                Bounds buttonBounds = placeOrderButton.getBoundsInLocal();
                Point2D screen = placeOrderButton.localToScreen(buttonBounds.getMinX() + buttonBounds.getWidth() / 2.0,
                        buttonBounds.getMinY() + buttonBounds.getHeight() / 2.0);
                if (screen != null && productGrid.getScene() != null
                        && productGrid.getScene().getRoot() instanceof StackPane) {
                    checkoutBurstPoint[0] = ((StackPane) productGrid.getScene().getRoot()).screenToLocal(screen);
                }
            });
        }
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isPresent() && "PLACE ORDER  ✦".equals(answer.get().getText())) {
            int createdDbOrderId = -1;
            if (AuthBUS.isCustomer()) {
                try {
                    List<OrderDetail> busCart = new ArrayList<>();
                    for (Product p : cart) {
                        int cakeId = resolveCakeId(p);
                        if (cakeId <= 0) {
                            throw new BakeryException("Cannot map product '" + p.name + "' to database cake.");
                        }
                        orderBUS.addItemToCart(busCart, cakeId, p.quantity);
                    }
                    createdDbOrderId = orderBUS.placeOrder(busCart);
                } catch (BakeryException ex) {
                    Alert err = new Alert(Alert.AlertType.ERROR, ex.getMessage());
                    prepareMaisonDialog(err);
                    err.showAndWait();
                    return;
                }
            }


            String displayId = createdDbOrderId > 0
                    ? String.format(Locale.ROOT, "LVT-%04d", createdDbOrderId)
                    : String.format(Locale.ROOT, "LVT-%04d", nextUiOrderNumber++);
            UiOrder order = new UiOrder(displayId, new ArrayList<>(), total);
            order.dbOrderId = createdDbOrderId;
            for (Product product : cart) order.items.add(product.copyWithQuantity());
            order.status = OrderStatus.PENDING.name();
            uiOrders.add(order);
            captureCartMutationScroll();
            cart.clear();
            refreshCart();
            Alert placed = new Alert(Alert.AlertType.INFORMATION, "Thank you for choosing LVT Maison. Your order " + order.id + " is now pending.");
            placed.setTitle("LVT Maison | Order Received");
            placed.setHeaderText("A LITTLE JOY IS ON ITS WAY");
            prepareMaisonDialog(placed);
            placed.showAndWait();
            playConfettiBurst(null, checkoutBurstPoint[0]);
        }
    }


    private static class UiOrder {
        final String id;
        final List<Product> items;
        final long total;
        int dbOrderId = -1;
        String status = "PENDING";
        UiOrder(String id, List<Product> items, long total) { this.id = id; this.items = items; this.total = total; }
    }


    private static class Product {
        final String id, name, category;
        final int price;
        int quantity = 1;
        Product(String id, String name, String category, int price) {
            this.id=id; this.name=name; this.category=category; this.price=price;
        }
        Product copy() { return new Product(id, name, category, price); }
        Product copyWithQuantity() { Product copy = copy(); copy.quantity = quantity; return copy; }
    }

    @FXML
    private void handleLogout() {
        new AuthBUS(userDAO).logout();
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("hello-view.fxml")
            );
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());

            javafx.stage.Stage stage = (javafx.stage.Stage) (
                    productGrid.getScene().getWindow()
            );
            stage.setScene(scene);
            stage.setTitle("LVT Maison | Sign In");
            stage.show();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

}

