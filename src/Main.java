import java.sql.Date;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static ProductManager manager = new ProductManager();

    public static void main(String[] args) {
        int choice = 0;
        while (choice != 8) {
            System.out.println("\n******************** PRODUCT MANAGEMENT ********************");
            System.out.println("1. Danh sách sản phẩm");
            System.out.println("2. Thêm mới sản phẩm");
            System.out.println("3. Cập nhật sản phẩm");
            System.out.println("4. Xóa sản phẩm");
            System.out.println("5. Tìm kiếm sản phẩm theo tên sản phẩm");
            System.out.println("6. Sắp xếp sản phẩm theo giá tăng dần");
            System.out.println("7. Thống kê số lượng sản phẩm theo danh mục");
            System.out.println("8. Thoát");
            System.out.print("Chọn chức năng (1-8): ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1: manager.listProducts("{call get_all_products()}"); break;
                    case 2: addProductMenu(); break;
                    case 3: updateProductMenu(); break;
                    case 4: deleteProductMenu(); break;
                    case 5: searchProductMenu(); break;
                    case 6: manager.listProducts("{call get_products_sorted_by_price()}"); break;
                    case 7: manager.countProductByCatalog(); break;
                    case 8: System.out.println("Tạm biệt!"); break;
                    default: System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập số!");
            }
        }
    }

    private static void addProductMenu() {
        System.out.println("\n--- THÊM SẢN PHẨM MỚI ---");
        Product p = inputProductInfo();
        manager.addProduct(p);
    }

    private static void updateProductMenu() {
        System.out.println("\n--- CẬP NHẬT SẢN PHẨM ---");
        int id = inputInt("Nhập ID sản phẩm cần cập nhật: ");
        if (!manager.checkProductExists(id)) {
            System.out.println("Lỗi: Không tìm thấy sản phẩm có ID " + id);
            return;
        }
        Product p = inputProductInfo();
        manager.updateProduct(id, p);
    }

    private static void deleteProductMenu() {
        System.out.println("\n--- XÓA SẢN PHẨM ---");
        int id = inputInt("Nhập ID sản phẩm cần xóa: ");
        manager.deleteProduct(id);
    }

    private static void searchProductMenu() {
        String name = inputString("Nhập từ khóa tên sản phẩm: ");
        manager.searchProductByName(name);
    }

    // --- HÀM VALIDATE DỮ LIỆU ĐẦU VÀO ---
    private static Product inputProductInfo() {
        String name = inputString("Nhập tên sản phẩm (Not Null): ");
        float price = inputPositiveFloat("Nhập giá sản phẩm (> 0): ");
        String title = inputString("Nhập tiêu đề sản phẩm (Not Null): ");
        String catalog = inputString("Nhập danh mục sản phẩm (Not Null): ");
        boolean status = inputBoolean("Nhập trạng thái (1: Hoạt động, 0: Ngừng HĐ): ");
        Date createdDate = Date.valueOf(LocalDate.now()); // Lấy ngày hiện tại mặc định

        return new Product(name, price, title, createdDate, catalog, status);
    }

    private static String inputString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Lỗi: Dữ liệu không được để trống!");
        }
    }

    private static float inputPositiveFloat(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                float value = Float.parseFloat(scanner.nextLine().trim());
                if (value > 0) return value;
                System.out.println("Lỗi: Giá sản phẩm phải lớn hơn 0!");
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Định dạng số không hợp lệ!");
            }
        }
    }

    private static int inputInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Định dạng số nguyên không hợp lệ!");
            }
        }
    }

    private static boolean inputBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equals("1")) return true;
            if (input.equals("0")) return false;
            System.out.println("Lỗi: Chỉ nhập 1 hoặc 0!");
        }
    }
}