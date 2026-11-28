# Database tier – hướng dẫn chạy

## 1. Tạo database
```
createdb -U postgres bakery_db
psql -U postgres -d bakery_db -f database/schema.sql
psql -U postgres -d bakery_db -f database/seed.sql
```
`schema.sql` xóa và tạo lại toàn bộ bảng; `seed.sql` nạp 40 bánh từ `Cake.xlsx`, 2 tài khoản, 3 khách mẫu và 12 đơn hàng mẫu trong 6 ngày gần nhất.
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

## 7. Ghi chú về dữ liệu 40 bánh
- `cake_id` = cột "No." (1-40), cột `code` = cột "ID" trong Excel (M101...). `Cake` của Controller chưa có trường `code`.
- Loại bánh suy ra từ chữ số đầu của mã: M1xx Sponge Cake, M2xx Cheesecake, M3xx Croissant, M4xx Milk Bread, M5xx Cookie, M6xx Muffin, M7xx Tart, M8xx Other Dessert.
- `image_path` = `pic1` ... `pic40` (tạm). `description` để trống vì file Excel không có.
- Nguyên liệu tách từ cột "Detailed Ingredients" (bỏ phần trong ngoặc, gộp trùng): 79 nguyên liệu.
