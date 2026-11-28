# Database tier – hướng dẫn chạy

## 1. Tạo database
```
createdb -U postgres bakery_db
psql -U postgres -d bakery_db -f database/schema.sql
psql -U postgres -d bakery_db -f database/seed.sql
```
`schema.sql` xóa và tạo lại toàn bộ bảng; `seed.sql` nạp 33 bánh (menu của GUI), 2 tài khoản, 3 khách mẫu và 12 đơn hàng mẫu trong 6 ngày gần nhất.
Tài khoản đăng nhập: `Customer / 1234`, `Cashier / 5678` (mật khẩu lưu dạng bcrypt bằng pgcrypto).

## 2. Cấu hình kết nối
Copy `db.properties.example` thành `db.properties` ở thư mục gốc của project (cùng cấp `README.md`) rồi sửa user/password.
File `db.properties` đã nằm trong `.gitignore`.

## 3. Thêm JDBC driver vào IntelliJ
File > Project Structure > Libraries > + > Java > chọn `Logic/lib/postgresql-42.7.2.jar`.

## 4. Chạy thử
Chạy lại `schema.sql` + `seed.sql`, rồi chạy `main.PostgresDemoTest` (42 kiểm tra, kỳ vọng "RESULT: 42 passed, 0 failed").

## 5. Code mới của tầng Database (package `dao.postgres`)
- `DBConnection`, `PostgresCakeDAO`, `PostgresUserDAO`, `PostgresOrderDAO` (implements các interface `ICakeDAO`, `IUserDAO`, `IOrderDAO` của Controller).
- Để chuyển từ Mock sang PostgreSQL chỉ cần đổi `new MockXxxDAO()` thành `new PostgresXxxDAO()`.

## 6. Các file của Controller đã sửa nhỏ (xem `controller_changes.patch`)
- `dto/Cake.java`: thêm `List<String> ingredients` (xem nguyên liệu, lọc theo nguyên liệu).
- `dao/IOrderDAO.java`, `dao/mock/MockOrderDAO.java`: thêm `getRevenueByDateRange(from, to)` (doanh thu nhiều ngày cho biểu đồ).
- `bus/ManagementBUS.java`: thêm `getRevenueByDateRange(from, to)`.
- `bus/CakeBUS.java`: thêm `filterCakes(keyword, category, ingredient, minPrice, maxPrice)`; bản 4 tham số gọi lại bản này.

## 7. Ghi chú về dữ liệu 33 bánh
- Nhóm thống nhất dùng 33 bánh như menu của GUI (M101-M704). 7 bánh M801-M807 trong `Cake.xlsx` không đưa vào.
- `cake_id` = cột "No." (1-33), cột `code` = cột "ID" (M101...). `Cake` của Controller chưa có trường `code`.
- Tên bánh và tên loại (Sponge Cake, Cheesecake, Croissant, Milk Bread, Cookies, Muffins, Tarts) lấy theo GUI; giá, tồn kho, nguyên liệu lấy từ `Cake.xlsx`.
- `image_path` là đường dẫn ảnh trong resources của GUI, ví dụ `images/products/M101.jpg - Vanilla Sponge Cake Slice.jpg` (tính từ `com/bakery/bakerymanagementsystem/`).
- `description` để trống vì file Excel không có.
- Nguyên liệu tách từ cột "Detailed Ingredients" (bỏ phần trong ngoặc, gộp trùng): 62 nguyên liệu.

## 8. Nối giao diện (màn hình Cashier) với database
Tầng Database chỉ cần JDK có `java.sql`, PostgreSQL driver và file `db.properties`. Phía GUI/Controller cần làm:
1. `pom.xml`: thêm dependency `org.postgresql:postgresql`. `module-info.java`: thêm `requires java.sql;`.
2. Đưa các package `bus`, `dto`, `dao`, `exception` (thư mục `Logic/src`) vào `src/main/java` để cùng một module với GUI.
3. Tạo DAO và BUS một lần (ví dụ ở lớp khởi động) rồi đưa cho các màn hình:
```java
PostgresUserDAO userDAO = new PostgresUserDAO();
PostgresCakeDAO cakeDAO = new PostgresCakeDAO();
PostgresOrderDAO orderDAO = new PostgresOrderDAO();
AuthBUS authBUS = new AuthBUS(userDAO);
CakeBUS cakeBUS = new CakeBUS(cakeDAO);
OrderBUS orderBUS = new OrderBUS(orderDAO, cakeDAO);
ManagementBUS managementBUS = new ManagementBUS(userDAO, orderDAO);
```
4. Các hàm cho màn hình Cashier (đã chạy thử trong `main.PostgresDemoTest`):

| Chức năng | Hàm |
| :--- | :--- |
| Đăng nhập | `authBUS.login(username, password)` (null nếu sai), `AuthBUS.isCashier()` |
| Danh sách đơn chờ | `orderBUS.getPendingOrders()` |
| Xác nhận đơn (trừ kho) | `orderBUS.confirmOrder(orderId)` hoặc `confirmOrder(order)` |
| Hủy đơn (hoàn kho nếu đã xác nhận) | `orderBUS.cancelOrder(orderId)` |
| Tính tiền, thanh toán | `orderBUS.calculateChange(total, paid)`, `orderBUS.processTransaction(order, paid)` |
| Kiểm tra tồn kho | `cakeBUS.getLowStockCakes(threshold)`, `cakeBUS.checkStock(cakeId)`, `cakeBUS.getMenu()` |
| Hồ sơ khách (tên hoặc số điện thoại) | `managementBUS.searchCustomers(keyword)`, `managementBUS.viewCustomerProfile(id)` |
| Doanh thu một ngày | `managementBUS.calculateDailyRevenue(date)` |
| Doanh thu nhiều ngày (biểu đồ) | `managementBUS.getRevenueByDateRange(from, to)` trả về `Map<LocalDate, Double>`, ngày không có đơn có giá trị 0 |

Customer: `cakeBUS.getMenu()`, `filterCakes(...)`, `getProductDetails(id)`, `orderBUS.addItemToCart/placeOrder/cancelOrder/getMyOrderHistory`.
