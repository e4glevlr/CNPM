package com.liquidnutrition.booking.view;
import com.liquidnutrition.common.view.ConsultantHomeFrm;

import com.liquidnutrition.booking.dao.BookingDAO;
import com.liquidnutrition.customer.dao.ClientDAO;
import com.liquidnutrition.food.dao.PackageDAO;
import com.liquidnutrition.customer.dao.UserDAO;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.customer.model.Client;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.booking.model.BookedPackage;
import com.liquidnutrition.food.model.Package;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dat lich tu van (Book a session) - gop cac buoc: chon goi (gop lieu trinh),
 * tim/them khach hang, chon chuyen gia + khung gio, xac nhan + chong trung lich.
 */
public class BookSessionFrm extends JFrame implements ActionListener {
    private final User staff;
    private final PackageDAO packageDAO = new PackageDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final UserDAO userDAO = new UserDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    // Goi tu van (chon nhieu de gop thanh lieu trinh)
    private final DefaultTableModel pkgModel = new DefaultTableModel(
            new String[]{"Mã gói", "Tên gói", "Giá"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable pkgTable = new JTable(pkgModel);
    private List<Package> packages = new ArrayList<>();

    // Khach hang
    private final JTextField txtClientKeyword = new JTextField(14);
    private final JButton btnSearchClient = new JButton("Tìm");
    private final JButton btnAddClient = new JButton("Thêm khách mới");
    private final DefaultTableModel clientModel = new DefaultTableModel(
            new String[]{"ID", "Họ tên", "SĐT"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable clientTable = new JTable(clientModel);
    private List<Client> clients = new ArrayList<>();

    // Lich hen
    private final JComboBox<User> cbNutritionist = new JComboBox<>();
    private final JTextField txtDate = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), 9);
    private final JTextField txtTime = new JTextField("09:00", 5);
    private final JTextField txtGoal = new JTextField(20);

    private final JButton btnConfirm = new JButton("Xác nhận đặt lịch");
    private final JButton btnBack = new JButton("Quay lại");

    public BookSessionFrm(User staff) {
        super("Nhận đặt lịch tư vấn");
        this.staff = staff;

        add(buildPackagePanel(), BorderLayout.WEST);
        add(buildClientPanel(), BorderLayout.CENTER);
        add(buildBookingPanel(), BorderLayout.EAST);
        add(buildSouth(), BorderLayout.SOUTH);

        btnSearchClient.addActionListener(this);
        btnAddClient.addActionListener(this);
        btnConfirm.addActionListener(this);
        btnBack.addActionListener(this);

        setSize(1000, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        loadPackages();
        loadNutritionists();
        loadClients("");
    }

    private JPanel buildPackagePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Chọn gói tư vấn (giữ Ctrl để gộp liệu trình)"));
        pkgTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        p.add(new JScrollPane(pkgTable), BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(320, 0));
        return p;
    }

    private JPanel buildClientPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Khách hàng"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Tên/SĐT:"));
        top.add(txtClientKeyword);
        top.add(btnSearchClient);
        top.add(btnAddClient);
        p.add(top, BorderLayout.NORTH);
        clientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(clientTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBookingPanel() {
        JPanel p = new JPanel(new GridLayout(8, 1, 4, 4));
        p.setBorder(BorderFactory.createTitledBorder("Thông tin lịch hẹn"));
        p.setPreferredSize(new Dimension(260, 0));
        p.add(new JLabel("Chuyên gia phụ trách:"));
        p.add(cbNutritionist);
        p.add(new JLabel("Ngày hẹn (dd/MM/yyyy):"));
        p.add(txtDate);
        p.add(new JLabel("Giờ hẹn (HH:mm):"));
        p.add(txtTime);
        p.add(new JLabel("Mục tiêu sức khỏe:"));
        p.add(txtGoal);
        return p;
    }

    private JPanel buildSouth() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(btnConfirm);
        p.add(btnBack);
        return p;
    }

    private void loadPackages() {
        packages = packageDAO.findAll();
        pkgModel.setRowCount(0);
        for (Package pk : packages) {
            pkgModel.addRow(new Object[]{pk.getPackageCode(), pk.getName(), Money.vnd(pk.getPrice())});
        }
    }

    private void loadNutritionists() {
        cbNutritionist.removeAllItems();
        for (User u : userDAO.findByRole(User.ROLE_NUTRITIONIST)) {
            cbNutritionist.addItem(u);
        }
        cbNutritionist.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User u) setText(u.getFullName());
                return this;
            }
        });
    }

    private void loadClients(String keyword) {
        clients = clientDAO.searchClient(keyword);
        clientModel.setRowCount(0);
        for (Client c : clients) {
            clientModel.addRow(new Object[]{c.getId(), c.getFullName(), c.getPhoneNumber()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearchClient) {
            loadClients(txtClientKeyword.getText().trim());
        } else if (s == btnAddClient) {
            quickAddClient();
        } else if (s == btnConfirm) {
            confirmBooking();
        } else if (s == btnBack) {
            new ConsultantHomeFrm(staff).setVisible(true);
            dispose();
        }
    }

    private void quickAddClient() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField goalWeight = new JTextField();
        JPanel panel = new JPanel(new GridLayout(3, 2, 4, 4));
        panel.add(new JLabel("Họ tên:")); panel.add(name);
        panel.add(new JLabel("SĐT:")); panel.add(phone);
        panel.add(new JLabel("Cân nặng (kg):")); panel.add(goalWeight);

        int ok = JOptionPane.showConfirmDialog(this, panel, "Thêm khách hàng mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên không được để trống!");
            return;
        }
        Client c = new Client();
        c.setFullName(name.getText().trim());
        c.setPhoneNumber(phone.getText().trim());
        try {
            c.setWeight(goalWeight.getText().trim().isEmpty() ? 0 : Float.parseFloat(goalWeight.getText().trim()));
        } catch (NumberFormatException ex) {
            c.setWeight(0);
        }
        if (clientDAO.addClient(c)) {
            loadClients(c.getPhoneNumber());
            JOptionPane.showMessageDialog(this, "Đã thêm khách hàng mới!");
        } else {
            JOptionPane.showMessageDialog(this, "Thêm khách thất bại!");
        }
    }

    private void confirmBooking() {
        int[] pkgRows = pkgTable.getSelectedRows();
        if (pkgRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một gói tư vấn!");
            return;
        }
        int clientRow = clientTable.getSelectedRow();
        if (clientRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng!");
            return;
        }
        User nutritionist = (User) cbNutritionist.getSelectedItem();
        if (nutritionist == null) {
            JOptionPane.showMessageDialog(this, "Không có chuyên gia khả dụng!");
            return;
        }

        Date date;
        Time time;
        try {
            date = Date.valueOf(LocalDate.parse(txtDate.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            time = Time.valueOf(LocalTime.parse(txtTime.getText().trim(), DateTimeFormatter.ofPattern("HH:mm")));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sai định dạng ngày (dd/MM/yyyy) hoặc giờ (HH:mm)!");
            return;
        }

        // Quy tac: mot chuyen gia chi co toi da 1 lich tai mot thoi diem
        if (bookingDAO.isSlotTaken(nutritionist.getId(), date, time, 0)) {
            JOptionPane.showMessageDialog(this,
                    "Chuyên gia " + nutritionist.getFullName() + " đã có lịch vào khung giờ này!",
                    "Trùng lịch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Booking b = new Booking();
        b.setClient(clients.get(clientRow));
        b.setUser(nutritionist);
        b.setBookDate(date);
        b.setBookTime(time);
        b.setHealthGoal(txtGoal.getText().trim());
        b.setStatus(Booking.STATUS_PENDING);
        for (int r : pkgRows) {
            Package pk = packages.get(r);
            b.addBookedPackage(new BookedPackage(pk, 1, pk.getPrice()));
        }

        if (bookingDAO.addBooking(b)) {
            JOptionPane.showMessageDialog(this, "Đặt lịch thành công! Tổng tạm tính: "
                    + Money.vnd(b.getTotalAmount()));
            new ConsultantHomeFrm(staff).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Đặt lịch thất bại!");
        }
    }
}
