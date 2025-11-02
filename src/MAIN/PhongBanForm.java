package MAIN;

import UTILS.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PhongBanForm extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtTen, txtSearch;

    public PhongBanForm() {
        setTitle("Phòng ban");
        setSize(700,420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        init();
        loadData("");
    }

    private void init() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"MaPB", "TenPB"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new GridLayout(1,4,8,8));
        top.add(new JLabel("Tên phòng ban:")); txtTen = new JTextField(); top.add(txtTen);
        top.add(new JLabel("Tìm kiếm:")); txtSearch = new JTextField(); top.add(txtSearch);
        add(top, BorderLayout.NORTH);

        JPanel bot = new JPanel();
        JButton btnAdd = new JButton("Thêm"), btnEdit = new JButton("Sửa"), btnDelete = new JButton("Xóa"), btnFind = new JButton("Tìm"), btnExit = new JButton("Thoát");
        bot.add(btnAdd); bot.add(btnEdit); bot.add(btnDelete); bot.add(btnFind); bot.add(btnExit);
        add(bot, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addPB());
        btnEdit.addActionListener(e -> editPB());
        btnDelete.addActionListener(e -> deletePB());
        btnFind.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnExit.addActionListener(e -> this.dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) txtTen.setText(model.getValueAt(r,1).toString());
        });
    }

    private void loadData(String kw) {
        model.setRowCount(0);
        String sql = "SELECT MAPB, TENPB FROM PHONGBAN";
        if (kw != null && !kw.isEmpty()) sql += " WHERE TENPB LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (kw != null && !kw.isEmpty()) ps.setString(1, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) model.addRow(new Object[]{rs.getInt("MAPB"), rs.getString("TenPB")});
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
    }

    private void addPB() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên phòng ban"); return; }
        String sql = "INSERT INTO PHONGBAN(TENPB) VALUES(?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ten); ps.executeUpdate(); loadData("");
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
    }

    private void editPB() {
        int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 phòng ban để sửa"); return; }
        int id = (int) model.getValueAt(r,0);
        String sql = "UPDATE PHONGBAN SET TENPB=? WHERE MAPB=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim()); ps.setInt(2, id); ps.executeUpdate(); loadData("");
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
    }

    private void deletePB() {
        int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this, "Chọn 1 phòng ban để xóa"); return; }
        int id = (int) model.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Xóa phòng ban?") == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM PHONGBAN WHERE MAPB=?";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id); ps.executeUpdate(); loadData("");
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage()); }
        }
    }
}
