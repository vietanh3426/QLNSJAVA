package MAIN;

import UTILS.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class HopDongForm extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtLoai, txtLuong, txtNgayBD, txtNgayKT, txtNhanVienId, txtSearch;

    public HopDongForm() {
        setTitle("Hợp đồng");
        setSize(900, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        init();
        loadData("");
    }

    private void init() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{
                "MaHD","LoaiHD","Luong","NgayBD","NgayKT","NhanVien","PhongBan","ChucVu"
        }, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new GridLayout(3, 4, 8, 8));
        top.add(new JLabel("Mã Nhân Viên (ID):"));
        txtNhanVienId = new JTextField(); top.add(txtNhanVienId);
        top.add(new JLabel("Loại hợp đồng:"));
        txtLoai = new JTextField(); top.add(txtLoai);
        top.add(new JLabel("Lương:"));
        txtLuong = new JTextField(); top.add(txtLuong);
        top.add(new JLabel("Ngày Bắt Đầu (yyyy-mm-dd):"));
        txtNgayBD = new JTextField(); top.add(txtNgayBD);
        top.add(new JLabel("Ngày Kết Thúc (yyyy-mm-dd):"));
        txtNgayKT = new JTextField(); top.add(txtNgayKT);
        top.add(new JLabel("Tìm kiếm (loại/nhân viên):"));
        txtSearch = new JTextField(); top.add(txtSearch);
        add(top, BorderLayout.NORTH);

        JPanel bot = new JPanel();
        JButton btnAdd = new JButton("Thêm"), btnEdit = new JButton("Sửa"),
                btnDelete = new JButton("Xóa"), btnFind = new JButton("Tìm"), btnExit = new JButton("Thoát");
        bot.add(btnAdd); bot.add(btnEdit); bot.add(btnDelete); bot.add(btnFind); bot.add(btnExit);
        add(bot, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addHD());
        btnEdit.addActionListener(e -> editHD());
        btnDelete.addActionListener(e -> deleteHD());
        btnFind.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnExit.addActionListener(e -> this.dispose());

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtLoai.setText(getSafe(model, r, 1));
                txtLuong.setText(getSafe(model, r, 2));
                txtNgayBD.setText(getSafe(model, r, 3));
                txtNgayKT.setText(getSafe(model, r, 4));
                txtNhanVienId.setText(getSafe(model, r, 5));
            }
        });
    }

    private String getSafe(DefaultTableModel m, int row, int col) {
        Object o = m.getValueAt(row, col);
        return o == null ? "" : o.toString();
    }

    private void loadData(String kw) {
        model.setRowCount(0);
        String sql = """
            SELECT hd.MAHD, hd.LOAIHD, hd.LUONG, hd.NGAYBD, hd.NGAYKT, 
                   nv.TENNV, pb.TENPB, cv.TENCV
            FROM HOPDONG hd
            LEFT JOIN NHANVIEN nv ON hd.MANV = nv.MANV
            LEFT JOIN NHANVIENPHONGBAN nvpb ON nv.MANV = nvpb.MANV
            LEFT JOIN PHONGBAN pb ON nvpb.MAPB = pb.MAPB
            LEFT JOIN CHUCVU cv ON nv.MACV = cv.MACV
        """;
        if (kw != null && !kw.isEmpty()) sql += " WHERE hd.LOAIHD LIKE ? OR nv.TENNV LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (kw != null && !kw.isEmpty()) {
                ps.setString(1, "%" + kw + "%");
                ps.setString(2, "%" + kw + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("MAHD"),
                        rs.getString("LOAIHD"),
                        rs.getString("LUONG"),
                        rs.getString("NGAYBD"),
                        rs.getString("NGAYKT"),
                        rs.getString("TENNV"),
                        rs.getString("TENPB"),
                        rs.getString("TENCV")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi load: " + ex.getMessage());
        }
    }

    private void addHD() {
        String nvIdStr = txtNhanVienId.getText().trim();
        if (nvIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã nhân viên!");
            return;
        }
        Integer nvId = Integer.parseInt(nvIdStr);
        String sql = "INSERT INTO HOPDONG(LOAIHD, LUONG, NGAYBD, NGAYKT, MANV) VALUES(?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtLoai.getText().trim());
            ps.setString(2, txtLuong.getText().trim());
            ps.setObject(3, txtNgayBD.getText().trim().isEmpty() ? null : java.sql.Date.valueOf(txtNgayBD.getText().trim()));
            ps.setObject(4, txtNgayKT.getText().trim().isEmpty() ? null : java.sql.Date.valueOf(txtNgayKT.getText().trim()));
            ps.setObject(5, nvId);
            ps.executeUpdate();
            loadData("");
            JOptionPane.showMessageDialog(this, "Thêm hợp đồng thành công");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void editHD() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn hợp đồng để sửa");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        Integer nvId = txtNhanVienId.getText().trim().isEmpty() ? null : Integer.parseInt(txtNhanVienId.getText().trim());
        String sql = "UPDATE HOPDONG SET LOAIHD=?, LUONG=?, NGAYBD=?, NGAYKT=?, MANV=? WHERE MAHD=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtLoai.getText().trim());
            ps.setString(2, txtLuong.getText().trim());
            ps.setObject(3, txtNgayBD.getText().trim().isEmpty() ? null : java.sql.Date.valueOf(txtNgayBD.getText().trim()));
            ps.setObject(4, txtNgayKT.getText().trim().isEmpty() ? null : java.sql.Date.valueOf(txtNgayKT.getText().trim()));
            ps.setObject(5, nvId);
            ps.setInt(6, id);
            ps.executeUpdate();
            loadData("");
            JOptionPane.showMessageDialog(this, "Sửa thành công");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void deleteHD() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Chọn hợp đồng để xóa");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa hợp đồng?") == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM HOPDONG WHERE MAHD=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData("");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        }
    }
}
