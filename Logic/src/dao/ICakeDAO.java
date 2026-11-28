package dao;

import dto.Cake;
import java.util.List;

public interface ICakeDAO {
    List<Cake> getAllCakes();
    Cake getCakeById(int cakeId);
    boolean updateStock(int cakeId, int newStock);
}
