package com.bakery.bakerymanagementsystem;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

public class CustomerController {
    @FXML private FlowPane productGrid;
    @FXML private FlowPane collectionGrid;
    @FXML private StackPane pageStack;
    @FXML private VBox homePage;
    @FXML private VBox collectionPage;
    @FXML private TextField searchField;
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
    @FXML private Label homeBannerFallback;
    @FXML private StackPane welcomeOverlay;
    @FXML private ImageView welcomePosterImage;
    @FXML private Label posterPlaceholderLabel;

    private final ObservableList<Product> cart = FXCollections.observableArrayList();
    private final List<Product> products = new ArrayList<>();
    private String activeCategory = "All";
    private final NumberFormat money = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private final List<Image> homeBanners = new ArrayList<>();
    private int activeBannerIndex = 0;
    private Timeline bannerTimeline;

    @FXML
    public void initialize() {
        money.setMaximumFractionDigits(0);
        loadProducts();
        buildCategorySlider();
        renderProducts();
        showHome();
        loadHomeBanners();
        loadWelcomePoster();
        // Keep the storefront rendered underneath the transparent welcome poster.
        // The poster is an introductory layer, not a separate opaque screen.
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
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldValue, newValue) -> renderProducts());
        }
    }



    private void loadWelcomePoster() {
        if (welcomePosterImage == null || welcomeOverlay == null) return;

        // Transparent poster layer: the Home page remains visible behind it.
        welcomeOverlay.setStyle("-fx-background-color: transparent;");
        welcomeOverlay.setPickOnBounds(false);
        welcomePosterImage.setPreserveRatio(true);
        welcomePosterImage.setSmooth(true);
        welcomePosterImage.fitWidthProperty().bind(welcomeOverlay.widthProperty().multiply(0.62));
        welcomePosterImage.fitHeightProperty().bind(welcomeOverlay.heightProperty().multiply(0.72));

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

        // Preserve each banner's original proportions; never stretch or distort artwork.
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

    private void add(String id, String name, String category, String price) {
        products.add(new Product(id, name, category, Integer.parseInt(price.replace(",", ""))));
    }

    @FXML private void showHome() {
        if (pageStack != null) {
            homePage.setVisible(true); homePage.setManaged(true);
            collectionPage.setVisible(false); collectionPage.setManaged(false);
        }
        if (storefrontScroll != null) storefrontScroll.setVvalue(0);
    }

    @FXML private void showCollection() {
        activeCategory = "All";
        if (pageStack != null) {
            homePage.setVisible(false); homePage.setManaged(false);
            collectionPage.setVisible(true); collectionPage.setManaged(true);
        }
        renderProducts();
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
        List<Product> filtered = products.stream()
                .filter(p -> activeCategory.equals("All") || p.category.equals(activeCategory))
                .filter(p -> query.isEmpty() || p.name.toLowerCase(Locale.ROOT).contains(query) || p.id.toLowerCase(Locale.ROOT).contains(query))
                .collect(Collectors.toList());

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
        addButton.setOnAction(e -> addToCart(product));

        // Clicking a product card opens its details; the bag button keeps its own action.
        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(event -> showProductDetails(product));
        addButton.addEventFilter(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);

        card.getChildren().addAll(imageFrame, category, name, code, price, addButton);
        return card;
    }

    private void showProductDetails(Product product) {
        ProductInfo info = productInfoFor(product.id);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("LVT Maison | Product Details");
        dialog.setHeaderText("A CLOSER LOOK AT YOUR LITTLE TREAT");
        prepareMaisonDialog(dialog);
        dialog.getDialogPane().setPrefWidth(650);
        dialog.getDialogPane().setPrefHeight(490);

        HBox layout = new HBox(22);
        layout.setPadding(new Insets(18, 22, 18, 22));
        layout.setAlignment(javafx.geometry.Pos.TOP_LEFT);

        StackPane photoFrame = new StackPane();
        photoFrame.setMinSize(220, 220);
        photoFrame.setPrefSize(220, 220);
        photoFrame.setMaxSize(220, 220);
        photoFrame.setStyle("-fx-background-color: #EFE3D2; -fx-background-radius: 4px; -fx-border-color: #DCC7A9;");
        URL imageUrl = findProductImage(product.id);
        if (imageUrl != null) {
            ImageView detailImage = new ImageView(new Image(imageUrl.toExternalForm(), true));
            detailImage.setFitWidth(210);
            detailImage.setFitHeight(210);
            detailImage.setPreserveRatio(true);
            detailImage.setSmooth(true);
            photoFrame.getChildren().add(detailImage);
        } else {
            Label placeholder = new Label("LVT MAISON\n" + product.id);
            placeholder.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 18px; -fx-text-fill: #8B7254;");
            photoFrame.getChildren().add(placeholder);
        }

        VBox details = new VBox(9);
        details.setPrefWidth(350);
        Label category = new Label(product.category.toUpperCase(Locale.ROOT) + "  ·  " + product.id);
        category.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952; -fx-letter-spacing: 1px;");
        Label name = new Label(product.name);
        name.setWrapText(true);
        name.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 23px; -fx-text-fill: #3A1118;");
        Label price = new Label("₫" + money.format(product.price) + " / serving");
        price.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #7D3037;");
        Label description = new Label(info.description);
        description.setWrapText(true);
        description.setStyle("-fx-font-size: 12px; -fx-text-fill: #624A3B;");
        Label ingredientsHeading = new Label("SUGGESTED INGREDIENTS");
        ingredientsHeading.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952; -fx-letter-spacing: 1px;");
        Label ingredients = new Label(info.ingredients);
        ingredients.setWrapText(true);
        ingredients.setStyle("-fx-font-size: 12px; -fx-text-fill: #493126; -fx-line-spacing: 3px;");
        Label allergenHeading = new Label("POTENTIAL ALLERGENS");
        allergenHeading.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952; -fx-letter-spacing: 1px;");
        Label allergens = new Label(info.allergens);
        allergens.setWrapText(true);
        allergens.setStyle("-fx-font-size: 11px; -fx-text-fill: #624A3B;");
        Spinner<Integer> quantity = new Spinner<>(1, 99, 1);
        quantity.setEditable(true);
        quantity.setPrefWidth(85);
        HBox quantityRow = new HBox(10, new Label("QUANTITY"), quantity);
        quantityRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        quantityRow.getChildren().get(0).setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9A7952;");

        details.getChildren().addAll(category, name, price, description, new Separator(), ingredientsHeading,
                ingredients, allergenHeading, allergens, quantityRow);
        VBox.setVgrow(ingredients, Priority.ALWAYS);
        layout.getChildren().addAll(photoFrame, details);
        dialog.getDialogPane().setContent(layout);

        ButtonType addType = new ButtonType("ADD TO BAG", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CLOSE);
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == addType) {
            int selectedQuantity;
            try { selectedQuantity = Math.max(1, quantity.getValue()); }
            catch (Exception ex) { selectedQuantity = 1; }
            addToCart(product, selectedQuantity);
        }
    }

    private ProductInfo productInfoFor(String id) {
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


    /**
     * Loads each product's own image by product code.
     * Supported examples:
     * M101.jpg
     * M101.jpeg
     * M101.jpg - Vanilla Sponge Cake Slice.jpg
     *
     * The folder is searched both as a classpath resource and directly in
     * common IntelliJ Maven project locations.
     */
    private URL findProductImage(String productId) {
        String resourceFolder = "/com/bakery/bakerymanagementsystem/images/products/";
        String[] extensions = {".jpg", ".jpeg", ".png", ".JPG", ".JPEG", ".PNG"};

        // 1) Exact product-code filename in the packaged resources.
        for (String extension : extensions) {
            URL exact = getClass().getResource(resourceFolder + productId + extension);
            if (exact != null) return exact;
        }

        // 2) Search the resource folder when it is available as a normal directory.

        URL folderUrl = getClass().getResource(resourceFolder);

        if (folderUrl != null && "file".equalsIgnoreCase(folderUrl.getProtocol())) {
            try {
                Path folderPath = Paths.get(folderUrl.toURI());

                URL found = findMatchingFile(folderPath, productId);
                if (found != null) return found;

            } catch (Exception e) {
                System.err.println("Cannot access product image folder: "
                        + e.getMessage());
            }
        }


        // 3) Fallback for IntelliJ projects where images were copied beside
        //    the source package or resources have not yet been rebuilt.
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
        if (productGrid != null && productGrid.getScene() != null
                && productGrid.getScene().getWindow() != null) {
            dialog.initOwner(productGrid.getScene().getWindow());
        }
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialog.getDialogPane().getStyleClass().add("maison-dialog");
        dialog.getDialogPane().setStyle("-fx-background-color: #F5EBDD; -fx-border-color: #B99A6B; -fx-border-width: 1.5px;");
    }

    @FXML
    private void showMyOrders() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("LVT Maison | My Orders");
        dialog.setHeaderText("MY ORDER HISTORY");
        prepareMaisonDialog(dialog);
        VBox content = new VBox(12);
        content.setPadding(new Insets(18, 22, 18, 22));
        content.setMinWidth(390);
        Label emblem = new Label("LVT  ·  MAISON");
        emblem.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9A7952;");
        Label title = new Label("A little history of your treats");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-text-fill: #3A1118;");
        Label empty = new Label("You have no submitted orders yet.");
        empty.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #493126;");
        Label explanation = new Label("Your order history will appear here after an order has been submitted.\n"
                + "At the moment, order saving has not been connected to the database.");
        explanation.setWrapText(true);
        explanation.setStyle("-fx-font-size: 12px; -fx-text-fill: #806B59; -fx-line-spacing: 4px;");
        Region rule = new Region();
        rule.setPrefHeight(1);
        rule.setStyle("-fx-background-color: #DCC7A9;");
        content.getChildren().addAll(emblem, title, rule, empty, explanation);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    @FXML
    private void showMyAccount() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("LVT Maison | My Account");
        dialog.setHeaderText("MY MAISON ACCOUNT");
        prepareMaisonDialog(dialog);
        TextField nameField = new TextField("Guest Customer");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter your phone number");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email address");
        for (TextField field : Arrays.asList(nameField, phoneField, emailField)) {
            field.setPrefWidth(260);
            field.setStyle("-fx-background-color: #FFFCF7; -fx-border-color: #DCC7A9; -fx-border-radius: 3px; -fx-background-radius: 3px; -fx-padding: 9px;");
        }
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(14);
        form.setPadding(new Insets(18, 22, 12, 22));
        form.addRow(0, new Label("FULL NAME"), nameField);
        form.addRow(1, new Label("PHONE NUMBER"), phoneField);
        form.addRow(2, new Label("EMAIL ADDRESS"), emailField);
        Label note = new Label("Preview only — these details are not saved to the database yet.");
        note.setWrapText(true);
        note.setMaxWidth(390);
        note.setStyle("-fx-font-family: 'Georgia'; -fx-font-style: italic; -fx-font-size: 11px; -fx-text-fill: #8B7254;");
        form.add(note, 0, 3, 2, 1);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void addToCart(Product product) {
        addToCart(product, 1);
    }

    private void addToCart(Product product, int quantity) {
        int safeQuantity = Math.max(1, quantity);
        Optional<Product> existing = cart.stream().filter(p -> p.id.equals(product.id)).findFirst();
        if (existing.isPresent()) existing.get().quantity += safeQuantity;
        else {
            Product copy = product.copy();
            copy.quantity = safeQuantity;
            cart.add(copy);
        }
        refreshCart();
    }

    private void refreshCart() {
        int count = cart.stream().mapToInt(p -> p.quantity).sum();
        long total = cart.stream().mapToLong(p -> (long) p.price * p.quantity).sum();
        if (cartCountLabel != null) cartCountLabel.setText(String.valueOf(count));
        if (cartTotalLabel != null) cartTotalLabel.setText("₫" + money.format(total));
        if (collectionCartTotalLabel != null) collectionCartTotalLabel.setText("₫" + money.format(total));
        renderCartItems(cartItemsBox);
        renderCartItems(collectionCartItemsBox);
    }

    private void renderCartItems(VBox target) {
        if (target == null) return;
        target.getChildren().clear();
        if (cart.isEmpty()) {
            Label empty = new Label("Your bag is waiting for something sweet.");
            empty.getStyleClass().add("cart-empty");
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
            minus.setOnAction(e -> { p.quantity--; if (p.quantity <= 0) cart.remove(p); refreshCart(); });
            Button plus = new Button("+");
            plus.getStyleClass().add("quantity-button");
            plus.setOnAction(e -> { p.quantity++; refreshCart(); });
            row.getChildren().addAll(details, minus, plus);
            target.getChildren().add(row);
        }
    }

    @FXML private void checkout() {
        if (cart.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Your bag is empty. Please add a pastry first.").showAndWait();
            return;
        }
        long total = cart.stream().mapToLong(p -> (long)p.price * p.quantity).sum();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("LVT Maison");
        alert.setHeaderText("Order preview");
        alert.setContentText("Items: " + cart.stream().mapToInt(p -> p.quantity).sum()
                + "\nSubtotal: ₫" + money.format(total)
                + "\n\nThis is a UI preview. Order submission and payment will be connected to the database later.");
        alert.showAndWait();
    }

    private static class Product {
        final String id, name, category;
        final int price;
        int quantity = 1;
        Product(String id, String name, String category, int price) {
            this.id=id; this.name=name; this.category=category; this.price=price;
        }
        Product copy() { return new Product(id, name, category, price); }
    }
}
