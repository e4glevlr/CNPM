# PHA CÀI ĐẶT

**Phạm vi phụ trách (Đức Anh):** Use case *Quản lý cơ sở dữ liệu thực phẩm* và Use case *Quản lý gói tư vấn*.

Phần này trình bày cách cài đặt và ghép nối các module trong hệ thống quản lý trung tâm tư vấn dinh dưỡng **Liquid Nutrition**. Hệ thống được triển khai tuân thủ mô hình kiến trúc ba lớp **MVC (Model – View – Controller/DAO)**, nhưng được tổ chức mã nguồn theo hướng **chia gói theo tính năng (feature-based / package-by-feature)**: mỗi phân hệ nghiệp vụ (food, booking, customer, payment, report) tự chứa ba tầng con `model`, `dao`, `view` của riêng nó; các thành phần dùng chung được gom vào gói `common`.

Cách tổ chức này vẫn giữ nguyên nguyên tắc tách bạch trách nhiệm của MVC: Giao diện (View) không chứa logic truy xuất hệ quản trị CSDL, tầng DAO không chứa thành phần hiển thị, và Model chỉ lưu trữ trạng thái cấu trúc dữ liệu. Đồng thời nó giúp mỗi thành viên phát triển một phân hệ độc lập, hạn chế xung đột khi làm việc nhóm.

Hệ thống phục vụ 3 tác nhân chính:

- **Consultant (Nhân viên tư vấn):** Tiếp nhận yêu cầu, tìm kiếm/thêm mới hồ sơ khách hàng, gộp gói dịch vụ thành liệu trình, điều phối đặt lịch hẹn, xử lý thanh toán và lập hóa đơn.
- **Nutritionist (Chuyên gia dinh dưỡng):** Tra cứu thư viện thực phẩm, tính toán định lượng vi chất và calo tiêu chuẩn để thiết lập thực đơn cá nhân hóa cho từng khách hàng.
- **Manager (Người quản lý):** Quản lý toàn diện danh mục nhân sự, khách hàng, thực phẩm, gói tư vấn và theo dõi báo cáo thống kê về doanh thu, lưu lượng.

## Bảng mô tả vai trò các Package

| Package | Vai trò trong hệ thống |
|---|---|
| `com.liquidnutrition` | Chứa lớp khởi chạy ứng dụng: `App`. |
| `com.liquidnutrition.common.model` | Thực thể dùng chung cho nhiều phân hệ: `User`, `Client`. |
| `com.liquidnutrition.common.dao` | Lớp cơ sở quản lý kết nối CSDL dùng chung: `DAO`. |
| `com.liquidnutrition.common.util` | Tiện ích định dạng dữ liệu: `Money`, `DateUtil`. |
| `com.liquidnutrition.common.view` | Màn hình dùng chung: `LoginFrm`, `ManagerHomeFrm`, `ConsultantHomeFrm`, `NutritionistHomeFrm`, `ManagerReportFrm`. |
| **`com.liquidnutrition.food.model`** | **Thực thể danh mục: `Food`, `Package`.** |
| **`com.liquidnutrition.food.dao`** | **Truy cập CSDL danh mục: `FoodDAO`, `PackageDAO`.** |
| **`com.liquidnutrition.food.view`** | **Giao diện quản lý danh mục: `FoodManageFrm`, `FoodInfoFrm`, `PackageManageFrm`, `PackageInfoFrm`.** |
| `com.liquidnutrition.booking.{model,dao,view}` | Phân hệ đặt lịch & thực đơn: `Booking`, `BookedPackage`, `AssignedMenu`, `MenuItem`, `BookingDAO`, `AssignedMenuDAO`, `BookSessionFrm`, `EditBookingFrm`, `SearchBookingFrm`, `AssignMenuFrm`, `SearchFoodFrm`, `SearchProfileFrm`. |
| `com.liquidnutrition.customer.{dao,view}` | Phân hệ nhân sự & khách hàng: `UserDAO`, `ClientDAO`, `StaffInfoFrm`, `SearchStaffFrm`, `ClientInfoFrm`, `SearchClientFrm`. |
| `com.liquidnutrition.payment.{model,dao,view}` | Phân hệ thanh toán: `Bill`, `PackageStat`, `BillDAO`, `PackageStatDAO`, `PaymentListFrm`, `BillDetailFrm`, `PackageReportFrm`. |
| `com.liquidnutrition.report.{model,dao,view}` | Phân hệ thống kê: `RevenueStat`, `TrafficStat`, `StatDAO`, `RevenueReportFrm`, `TrafficStatFrm`. |

> **Phạm vi cài đặt của Đức Anh** (in đậm ở trên) tập trung tại gói `com.liquidnutrition.food.*`, sử dụng lại hạ tầng dùng chung `common.dao.DAO`, `common.util.Money`, `common.model.User` và màn hình `common.view.ManagerHomeFrm`.

## 1. Cấu trúc thư mục

```
CNPM
└── src
    ├── main/java/com/liquidnutrition
    │   ├── App.java                       (Điểm khởi chạy ứng dụng)
    │   │
    │   ├── common
    │   │   ├── dao   → DAO.java
    │   │   ├── model → User.java, Client.java
    │   │   ├── util  → Money.java, DateUtil.java
    │   │   └── view  → LoginFrm, ManagerHomeFrm, ConsultantHomeFrm,
    │   │              NutritionistHomeFrm, ManagerReportFrm
    │   │
    │   ├── food                           ◀── PHẠM VI ĐỨC ANH
    │   │   ├── dao   → FoodDAO.java, PackageDAO.java
    │   │   ├── model → Food.java, Package.java
    │   │   └── view  → FoodManageFrm.java, FoodInfoFrm.java,
    │   │              PackageManageFrm.java, PackageInfoFrm.java
    │   │
    │   ├── booking
    │   │   ├── dao   → BookingDAO.java, AssignedMenuDAO.java
    │   │   ├── model → Booking.java, BookedPackage.java, AssignedMenu.java, MenuItem.java
    │   │   └── view  → BookSessionFrm, EditBookingFrm, SearchBookingFrm,
    │   │              AssignMenuFrm, SearchFoodFrm, SearchProfileFrm
    │   │
    │   ├── customer
    │   │   ├── dao   → UserDAO.java, ClientDAO.java
    │   │   └── view  → StaffInfoFrm, SearchStaffFrm, ClientInfoFrm, SearchClientFrm
    │   │
    │   ├── payment
    │   │   ├── dao   → BillDAO.java, PackageStatDAO.java
    │   │   ├── model → Bill.java, PackageStat.java
    │   │   └── view  → PaymentListFrm, BillDetailFrm, PackageReportFrm
    │   │
    │   └── report
    │       ├── dao   → StatDAO.java
    │       ├── model → RevenueStat.java, TrafficStat.java
    │       └── view  → RevenueReportFrm, TrafficStatFrm
    │
    └── test/java/com/liquidnutrition/dao
        ├── DbTestSupport.java
        ├── FoodDAOTest.java
        ├── PackageDAOTest.java
        └── BookingDAOTest.java
```

## 2. Cài đặt các lớp thực thể (package `food.model`)

Các lớp thực thể (Entity Classes) đại diện cho các bảng trong CSDL, đóng vai trò đối tượng truyền tải dữ liệu (DTO) giữa tầng DAO và tầng View. Mỗi lớp đều `implements Serializable` và tuân thủ nguyên tắc đóng gói (Encapsulation) với các phương thức Get/Set.

### a. Lớp `Food.java`

Lưu trữ dữ liệu Món ăn / Thực phẩm phục vụ thư viện tính toán định lượng vi chất. Khai báo đầy đủ các chỉ số dinh dưỡng (`calories`, `protein`, `carbs`, `fat`, `fiber`) và trường `description`.

```java
package com.liquidnutrition.food.model;

import java.io.Serializable;

/** Lop thuc the Mon an / Thuc pham trong co so du lieu dinh duong. */
public class Food implements Serializable {
    private int id;
    private String foodCode;
    private String category;
    private String name;
    private String description;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private double fiber;

    public Food() {
        super();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFoodCode() { return foodCode; }
    public void setFoodCode(String foodCode) { this.foodCode = foodCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
    public double getFiber() { return fiber; }
    public void setFiber(double fiber) { this.fiber = fiber; }
}
```

### b. Lớp `Package.java`

Đại diện cho danh mục Gói tư vấn / Giáo án dinh dưỡng mà trung tâm cung cấp. Lớp có các thuộc tính `packageCode`, `maxDuration` và ghi đè `toString()` để tiện hiển thị lên giao diện (ComboBox).

```java
package com.liquidnutrition.food.model;

import java.io.Serializable;

/** Lop thuc the Goi tu van / Giao an dinh duong. */
public class Package implements Serializable {
    private int id;
    private String packageCode;
    private String name;
    private int maxDuration;
    private String description;
    private double price;

    public Package() {
        super();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPackageCode() { return packageCode; }
    public void setPackageCode(String packageCode) { this.packageCode = packageCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getMaxDuration() { return maxDuration; }
    public void setMaxDuration(int maxDuration) { this.maxDuration = maxDuration; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return packageCode + " - " + name;
    }
}
```

> **Lưu ý về thực thể dùng chung:** Hai use case này còn tham chiếu tới các lớp `User` (tài khoản/nhân sự, dùng để truyền danh tính người quản lý vào màn hình) nằm ở `common.model`. Các lớp này thuộc phạm vi cài đặt của thành viên khác nên không trình bày lại ở đây.

## 3. Cài đặt các lớp DAO

Các lớp trong tầng DAO (Data Access Object) chịu trách nhiệm kết nối hệ quản trị CSDL **MySQL** và thực thi các thao tác CRUD. Dữ liệu sau truy vấn được ánh xạ (map) vào các đối tượng Thực thể để trả về cho tầng View.

### a. Lớp `DAO.java` (gói `common.dao`)

Lớp cơ sở quản lý kết nối CSDL theo mẫu **Singleton**: toàn hệ thống dùng chung một phiên kết nối tĩnh `Connection con`, giúp tối ưu bộ nhớ và tránh nghẽn cổ chai. Cấu hình kết nối linh hoạt, ưu tiên đọc từ biến môi trường (`DB_URL`, `DB_USER`, `DB_PASSWORD`) trước khi dùng giá trị mặc định trỏ tới CSDL `liquid_nutrition` trên localhost.

```java
package com.liquidnutrition.common.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lop co so (Base class) chua bien ket noi tinh {@code Connection con}.
 * Ap dung mau Singleton: toan he thong dung chung mot phien ket noi MySQL.
 *
 * Cau hinh ket noi co the ghi de qua bien moi truong:
 *   DB_URL, DB_USER, DB_PASSWORD
 * Mac dinh tro toi CSDL liquid_nutrition tren localhost (xem docker-compose.yml).
 */
public class DAO {
    public static Connection con;

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public DAO() {
        if (con == null) {
            String dbUrl = env("DB_URL",
                    "jdbc:mysql://localhost:3306/liquid_nutrition"
                            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");
            String dbClass = "com.mysql.cj.jdbc.Driver";
            String username = env("DB_USER", "root");
            String password = env("DB_PASSWORD", "root");

            try {
                Class.forName(dbClass);
                con = DriverManager.getConnection(dbUrl, username, password);
                System.out.println("Ket noi CSDL Liquid Nutrition thanh cong!");
            } catch (ClassNotFoundException | SQLException e) {
                System.out.println("Loi ket noi CSDL: " + e.getMessage());
            }
        }
    }
}
```

### b. Lớp `FoodDAO.java` (gói `food.dao`)

Xử lý nghiệp vụ truy xuất dữ liệu danh mục Thực phẩm. Kế thừa từ `common.dao.DAO` để dùng lại kết nối tĩnh, đồng thời tách riêng hàm `bind` (gán giá trị cho truy vấn) và `map` (chuyển `ResultSet` thành `Food`) để tái sử dụng cao.

```java
package com.liquidnutrition.food.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.food.model.Food;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO quan ly danh muc thuc pham. */
public class FoodDAO extends DAO {
    public FoodDAO() {
        super();
    }

    public boolean addFood(Food f) {
        String sql = "INSERT INTO tblFood(foodCode, category, name, description, calories, protein, carbs, fat, fiber) "
                + "VALUES(?,?,?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, f);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                f.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Food> searchFood(String keyword) {
        ArrayList<Food> list = new ArrayList<>();
        String sql = "SELECT * FROM tblFood WHERE name LIKE ? OR foodCode LIKE ? ORDER BY name";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateFood(Food f) {
        String sql = "UPDATE tblFood SET foodCode = ?, category = ?, name = ?, description = ?, "
                + "calories = ?, protein = ?, carbs = ?, fat = ?, fiber = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps, f);
            ps.setInt(10, f.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteFood(int id) {
        String sql = "DELETE FROM tblFood WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, Food f) throws SQLException {
        ps.setString(1, f.getFoodCode());
        ps.setString(2, f.getCategory());
        ps.setString(3, f.getName());
        ps.setString(4, f.getDescription());
        ps.setDouble(5, f.getCalories());
        ps.setDouble(6, f.getProtein());
        ps.setDouble(7, f.getCarbs());
        ps.setDouble(8, f.getFat());
        ps.setDouble(9, f.getFiber());
    }

    private Food map(ResultSet rs) throws SQLException {
        Food f = new Food();
        f.setId(rs.getInt("id"));
        f.setFoodCode(rs.getString("foodCode"));
        f.setCategory(rs.getString("category"));
        f.setName(rs.getString("name"));
        f.setDescription(rs.getString("description"));
        f.setCalories(rs.getDouble("calories"));
        f.setProtein(rs.getDouble("protein"));
        f.setCarbs(rs.getDouble("carbs"));
        f.setFat(rs.getDouble("fat"));
        f.setFiber(rs.getDouble("fiber"));
        return f;
    }
}
```

### c. Lớp `PackageDAO.java` (gói `food.dao`)

Thực thi các truy vấn liên quan đến Gói tư vấn dinh dưỡng. Cung cấp đa dạng phương thức tìm kiếm (`searchPackage`, `findAll`, `getById`) để phục vụ nhiều luồng kịch bản (quản lý danh mục và đặt lịch).

```java
package com.liquidnutrition.food.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.food.model.Package;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO quan ly goi tu van / giao an dinh duong. */
public class PackageDAO extends DAO {
    public PackageDAO() {
        super();
    }

    public ArrayList<Package> searchPackage(String keyword) {
        ArrayList<Package> list = new ArrayList<>();
        String sql = "SELECT * FROM tblPackage WHERE name LIKE ? OR packageCode LIKE ? ORDER BY name";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lay tat ca goi (phuc vu man hinh dat lich). */
    public ArrayList<Package> findAll() {
        return searchPackage("");
    }

    public Package getById(int id) {
        String sql = "SELECT * FROM tblPackage WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addPackage(Package p) {
        String sql = "INSERT INTO tblPackage(packageCode, name, maxDuration, description, price) VALUES(?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, p);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                p.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePackage(Package p) {
        String sql = "UPDATE tblPackage SET packageCode = ?, name = ?, maxDuration = ?, description = ?, price = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps, p);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePackage(int id) {
        String sql = "DELETE FROM tblPackage WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, Package p) throws SQLException {
        ps.setString(1, p.getPackageCode());
        ps.setString(2, p.getName());
        ps.setInt(3, p.getMaxDuration());
        ps.setString(4, p.getDescription());
        ps.setDouble(5, p.getPrice());
    }

    private Package map(ResultSet rs) throws SQLException {
        Package p = new Package();
        p.setId(rs.getInt("id"));
        p.setPackageCode(rs.getString("packageCode"));
        p.setName(rs.getString("name"));
        p.setMaxDuration(rs.getInt("maxDuration"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        return p;
    }
}
```

## 4. Cài đặt các lớp giao diện (package `food.view`)

Các lớp trong gói `food.view` được xây dựng bằng thư viện đồ họa **Java Swing**, là tầng View phục vụ tác nhân Người quản lý (Manager). Các lớp này tuân thủ MVC: không truy xuất CSDL trực tiếp mà chỉ tiếp nhận thao tác người dùng, gọi DAO tương ứng và cập nhật kết quả lên `JTable` / `JOptionPane`.

### a. Lớp `FoodManageFrm.java`

Giao diện quản lý danh mục thực phẩm: tìm kiếm món ăn, hiển thị danh sách dạng bảng và cung cấp các nút Thêm / Sửa / Xóa / Quay lại. Sử dụng `DefaultTableModel` (khóa không cho sửa trực tiếp ô) để quản lý dữ liệu động của bảng; nút "Quay lại" mở `ManagerHomeFrm`.

```java
package com.liquidnutrition.food.view;
import com.liquidnutrition.common.view.ManagerHomeFrm;

import com.liquidnutrition.food.dao.FoodDAO;
import com.liquidnutrition.food.model.Food;
import com.liquidnutrition.common.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Quan ly danh muc thuc pham: tim kiem, them, sua, xoa. */
public class FoodManageFrm extends JFrame implements ActionListener {
    private final User user;
    private final FoodDAO foodDAO = new FoodDAO();

    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnAdd = new JButton("Thêm mới");
    private final JButton btnEdit = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã món", "Loại TP", "Tên món", "Calo", "Protein", "Carbs", "Fat", "Fiber"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Food> listFood = new ArrayList<>();

    public FoodManageFrm(User user) {
        super("Quản lý danh mục Thực phẩm");
        this.user = user;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Từ khóa:"));
        top.add(txtKeyword);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        for (JButton b : new JButton[]{btnSearch, btnAdd, btnEdit, btnDelete, btnBack}) {
            b.addActionListener(this);
        }

        setSize(820, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadData("");
    }

    private void loadData(String keyword) {
        listFood = foodDAO.searchFood(keyword);
        model.setRowCount(0);
        for (Food f : listFood) {
            model.addRow(new Object[]{f.getFoodCode(), f.getCategory(), f.getName(),
                    f.getCalories(), f.getProtein(), f.getCarbs(), f.getFat(), f.getFiber()});
        }
    }

    private Food selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một món ăn trong bảng!");
            return null;
        }
        return listFood.get(row);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            loadData(txtKeyword.getText().trim());
        } else if (s == btnAdd) {
            new FoodInfoFrm(this, null).setVisible(true);
        } else if (s == btnEdit) {
            Food f = selected();
            if (f != null) new FoodInfoFrm(this, f).setVisible(true);
        } else if (s == btnDelete) {
            Food f = selected();
            if (f == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Xóa món \"" + f.getName() + "\"?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (foodDAO.deleteFood(f.getId())) {
                    reload();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!");
                }
            }
        } else if (s == btnBack) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        }
    }

    /** Goi lai sau khi them/sua tu FoodInfoFrm. */
    void reload() {
        loadData(txtKeyword.getText().trim());
    }
}
```

### b. Lớp `FoodInfoFrm.java`

Form nhập liệu thông tin thực phẩm, kế thừa `JDialog` (hộp thoại chặn tương tác cửa sổ cha). Form tái sử dụng cho cả hai chế độ: **Thêm mới** (truyền `null`) và **Cập nhật** (truyền vào một `Food` có sẵn — khi sửa, ô Mã món bị khóa). Có kiểm tra hợp lệ (bắt buộc Mã/Tên, các chỉ số phải là số) trước khi gọi DAO; sau khi lưu thành công gọi `parent.reload()`.

```java
package com.liquidnutrition.food.view;

import com.liquidnutrition.food.dao.FoodDAO;
import com.liquidnutrition.food.model.Food;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua thong tin mot mon an (mode ADD khi food == null). */
public class FoodInfoFrm extends JDialog implements ActionListener {
    private final FoodManageFrm parent;
    private final FoodDAO foodDAO = new FoodDAO();
    private final Food currentFood; // null => them moi

    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtCategory = new JTextField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtDesc = new JTextField(15);
    private final JTextField txtCalories = new JTextField(15);
    private final JTextField txtProtein = new JTextField(15);
    private final JTextField txtCarbs = new JTextField(15);
    private final JTextField txtFat = new JTextField(15);
    private final JTextField txtFiber = new JTextField(15);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public FoodInfoFrm(FoodManageFrm parent, Food food) {
        super(parent, food == null ? "Thêm món ăn" : "Sửa món ăn", true);
        this.parent = parent;
        this.currentFood = food;

        JPanel form = new JPanel(new GridLayout(9, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addRow(form, "Mã món:", txtCode);
        addRow(form, "Loại TP:", txtCategory);
        addRow(form, "Tên món:", txtName);
        addRow(form, "Mô tả:", txtDesc);
        addRow(form, "Calo:", txtCalories);
        addRow(form, "Protein:", txtProtein);
        addRow(form, "Carbs:", txtCarbs);
        addRow(form, "Fat:", txtFat);
        addRow(form, "Fiber:", txtFiber);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (food != null) {
            txtCode.setText(food.getFoodCode());
            txtCode.setEditable(false); // Ma mon la dinh danh - khoa
            txtCategory.setText(food.getCategory());
            txtName.setText(food.getName());
            txtDesc.setText(food.getDescription());
            txtCalories.setText(String.valueOf(food.getCalories()));
            txtProtein.setText(String.valueOf(food.getProtein()));
            txtCarbs.setText(String.valueOf(food.getCarbs()));
            txtFat.setText(String.valueOf(food.getFat()));
            txtFiber.setText(String.valueOf(food.getFiber()));
        }

        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        pack();
        setLocationRelativeTo(parent);
    }

    private void addRow(JPanel p, String label, JComponent field) {
        p.add(new JLabel(label));
        p.add(field);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            return;
        }
        if (txtCode.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã món và Tên món không được để trống!");
            return;
        }
        Food f = currentFood == null ? new Food() : currentFood;
        try {
            f.setFoodCode(txtCode.getText().trim());
            f.setCategory(txtCategory.getText().trim());
            f.setName(txtName.getText().trim());
            f.setDescription(txtDesc.getText().trim());
            f.setCalories(parse(txtCalories.getText()));
            f.setProtein(parse(txtProtein.getText()));
            f.setCarbs(parse(txtCarbs.getText()));
            f.setFat(parse(txtFat.getText()));
            f.setFiber(parse(txtFiber.getText()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Các chỉ số dinh dưỡng phải là số!");
            return;
        }

        boolean ok = currentFood == null ? foodDAO.addFood(f) : foodDAO.updateFood(f);
        if (ok) {
            JOptionPane.showMessageDialog(this, currentFood == null
                    ? "Thêm thực phẩm thành công!" : "Cập nhật thực phẩm thành công!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống! Vui lòng thử lại (kiểm tra trùng Mã món).");
        }
    }

    private double parse(String s) {
        s = s.trim();
        return s.isEmpty() ? 0 : Double.parseDouble(s);
    }
}
```

### c. Lớp `PackageManageFrm.java`

Giao diện quản lý danh mục Gói tư vấn. Tương tự module thực phẩm, màn hình dùng `JTable` để render dữ liệu, kết hợp tiện ích `common.util.Money.vnd()` để định dạng giá tiền (ví dụ: `1000000 → 1,000,000 đ`) thân thiện với người dùng.

```java
package com.liquidnutrition.food.view;
import com.liquidnutrition.common.view.ManagerHomeFrm;

import com.liquidnutrition.food.dao.PackageDAO;
import com.liquidnutrition.food.model.Package;
import com.liquidnutrition.common.model.User;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Quan ly goi tu van: tim kiem, them, sua, xoa. */
public class PackageManageFrm extends JFrame implements ActionListener {
    private final User user;
    private final PackageDAO packageDAO = new PackageDAO();

    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnAdd = new JButton("Thêm mới");
    private final JButton btnEdit = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã gói", "Tên gói", "Thời lượng (ngày)", "Giá tiền", "Mô tả"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Package> listPackage = new ArrayList<>();

    public PackageManageFrm(User user) {
        super("Quản lý Gói tư vấn dinh dưỡng");
        this.user = user;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Từ khóa:"));
        top.add(txtKeyword);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        for (JButton b : new JButton[]{btnSearch, btnAdd, btnEdit, btnDelete, btnBack}) {
            b.addActionListener(this);
        }

        setSize(820, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadData("");
    }

    private void loadData(String keyword) {
        listPackage = packageDAO.searchPackage(keyword);
        model.setRowCount(0);
        for (Package p : listPackage) {
            model.addRow(new Object[]{p.getPackageCode(), p.getName(), p.getMaxDuration(),
                    Money.vnd(p.getPrice()), p.getDescription()});
        }
    }

    private Package selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói tư vấn!");
            return null;
        }
        return listPackage.get(row);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            loadData(txtKeyword.getText().trim());
        } else if (s == btnAdd) {
            new PackageInfoFrm(this, null).setVisible(true);
        } else if (s == btnEdit) {
            Package p = selected();
            if (p != null) new PackageInfoFrm(this, p).setVisible(true);
        } else if (s == btnDelete) {
            Package p = selected();
            if (p == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Xóa gói \"" + p.getName() + "\"?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (packageDAO.deletePackage(p.getId())) {
                    reload();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại (gói đang được sử dụng)!");
                }
            }
        } else if (s == btnBack) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        }
    }

    void reload() {
        loadData(txtKeyword.getText().trim());
    }
}
```

### d. Lớp `PackageInfoFrm.java`

Hộp thoại Nhập thông tin để Thêm mới hoặc Cập nhật Gói tư vấn (kế thừa `JDialog`). Tích hợp kiểm tra hợp lệ dữ liệu đầu vào (Validation: bắt buộc Mã/Tên; Thời lượng và Giá tiền phải là số) trước khi gọi DAO.

```java
package com.liquidnutrition.food.view;

import com.liquidnutrition.food.dao.PackageDAO;
import com.liquidnutrition.food.model.Package;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua goi tu van (mode ADD khi pkg == null). */
public class PackageInfoFrm extends JDialog implements ActionListener {
    private final PackageManageFrm parent;
    private final PackageDAO packageDAO = new PackageDAO();
    private final Package currentPackage;

    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtDuration = new JTextField(15);
    private final JTextField txtPrice = new JTextField(15);
    private final JTextField txtDesc = new JTextField(15);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public PackageInfoFrm(PackageManageFrm parent, Package pkg) {
        super(parent, pkg == null ? "Thêm gói tư vấn" : "Sửa gói tư vấn", true);
        this.parent = parent;
        this.currentPackage = pkg;

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Mã gói:")); form.add(txtCode);
        form.add(new JLabel("Tên gói:")); form.add(txtName);
        form.add(new JLabel("Thời lượng (ngày):")); form.add(txtDuration);
        form.add(new JLabel("Giá tiền (VND):")); form.add(txtPrice);
        form.add(new JLabel("Mô tả:")); form.add(txtDesc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (pkg != null) {
            txtCode.setText(pkg.getPackageCode());
            txtCode.setEditable(false);
            txtName.setText(pkg.getName());
            txtDuration.setText(String.valueOf(pkg.getMaxDuration()));
            txtPrice.setText(String.valueOf(pkg.getPrice()));
            txtDesc.setText(pkg.getDescription());
        }

        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        pack();
        setLocationRelativeTo(parent);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            return;
        }
        if (txtCode.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã gói và Tên gói không được để trống!");
            return;
        }
        Package p = currentPackage == null ? new Package() : currentPackage;
        try {
            p.setPackageCode(txtCode.getText().trim());
            p.setName(txtName.getText().trim());
            p.setMaxDuration(txtDuration.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtDuration.getText().trim()));
            p.setPrice(txtPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtPrice.getText().trim()));
            p.setDescription(txtDesc.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Thời lượng và Giá tiền phải là số!");
            return;
        }

        boolean ok = currentPackage == null ? packageDAO.addPackage(p) : packageDAO.updatePackage(p);
        if (ok) {
            JOptionPane.showMessageDialog(this, currentPackage == null
                    ? "Thêm gói tư vấn thành công!" : "Cập nhật gói tư vấn thành công!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống! Vui lòng thử lại (kiểm tra trùng Mã gói).");
        }
    }
}
```

---

# II. KIỂM THỬ ĐƠN VỊ (UNIT TESTING – JUnit 5)

Kiểm thử đơn vị trong kiến trúc của hệ thống được tập trung chủ yếu ở tầng **DAO** nhằm cô lập và xác minh tính chính xác của các thao tác tương tác trực tiếp với CSDL (CRUD).

Môi trường kiểm thử sử dụng framework **JUnit 5 (JUnit Jupiter)**. Điểm đặc thù: bộ test được thiết kế **không làm hỏng quá trình build khi máy chưa chạy MySQL**. Một lớp tiện ích `DbTestSupport` kiểm tra khả năng kết nối CSDL; nếu không kết nối được, các test sẽ **bị bỏ qua (skipped)** thông qua `Assumptions.assumeTrue(...)` thay vì thất bại (failed).

Các test nằm trong source set `src/test/java`, gói `com.liquidnutrition.dao`, và tham chiếu DAO/model qua đường dẫn gói tính năng (`com.liquidnutrition.food.dao`, `com.liquidnutrition.food.model`).

## 1. Lớp tiện ích `DbTestSupport.java`

```java
package com.liquidnutrition.dao;
import com.liquidnutrition.common.dao.DAO;

/** Tien ich kiem tra ket noi CSDL de bo qua test khi MySQL chua chay (build khong fail). */
final class DbTestSupport {
    private DbTestSupport() {
    }

    static boolean dbAvailable() {
        new DAO(); // kich hoat ket noi Singleton
        return DAO.con != null;
    }
}
```

## 2. Danh sách các kịch bản kiểm thử (Test Cases)

| STT | Lớp kiểm thử | Phương thức | Dữ liệu đầu vào (Input) | Kết quả mong đợi (Expected) |
|---|---|---|---|---|
| 1 | `FoodDAOTest` | `testAddAndSearchFood_Success()` | Đối tượng `Food` hợp lệ (Mã `JUNIT_TP`, Tên "Mon kiem thu JUnit", Calo 123, Protein 10). | `addFood` trả về `true`, ID tự sinh > 0; `searchFood("JUnit")` trả về danh sách không rỗng; dọn dẹp bằng `deleteFood` trả về `true`. |
| 2 | `FoodDAOTest` | `testSearchFood_NotFound()` | Từ khóa ảo `"KHONG_TON_TAI_XYZ_123"`. | Trả về `ArrayList<Food>` **rỗng** (`isEmpty() == true`), không crash. |
| 3 | `PackageDAOTest` | `testSearchPackage_Found()` | Từ khóa `"giam can"`. | Trả về `ArrayList<Package>` không rỗng (dữ liệu mẫu phải có gói giảm cân). |
| 4 | `PackageDAOTest` | `testUpdatePackage_Success()` | Gói có mã `"GC01"` trong CSDL; thay đổi `maxDuration` (+5) rồi khôi phục. | `updatePackage` trả về `true` khi cập nhật bản ghi hợp lệ. |

> So với phiên bản tài liệu cũ: hệ thống hiện **không còn** các test `testSearchPackage_NotFound`, `testUpdatePackage_Fail`; test cập nhật gói nay thay đổi **thời lượng (`maxDuration`)** thay vì giá tiền, và tìm theo mã `GC01`. Mỗi test đều có cơ chế tự khôi phục/dọn dẹp dữ liệu để chạy lặp lại được (idempotent).

## 3. Mã nguồn chi tiết các lớp kiểm thử

### a. Lớp `FoodDAOTest.java`

Tập trung vào nghiệp vụ Thêm mới + Tìm kiếm danh mục Thực phẩm.

```java
package com.liquidnutrition.dao;
import com.liquidnutrition.food.dao.FoodDAO;

import com.liquidnutrition.food.model.Food;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiem thu don vi cho nghiep vu quan ly thuc pham (tang DAO). */
class FoodDAOTest {
    private static FoodDAO dao;

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new FoodDAO();
    }

    @Test
    void testAddAndSearchFood_Success() {
        Food f = new Food();
        f.setFoodCode("JUNIT_TP");
        f.setCategory("Test");
        f.setName("Mon kiem thu JUnit");
        f.setCalories(123);
        f.setProtein(10);

        assertTrue(dao.addFood(f), "Them thuc pham phai thanh cong");
        assertTrue(f.getId() > 0, "Phai sinh ID tu tang");

        ArrayList<Food> result = dao.searchFood("JUnit");
        assertFalse(result.isEmpty(), "Phai tim thay mon vua them");

        // Don dep
        assertTrue(dao.deleteFood(f.getId()));
    }

    @Test
    void testSearchFood_NotFound() {
        ArrayList<Food> result = dao.searchFood("KHONG_TON_TAI_XYZ_123");
        assertTrue(result.isEmpty(), "Tu khoa khong khop phai tra ve danh sach rong");
    }
}
```

### b. Lớp `PackageDAOTest.java`

Tập trung vào nghiệp vụ Tìm kiếm và Sửa đổi thông tin Gói tư vấn dinh dưỡng.

```java
package com.liquidnutrition.dao;
import com.liquidnutrition.food.dao.PackageDAO;

import com.liquidnutrition.food.model.Package;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiem thu don vi cho nghiep vu tim kiem va sua goi tu van. */
class PackageDAOTest {
    private static PackageDAO dao;

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new PackageDAO();
    }

    @Test
    void testSearchPackage_Found() {
        ArrayList<Package> result = dao.searchPackage("giam can");
        assertFalse(result.isEmpty(), "Du lieu mau phai co goi giam can");
    }

    @Test
    void testUpdatePackage_Success() {
        ArrayList<Package> list = dao.searchPackage("GC01");
        assumeTrue(!list.isEmpty(), "Can du lieu mau GC01");
        Package p = list.get(0);

        int original = p.getMaxDuration();
        p.setMaxDuration(original + 5);
        assertTrue(dao.updatePackage(p), "Cap nhat goi phai thanh cong");

        // Khoi phuc gia tri goc
        p.setMaxDuration(original);
        dao.updatePackage(p);
    }
}
```

---

# III. KIỂM THỬ CHỨC NĂNG (BLACKBOX TESTING)

Kiểm thử hộp đen được thực hiện ở góc độ người dùng cuối — tác nhân **Người quản lý (Manager)**. Quá trình này bỏ qua logic mã nguồn bên trong, chỉ xác minh giao diện (View) có phản hồi đúng kết quả mong đợi theo dữ liệu đầu vào hay không, và dữ liệu có được cập nhật toàn vẹn xuống CSDL hay không.

## 1. Danh sách kịch bản kiểm thử

### Bảng 1 – Module Quản lý danh mục thực phẩm (`FoodManageFrm` / `FoodInfoFrm`)

| Mã TC | Mục tiêu | Thao tác / Dữ liệu vào | Kết quả mong đợi |
|---|---|---|---|
| AF-01 | Thêm thực phẩm hợp lệ | Mã "F002", Tên "Ức gà luộc", Loại "Thịt", Calo "165", Protein "31". Click **Lưu**. | Hộp thoại "Thêm thực phẩm thành công!". Form đóng, bảng `reload()` xuất hiện dòng "Ức gà luộc". |
| AF-02 | Bỏ trống dữ liệu bắt buộc | Bỏ trống ô Mã món hoặc Tên món. Click **Lưu**. | Cảnh báo "Mã món và Tên món không được để trống!". Dữ liệu không bị lưu. |
| AF-03 | Sai định dạng kiểu số | Trường Calo nhập chữ "một trăm" thay vì "100". Click **Lưu**. | Thông báo "Các chỉ số dinh dưỡng phải là số!". |

### Bảng 2 – Module Quản lý gói tư vấn (`PackageManageFrm` / `PackageInfoFrm`)

| Mã TC | Mục tiêu | Thao tác / Dữ liệu vào | Kết quả mong đợi |
|---|---|---|---|
| EP-01 | Tìm kiếm bằng từ khóa | Nhập "Giảm cân". Click **Tìm kiếm**. | Bảng làm mới, hiển thị các gói chứa "Giảm cân" trong Tên hoặc Mã gói. |
| EP-02 | Tìm kiếm từ khóa ảo | Nhập "Gói ABCXYZ" (không tồn tại). Click **Tìm kiếm**. | Bảng làm sạch (không có dòng nào), không crash. |
| EP-03 | Cập nhật giá gói | Chọn "Gói Tăng Cơ", click **Sửa**, đổi giá 500000 → 650000. Click **Lưu**. | Hộp thoại "Cập nhật gói tư vấn thành công!". Bảng làm mới hiển thị "650,000 đ" (định dạng `Money.vnd`). |

## 2. Test case tổng hợp luồng Thêm thực phẩm thành công (End-to-End)

Kịch bản mô phỏng trọn vẹn luồng tương tác thực tế của Người quản lý, đối chiếu trực tiếp sự thay đổi của CSDL trước và sau thao tác.

**Trạng thái CSDL trước khi kiểm thử** — bảng `tblFood` có 1 bản ghi:

| id | foodCode | category | name | calories | protein | carbs | fat | fiber |
|---|---|---|---|---|---|---|---|---|
| 1 | F001 | Trái cây | Táo đỏ | 52.0 | 0.3 | 14.0 | 0.2 | 2.4 |

**Các bước thực hiện trên giao diện (GUI):**

1. Tại trang chủ `ManagerHomeFrm`, click "Quản lý thực phẩm" → hệ thống mở cửa sổ `FoodManageFrm`.
2. Click "Thêm mới" (`btnAdd`) → mở hộp thoại popup `FoodInfoFrm` ở chế độ trống.
3. Nhập dữ liệu hợp lệ: Mã `F002`, Loại `Thịt`, Tên `Ức gà luộc`, Calo `165`, Protein `31`, Carbs `0`, Fat `3.6`, Fiber `0`.
4. Click "Lưu" (`btnSave`) → form validate thành công, gọi `FoodDAO.addFood(...)` thực thi `INSERT`. Hệ thống hiện "Thêm thực phẩm thành công!".
5. Click "OK" → hộp thoại đóng, `JTable` gọi `reload()` và hiển thị thêm dòng "Ức gà luộc".

**Trạng thái CSDL sau khi kiểm thử** — bảng `tblFood` ghi nhận bản ghi mới `id = 2` (do MySQL tự sinh `AUTO_INCREMENT`):

| id | foodCode | category | name | calories | protein | carbs | fat | fiber |
|---|---|---|---|---|---|---|---|---|
| 1 | F001 | Trái cây | Táo đỏ | 52.0 | 0.3 | 14.0 | 0.2 | 2.4 |
| 2 | F002 | Thịt | Ức gà luộc | 165.0 | 31.0 | 0.0 | 3.6 | 0.0 |
