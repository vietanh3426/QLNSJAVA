package MAIN;

import javax.swing.*;

public class MenuForm extends JFrame {
    public MenuForm() {
        setTitle("menu");
        setSize(800,500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        JMenuBar mb = new JMenuBar();
        JMenu mDanhMuc = new JMenu("Danh Mục");
        JMenuItem miPhongBan = new JMenuItem("Phòng Ban");
        JMenuItem miChucVu = new JMenuItem("Chức Vụ");
        mDanhMuc.add(miPhongBan); mDanhMuc.add(miChucVu);

        JMenu mHoSo = new JMenu("Quản Lý Hồ Sơ");
        JMenuItem miNhanVien = new JMenuItem("Hồ Sơ Nhân Viên");
        JMenuItem miHopDong = new JMenuItem("Hợp Đồng");
        mHoSo.add(miNhanVien); mHoSo.add(miHopDong);

        JMenu mTaiKhoan = new JMenu("Quản Lý Tài Khoản");
        JMenuItem miTaiKhoan = new JMenuItem("Tài Khoản");
        mTaiKhoan.add(miTaiKhoan);

        JMenu mThoat = new JMenu("Thoát");
        JMenuItem miLogout = new JMenuItem("Đăng xuất");
        mThoat.add(miLogout);

        mb.add(mDanhMuc); mb.add(mHoSo); mb.add(mTaiKhoan); mb.add(mThoat);
        setJMenuBar(mb);

        miPhongBan.addActionListener(e -> new PhongBanForm().setVisible(true));
        miChucVu.addActionListener(e -> new ChucVuForm().setVisible(true));
        miNhanVien.addActionListener(e -> new NhanVienForm().setVisible(true));
        miHopDong.addActionListener(e -> new HopDongForm().setVisible(true));
        miTaiKhoan.addActionListener(e -> new TaiKhoanForm().setVisible(true));
        miLogout.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });
    }
}
