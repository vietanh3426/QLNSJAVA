package MAIN;

import UTILS.DBConnection;
import java.sql.*;
import javax.swing.*;

public class LoginForm extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin, btnExit;

    public LoginForm() {
        setTitle("ĐĂNG NHẬP - QUẢN LÝ NHÂN SỰ");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 50, 100, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(150, 50, 150, 25);
        add(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 90, 100, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(150, 90, 150, 25);
        add(txtPass);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(80, 150, 100, 30);
        add(btnLogin);

        btnExit = new JButton("Exit");
        btnExit.setBounds(200, 150, 100, 30);
        add(btnExit);

        btnLogin.addActionListener(e -> checkLogin());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void checkLogin() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM TaiKhoan WHERE TENTK=? AND MATKHAU=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công!");
                new MenuForm().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new LoginForm().setVisible(true);
    }
}
