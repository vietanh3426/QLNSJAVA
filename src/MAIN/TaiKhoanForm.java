package MAIN;

import UTILS.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TaiKhoanForm extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtUsername, txtPassword, txtQuyen, txtSearch;

    public TaiKhoanForm() {
        setTitle("Quản lý tài khoản");
        setSize(700,450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        init();
        loadData("");
    }

    private void init() {
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"MaTK", "Username", "Password", "Quyen"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel pnlTop = new JPanel(new GridLayout(2,4,8,8));
        pnlTop.add(new JLabel("Username")); txtUsername = new JTextField(); pnlTop.add(txtUsername);
        pnlTop.add(new JLabel("Password")); txtPassword = new JTextField(); pnlTop.add(txtPassword);
        pnlTop.add(new JLabel("Quyền")); txtQuyen = new JTextField(); pnlTop.add(txtQuyen);
        pnlTop.add(new JLabel("Tìm kiếm")); txtSearch = new JTextField(); pnlTop.add(txtSearch);
        add(pnlTop, BorderLayout.NORTH);

        JPanel pnlBottom = new JPanel();
        JButton btnAdd = new JButton("Thêm"), btnEdit = new JButton("Sửa"), btnDelete = new JButton("Xóa"), btnSearch = new JButton("Tìm kiếm"), btnExit = new JButton("Thoát");
        pnlBottom.add(btnAdd); pnlBottom.add(btnEdit); pnlBottom.add(btnDelete); pnlBottom.add(btnSearch); pnlBottom.add(btnExit);
        add(pnlBottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addAccount());
        btnEdit.addActionListener(e -> editAccount());
        btnDelete.addActionListener(e -> deleteAccount());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnExit.addActionListener(e -> this.dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtUsername.setText(model.getValueAt(r,1).toString());
                txtPassword.setText(model.getValueAt(r,2).toString());
                txtQuyen.setText(model.getValueAt(r,3).toString());
            }
        });
    }

    private void loadData(String kw) {
        model.setRowCount(0);
        String sql = "SELECT MATK, TENTK, MATKHAU, QUYEN FROM TAIKHOAN";
        if (kw != null && !kw.isEmpty()) sql += " WHERE TENTK LIKE ? OR QUYENLIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (kw != null && !kw.isEmpty()) {
                ps.setString(1, "%" + kw + "%");
                ps.setString(2, "%" + kw + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("MATK"), rs.getString("TENTK"), rs.getString("MATKHAU"), rs.getString("QUYEN")});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi load: " + ex.getMessage());
        }
    }

    private void addAccount() {
        String u = txtUsername.getText().trim();
        String p = txtPassword.getText().trim();
        String q = txtQuyen.getText().trim();
        if (u.isEmpty() || p.isEmpty()) { JOptionPane.showMessageDialog(this, "Username & Password required"); return; }
        String sql = "INSERT INTO TAIKHOAN(TENTK, MATKHAU, QUYEN) VALUES(?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u); ps.setString(2, p); ps.setString(3, q);
            ps.executeUpdate();
            loadData("");
            JOptionPane.showMessageDialog(this, "Thêm thành công");
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
    }

    private void editAccount() {
        int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 dòng để sửa"); return; }
        int id = (int) model.getValueAt(r,0);
        String sql = "UPDATE TAIKHOAN SET TENTK=?, MATKHAU=?, QUYEN=? WHERE MATK=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtUsername.getText().trim());
            ps.setString(2, txtPassword.getText().trim());
            ps.setString(3, txtQuyen.getText().trim());
            ps.setInt(4, id);
            ps.executeUpdate();
            loadData("");
            JOptionPane.showMessageDialog(this, "Sửa thành công");
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
    }

    private void deleteAccount() {
        int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 dòng để xóa"); return; }
        int id = (int) model.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Xóa tài khoản?") == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM TAIKHOAN WHERE MATK=?";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id); ps.executeUpdate(); loadData("");
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
        }
    }
}
