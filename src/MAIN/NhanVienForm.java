package MAIN;

import UTILS.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class NhanVienForm extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtTen, txtSDT, txtDiaChi, txtSearch;
    private JComboBox<Item> cbPhongBan, cbChucVu;

    public NhanVienForm() {
        setTitle("Hồ sơ nhân viên");
        setSize(950, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        init();
        loadCombos();
        loadData("");
    }

    private void init() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"MaNV", "TenNV", "SDT", "DiaChi", "PhongBan", "ChucVu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);

        // Hàng 1
        c.gridx = 0; c.gridy = 0; top.add(new JLabel("Tên NV:"), c);
        c.gridx = 1; txtTen = new JTextField(15); top.add(txtTen, c);
        c.gridx = 2; top.add(new JLabel("Phòng ban:"), c);
        c.gridx = 3; cbPhongBan = new JComboBox<>(); cbPhongBan.setPreferredSize(new Dimension(160, 25)); top.add(cbPhongBan, c);

        // Hàng 2
        c.gridx = 0; c.gridy = 1; top.add(new JLabel("SDT:"), c);
        c.gridx = 1; txtSDT = new JTextField(15); top.add(txtSDT, c);
        c.gridx = 2; top.add(new JLabel("Chức vụ:"), c);
        c.gridx = 3; cbChucVu = new JComboBox<>(); cbChucVu.setPreferredSize(new Dimension(160, 25)); top.add(cbChucVu, c);

        // Hàng 3
        c.gridx = 0; c.gridy = 2; top.add(new JLabel("Địa chỉ:"), c);
        c.gridx = 1; txtDiaChi = new JTextField(15); top.add(txtDiaChi, c);

        // Hàng 4
        c.gridx = 0; c.gridy = 3; top.add(new JLabel("Tìm kiếm (tên):"), c);
        c.gridx = 1; txtSearch = new JTextField(15); top.add(txtSearch, c);

        add(top, BorderLayout.NORTH);

        // Nút thao tác
        JPanel bot = new JPanel();
        JButton btnAdd = new JButton("Thêm"), btnEdit = new JButton("Sửa"),
                btnDelete = new JButton("Xóa"), btnFind = new JButton("Tìm"), btnExit = new JButton("Thoát");
        bot.add(btnAdd); bot.add(btnEdit); bot.add(btnDelete); bot.add(btnFind); bot.add(btnExit);
        add(bot, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addNV());
        btnEdit.addActionListener(e -> editNV());
        btnDelete.addActionListener(e -> deleteNV());
        btnFind.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnExit.addActionListener(e -> this.dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtTen.setText(model.getValueAt(r, 1).toString());
                txtSDT.setText(model.getValueAt(r, 2).toString());
                txtDiaChi.setText(model.getValueAt(r, 3).toString());
                selectComboByText(cbPhongBan, model.getValueAt(r, 4).toString());
                selectComboByText(cbChucVu, model.getValueAt(r, 5).toString());
            }
        });
    }

    private void loadCombos() {
        cbPhongBan.removeAllItems();
        cbChucVu.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT MAPB, TENPB FROM PHONGBAN");
            while (rs.next()) cbPhongBan.addItem(new Item(rs.getInt("MAPB"), rs.getString("TENPB")));
            rs = st.executeQuery("SELECT MACV, TENCV FROM CHUCVU");
            while (rs.next()) cbChucVu.addItem(new Item(rs.getInt("MACV"), rs.getString("TENCV")));
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void loadData(String kw) {
        model.setRowCount(0);
        String sql = "SELECT nv.MANV, nv.TENNV, nv.SDT, nv.DIACHI, pb.TENPB, cv.TENCV "
                + "FROM NHANVIEN nv "
                + "LEFT JOIN NHANVIENPHONGBAN nvpb ON nv.MANV = nvpb.MANV "
                + "LEFT JOIN PHONGBAN pb ON nvpb.MAPB = pb.MAPB "
                + "LEFT JOIN CHUCVU cv ON nv.MACV = cv.MACV";
        if (kw != null && !kw.isEmpty()) sql += " WHERE nv.TENNV LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (kw != null && !kw.isEmpty()) ps.setString(1, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("MANV"),
                        rs.getString("TENNV"),
                        rs.getString("SDT"),
                        rs.getString("DIACHI"),
                        rs.getString("TENPB"),
                        rs.getString("TENCV")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi load: " + ex.getMessage());
        }
    }

    private void addNV() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên nhân viên"); return; }
        Item pb = (Item) cbPhongBan.getSelectedItem();
        Item cv = (Item) cbChucVu.getSelectedItem();
        String sql = "INSERT INTO NHANVIEN(TENNV, DIACHI, SDT, MAPB, MACV) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, txtDiaChi.getText().trim());
            ps.setString(3, txtSDT.getText().trim());
            ps.setObject(4, pb != null ? pb.getId() : null);
            ps.setObject(5, cv != null ? cv.getId() : null);
            ps.executeUpdate(); loadData("");
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void editNV() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn nhân viên để sửa"); return; }
        int id = (int) model.getValueAt(r, 0);
        Item pb = (Item) cbPhongBan.getSelectedItem();
        Item cv = (Item) cbChucVu.getSelectedItem();
        String sql = "UPDATE NHANVIEN SET TENNV=?, DIACHI=?, SDT=?, MAPB=?, MACV=? WHERE MANV=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, txtDiaChi.getText().trim());
            ps.setString(3, txtSDT.getText().trim());
            ps.setObject(4, pb != null ? pb.getId() : null);
            ps.setObject(5, cv != null ? cv.getId() : null);
            ps.setInt(6, id);
            ps.executeUpdate(); loadData("");
            JOptionPane.showMessageDialog(this, "Sửa thành công");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void deleteNV() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn nhân viên để xóa"); return; }
        int id = (int) model.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa nhân viên?") == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM NHANVIEN WHERE MANV=?";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData("");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        }
    }

    private void selectComboByText(JComboBox<Item> cb, String text) {
        if (text == null) { cb.setSelectedIndex(-1); return; }
        for (int i = 0; i < cb.getItemCount(); i++) {
            Item it = cb.getItemAt(i);
            if (it.getName() != null && it.getName().equals(text)) {
                cb.setSelectedIndex(i);
                return;
            }
        }
        cb.setSelectedIndex(-1);
    }

    // Class phụ
    static class Item {
        private Integer id;
        private String name;
        public Item(Integer id, String name) { this.id = id; this.name = name; }
        public Integer getId() { return id; }
        public String getName() { return name; }
        public String toString() { return name; }
    }
}
