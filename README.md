# Library WebApp

Ứng dụng web Jakarta Servlet (JDK 17) quản lý sách với các chức năng:
- Thêm, xóa, cập nhật sách
- Liệt kê toàn bộ sách
- Tìm tiêu đề chứa "Lập trình" (không phân biệt hoa thường, bỏ dấu)
- Lấy tối đa K sách có giá <= P (sắp xếp giá tăng)
- Nhập danh sách tác giả và liệt kê sách thuộc các tác giả này

## Yêu cầu môi trường
- JDK 17
- Maven 3.9+

## Chạy nhanh (Jetty)
```bash
mvn clean package
mvn "-Djetty.http.port=8082" jetty:run
```
Ứng dụng chạy tại: http://localhost:8082/books

## Cấu trúc chính
- src/main/java/com/example/library/BookServlet.java: Servlet và giao diện HTML.
- src/main/java/com/example/library/BookRepository.java: Kho dữ liệu trong bộ nhớ.
- src/main/java/com/example/library/Book.java: Model sách.
- src/main/java/com/example/library/TextUtils.java: Chuẩn hóa chuỗi, bỏ dấu.
- src/main/webapp/index.jsp: Trang vào ứng dụng.
- src/main/webapp/WEB-INF/web.xml: Cấu hình servlet.

## Ghi chú
- Dữ liệu được lưu trong bộ nhớ (reset khi khởi động lại).
- Các thao tác thực hiện qua biểu mẫu HTML ở trang /books.
