package bus;

import dao.ICakeDAO;
import dto.Cake;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CakeBUS {
    private final ICakeDAO cakeDAO;

    public CakeBUS(ICakeDAO cakeDAO) {
        this.cakeDAO = cakeDAO;
    }

    public List<Cake> getMenu() {
        return cakeDAO.getAllCakes();
    }

    // Use case (Customer): View product details
    public Cake getProductDetails(int cakeId) {
        if (cakeId <= 0) return null;
        return cakeDAO.getCakeById(cakeId);
    }

    // Find cake by shop code (e.g. "M101") from imagePath or description
    public Cake getCakeByCode(String code) {
        if (code == null || code.trim().isEmpty()) return null;
        String target = code.trim().toUpperCase(Locale.ROOT);
        List<Cake> allCakes = cakeDAO.getAllCakes();
        if (allCakes == null) return null;

        for (Cake cake : allCakes) {
            String img = cake.getImagePath() == null ? "" : cake.getImagePath().toUpperCase(Locale.ROOT);
            String desc = cake.getDescription() == null ? "" : cake.getDescription().toUpperCase(Locale.ROOT);
            if (img.contains(target) || desc.contains("CODE: " + target)) {
                return cake;
            }
        }
        return null;
    }

    // Overloading Method 1: Filter cake by keyword only
    public List<Cake> filterCakes(String keyword) {
        return filterCakes(keyword, null, null, null);
    }

    // Overloading Method 2: Filter cake by price range only
    public List<Cake> filterCakes(Double minPrice, Double maxPrice) {
        return filterCakes(null, null, minPrice, maxPrice);
    }

    // Overloading Method 3: Filter cake by keyword, category and price range
    public List<Cake> filterCakes(String keyword, String category, Double minPrice, Double maxPrice) {
        return filterCakes(keyword, category, null, minPrice, maxPrice);
    }

    // Overloading Method 4: Filter cake by all criteria (including ingredient)
    public List<Cake> filterCakes(String keyword, String category, String ingredient, Double minPrice, Double maxPrice) {
        List<Cake> allCakes = cakeDAO.getAllCakes();
        if (allCakes == null) return new ArrayList<>();

        return allCakes.stream()
                .filter(c -> keyword == null || keyword.trim().isEmpty() ||
                        c.getName().toLowerCase().contains(keyword.trim().toLowerCase()))
                .filter(c -> category == null || category.trim().isEmpty() || category.equalsIgnoreCase("ALL") ||
                        c.getCategory().equalsIgnoreCase(category.trim()))
                .filter(c -> ingredient == null || ingredient.trim().isEmpty() ||
                        c.getIngredients().stream().anyMatch(i -> i.toLowerCase().contains(ingredient.trim().toLowerCase())))
                .filter(c -> minPrice == null || c.getPrice() >= minPrice)
                .filter(c -> maxPrice == null || c.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    // Use case (Cashier): Check stock
    public int checkStock(int cakeId) {
        Cake cake = cakeDAO.getCakeById(cakeId);
        return (cake != null) ? cake.getStock() : -1;
    }

    public List<Cake> getLowStockCakes(int threshold) {
        List<Cake> allCakes = cakeDAO.getAllCakes();
        if (allCakes == null) return new ArrayList<>();

        return allCakes.stream()
                .filter(c -> c.getStock() <= threshold)
                .collect(Collectors.toList());
    }

    // Use case (Cashier): Update cake stock quantity
    public boolean updateStock(int cakeId, int newStock) {
        if (cakeId <= 0 || newStock < 0) {
            return false;
        }
        return cakeDAO.updateStock(cakeId, newStock);
    }
}