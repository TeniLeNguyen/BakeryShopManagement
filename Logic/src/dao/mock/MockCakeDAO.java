package dao.mock;

import dao.ICakeDAO;
import dto.Cake;
import java.util.ArrayList;
import java.util.List;

public class MockCakeDAO implements ICakeDAO {
    private static final List<Cake> cakes = new ArrayList<>();

    static {
        cakes.add(new Cake(1, "Strawberry Shortcake", "Birthday Cake", 25.00, 10, "Vanilla sponge cake layered with fresh strawberries and whipped cream", "strawberry.png"));
        cakes.add(new Cake(2, "Classic Tiramisu", "Pastry", 6.50, 15, "Espresso-soaked ladyfingers with rich mascarpone cream and cocoa", "tiramisu.png"));
        cakes.add(new Cake(3, "Salted Egg Croissant", "Bakery", 4.50, 3, "Flaky buttery croissant filled with lava salted egg yolk custard", "croissant.png"));
        cakes.add(new Cake(4, "Dark Chocolate Truffle", "Birthday Cake", 28.00, 5, "Rich 70% dark chocolate ganache cake", "chocolate.png"));
        cakes.add(new Cake(5, "Passion Fruit Mousse", "Pastry", 5.50, 20, "Light and tangy tropical passion fruit mousse", "passionfruit.png"));
    }

    @Override
    public List<Cake> getAllCakes() {
        return new ArrayList<>(cakes);
    }

    @Override
    public Cake getCakeById(int cakeId) {
        return cakes.stream()
                .filter(c -> c.getId() == cakeId)
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean updateStock(int cakeId, int newStock) {
        Cake cake = getCakeById(cakeId);
        if (cake != null && newStock >= 0) {
            cake.setStock(newStock);
            return true;
        }
        return false;
    }
}
