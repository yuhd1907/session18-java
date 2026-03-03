import java.sql.*;

public class ProductManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/ProductManagement";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1907"; // Đổi mật khẩu của bạn

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void listProducts(String queryCall) {
        try (Connection conn = getConnection();
             CallableStatement stmt = conn.prepareCall(queryCall);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n--- DANH SÁCH SẢN PHẨM ---");
            System.out.printf("%-5s | %-20s | %-10s | %-20s | %-12s | %-15s | %-10s\n",
                    "ID", "Tên SP", "Giá", "Tiêu đề", "Ngày tạo", "Danh mục", "Trạng thái");
            System.out.println("--------------------------------------------------------------------------------------------------------");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d | %-20s | %-10.2f | %-20s | %-12s | %-15s | %-10s\n",
                        rs.getInt("id"), rs.getString("name"), rs.getFloat("price"),
                        rs.getString("title"), rs.getDate("created"), rs.getString("catalog"),
                        rs.getBoolean("status") ? "Hoạt động" : "Ngừng HĐ");
            }
            if (!hasData) System.out.println("Không có sản phẩm nào.");
        } catch (SQLException e) {
            System.out.println("Lỗi truy vấn: " + e.getMessage());
        }
    }

    public void addProduct(Product p) {
        String query = "CALL add_product(?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            try (CallableStatement stmt = conn.prepareCall(query)) {
                stmt.setString(1, p.getName());
                stmt.setFloat(2, p.getPrice());
                stmt.setString(3, p.getTitle());
                stmt.setDate(4, p.getCreatedDate());
                stmt.setString(5, p.getCatalog());
                stmt.setBoolean(6, p.isStatus());
                stmt.execute();
            }

            conn.commit(); // Commit Transaction nếu thành công
            System.out.println("=> Thêm sản phẩm thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi CSDL khi thêm (Có thể do trùng Tên SP): " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    public void updateProduct(int id, Product p) {
        String query = "CALL update_product(?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            try (CallableStatement stmt = conn.prepareCall(query)) {
                stmt.setInt(1, id);
                stmt.setString(2, p.getName());
                stmt.setFloat(3, p.getPrice());
                stmt.setString(4, p.getTitle());
                stmt.setDate(5, p.getCreatedDate());
                stmt.setString(6, p.getCatalog());
                stmt.setBoolean(7, p.isStatus());
                stmt.execute();
            }

            conn.commit(); // Commit
            System.out.println("=> Cập nhật sản phẩm thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi CSDL khi cập nhật: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    public void deleteProduct(int id) {
        String query = "CALL delete_product(?)";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            try (CallableStatement stmt = conn.prepareCall(query)) {
                stmt.setInt(1, id);
                stmt.execute();
            }

            conn.commit(); // Commit
            System.out.println("=> Xóa sản phẩm thành công (nếu ID tồn tại)!");
        } catch (SQLException e) {
            System.out.println("Lỗi CSDL khi xóa: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    public void searchProductByName(String name) {
        String query = "{call search_product_by_name(?)}";
        try (Connection conn = getConnection();
             CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n--- KẾT QUẢ TÌM KIẾM ---");
                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    System.out.printf("ID: %d | Tên: %s | Giá: %.2f | Danh mục: %s\n",
                            rs.getInt("id"), rs.getString("name"), rs.getFloat("price"), rs.getString("catalog"));
                }
                if (!hasData) System.out.println("Không tìm thấy sản phẩm.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    public void countProductByCatalog() {
        String query = "{call count_product_by_catalog()}";
        try (Connection conn = getConnection();
             CallableStatement stmt = conn.prepareCall(query);
             ResultSet rs = stmt.executeQuery()) {
            System.out.println("\n--- THỐNG KÊ THEO DANH MỤC ---");
            while (rs.next()) {
                System.out.printf("Danh mục: %-15s | Số lượng: %d\n", rs.getString("catalog"), rs.getLong("total"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi CSDL: " + e.getMessage());
        }
    }

    // Hàm phụ trợ kiểm tra tồn tại
    public boolean checkProductExists(int id) {
        String query = "{call get_product_by_id(?)}";
        try (Connection conn = getConnection();
             CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { return false; }
    }
}