# Bakery Shop Management

Hệ thống quản lý tiệm bánh viết bằng **Java** và **PostgreSQL**, theo mô hình **MVC 3 tầng**. Không dùng ORM, không dùng MongoDB, không dùng Spring Boot ở tầng Controller và Database (chỉ giao diện được phép).

## Chức năng

| Người dùng | Chức năng |
| :--- | :--- |
| Customer | Chọn bánh từ menu (thêm món, xóa món, hủy đơn), lọc bánh (theo tên, loại, nguyên liệu, khoảng giá), xem chi tiết sản phẩm, xem lịch sử đơn hàng |
| Cashier | Tính tiền và xử lý thanh toán, xác nhận đơn của khách, xem hồ sơ khách (tìm theo số điện thoại), kiểm tra tồn kho, xem doanh thu theo ngày và nhiều ngày |

Quy tắc kho: đơn của khách ở trạng thái `PENDING` **chưa** trừ kho. Kho chỉ bị trừ khi cashier xác nhận (`CONFIRMED`). Khách chỉ hủy được đơn `PENDING`. Nếu cashier hủy đơn đã `CONFIRMED` thì hàng được cộng lại vào kho. Đơn đã `PAID` không hủy được.

## Kiến trúc 3 tầng

```
GUI (View)  ──>  Controller (bus)  ──>  Database (dao.postgres)  ──>  PostgreSQL
                       │                         ▲
                       └── dùng interface dao.I*DAO và dto ──┘
```

| Tầng | Package (trong module `Logic`) | Nội dung |
| :--- | :--- | :--- |
| View | `src/main/java/com/bakery/bakerymanagementsystem` | Giao diện JavaFX (đăng nhập, Customer, dashboard). Hiện chưa nối với `bus`; màn hình Cashier đang được làm |
| Controller | `bus`, `dto`, `exception`, `dao` (interface) | `AuthBUS`, `CakeBUS`, `OrderBUS`, `ManagementBUS`; các lớp dữ liệu `Cake`, `Order`, `OrderDetail`, `User`, `Customer`, `Cashier`; interface `ICakeDAO`, `IOrderDAO`, `IUserDAO` |
| Database | `dao.postgres`, thư mục `database/` | `PostgresCakeDAO`, `PostgresOrderDAO`, `PostgresUserDAO`, `DBConnection`; `schema.sql`, `seed.sql`. Mọi câu SQL được viết tay và chạy bằng `PreparedStatement` |

`dao.mock` chứa dữ liệu giả để Controller test khi chưa có database. Để dùng PostgreSQL, thay `new MockXxxDAO()` bằng `new PostgresXxxDAO()`.

## Cấu trúc thư mục

```text
BakeryShopManagement/
├── README.md
├── db.properties.example        # mẫu cấu hình kết nối (copy thành db.properties)
├── database/
│   ├── schema.sql               # tạo 7 bảng
│   ├── seed.sql                 # 33 bánh (menu của GUI), tài khoản, khách mẫu, đơn hàng mẫu
│   ├── controller_changes.patch # các chỗ đã sửa nhẹ trong code Controller
│   └── README_DATABASE.md
├── pom.xml, src/main/       # giao diện JavaFX (Maven)
└── Logic/
    ├── lib/postgresql-42.7.2.jar
    └── src/
        ├── bus/                 # Controller: logic nghiệp vụ
        ├── dto/                 # các lớp dữ liệu
        ├── exception/
        ├── dao/                 # interface của tầng Database
        │   ├── mock/            # DAO giả (dữ liệu trong bộ nhớ)
        │   └── postgres/        # DAO thật dùng PostgreSQL
        └── main/                # MainTest (Mock), PostgresDemoTest (PostgreSQL)
```

## Cài đặt và chạy

1. Cài **JDK** (đúng phiên bản trong `pom.xml`) và **PostgreSQL**.
2. Tạo database và nạp dữ liệu:
   ```
   createdb -U postgres bakery_db
   psql -U postgres -d bakery_db -f database/schema.sql
   psql -U postgres -d bakery_db -f database/seed.sql
   ```
3. Copy `db.properties.example` thành `db.properties` (cùng thư mục với README này) và sửa user, password PostgreSQL của bạn. File này không được commit.
4. Trong IntelliJ: File > Project Structure > Libraries > + > Java > chọn `Logic/lib/postgresql-42.7.2.jar`.
5. Chạy `main.PostgresDemoTest` để xem toàn bộ luồng Customer và Cashier in ra terminal (mong đợi dòng cuối `RESULT: 42 passed, 0 failed`). Chạy lại `schema.sql` và `seed.sql` trước mỗi lần chạy vì chương trình thay đổi dữ liệu.

## Tài khoản đăng nhập

| Vai trò | Username | Password |
| :--- | :--- | :--- |
| Customer | `Customer` | `1234` |
| Cashier | `Cashier` | `5678` |

Mật khẩu được lưu dạng bcrypt (pgcrypto) và kiểm tra ngay trong PostgreSQL.

## Phân công

| Thành viên | Vai trò | Phần việc |
| :--- | :--- | :--- |
| [Tên] | Database | `database/`, `dao.postgres` |
| [Tên] | Controller | `bus`, `dto`, `exception`, interface `dao`, `dao.mock` |
| [Tên] | GUI | Giao diện web |

## Quy trình Git

1. Không push trực tiếp lên nhánh `main`.
2. Mỗi tính năng tạo một nhánh riêng từ `main`:
   ```
   git checkout main
   git pull origin main
   git checkout -b feature/ten-tinh-nang
   ```
3. Hoàn thành thì tạo Pull Request để cả nhóm review rồi merge vào `main`.
