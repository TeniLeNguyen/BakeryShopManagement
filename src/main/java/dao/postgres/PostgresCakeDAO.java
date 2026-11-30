package dao.postgres;

import dao.ICakeDAO;
import dto.Cake;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresCakeDAO implements ICakeDAO {
    private static final String SELECT_CAKES =
            "SELECT c.cake_id, c.code, c.name, cat.name AS category, c.price, c.stock_qty, "
                    + "c.description, c.image_path "
                    + "FROM cakes c JOIN categories cat ON cat.category_id = c.category_id ";

    private static final String SELECT_INGREDIENTS =
            "SELECT ci.cake_id, i.name FROM cake_ingredients ci "
                    + "JOIN ingredients i ON i.ingredient_id = ci.ingredient_id ";

    private static final String UPDATE_STOCK =
            "UPDATE cakes SET stock_qty = ? WHERE cake_id = ?";

    @Override
    public List<Cake> getAllCakes() {
        List<Cake> cakes = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SELECT_CAKES + "ORDER BY c.cake_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cakes.add(mapCake(rs));
                }
            }
            Map<Integer, List<String>> ingredients = loadIngredients(conn, null);
            for (Cake cake : cakes) {
                cake.setIngredients(ingredients.getOrDefault(cake.getId(), new ArrayList<>()));
            }
        } catch (SQLException e) {
            DBConnection.logError("getAllCakes", e);
            return new ArrayList<>();
        }
        return cakes;
    }

    @Override
    public Cake getCakeById(int cakeId) {
        try (Connection conn = DBConnection.getConnection()) {
            Cake cake = null;
            try (PreparedStatement ps = conn.prepareStatement(SELECT_CAKES + "WHERE c.cake_id = ?")) {
                ps.setInt(1, cakeId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cake = mapCake(rs);
                    }
                }
            }
            if (cake != null) {
                Map<Integer, List<String>> ingredients = loadIngredients(conn, cakeId);
                cake.setIngredients(ingredients.getOrDefault(cakeId, new ArrayList<>()));
            }
            return cake;
        } catch (SQLException e) {
            DBConnection.logError("getCakeById", e);
            return null;
        }
    }

    @Override
    public boolean updateStock(int cakeId, int newStock) {
        if (newStock < 0) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STOCK)) {
            ps.setInt(1, newStock);
            ps.setInt(2, cakeId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            DBConnection.logError("updateStock", e);
            return false;
        }
    }

    private Cake mapCake(ResultSet rs) throws SQLException {
        String code = rs.getString("code");
        String description = rs.getString("description");
        String imagePath = rs.getString("image_path");
        String resolvedDesc = (description != null && !description.isBlank())
                ? description
                : (code != null && !code.isBlank() ? "Code: " + code.trim() : "");
        return new Cake(
                rs.getInt("cake_id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getInt("stock_qty"),
                resolvedDesc,
                imagePath != null ? imagePath : "");
    }

    private Map<Integer, List<String>> loadIngredients(Connection conn, Integer cakeId) throws SQLException {
        String sql = SELECT_INGREDIENTS + (cakeId != null ? "WHERE ci.cake_id = ? " : "")
                + "ORDER BY ci.cake_id, i.name";
        Map<Integer, List<String>> result = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (cakeId != null) {
                ps.setInt(1, cakeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>()).add(rs.getString(2));
                }
            }
        }
        return result;
    }
}