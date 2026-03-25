package com.example.demo.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.dao.impl.UserDAOImpl;
import com.example.demo.model.User;

@Service
public class DangNhapService {

    private final UserDAOImpl userDAO;
	// ✅ CHỈ constructor injection – KHÔNG new DAO
    public DangNhapService(UserDAOImpl userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Đăng nhập
     * @return UserView (KHÔNG chứa password) 또는 null nếu sai
     */
    public UserView dangNhap(String username, String passwordPlain) {

        Optional<User> opt = userDAO.findByUsername(username);
        if (opt.isEmpty()) return null;

        User dbUser = opt.get();

        // ===== TẠM THỜI plaintext (CHỈ học, KHÔNG production) =====
        boolean matched =
                dbUser.getPassword() != null &&
                dbUser.getPassword().equals(passwordPlain);

        // ===== SAU NÀY DÙNG BCrypt =====
        // boolean matched = passwordEncoder.matches(passwordPlain, dbUser.getPassword());

        if (!matched) return null;

        return UserView.from(dbUser);
    }

    /** Kiểm tra username đã tồn tại */
    public boolean kiemTraTonTaiUsername(String username) {
        return userDAO.existsByUsername(username);
    }

    /** Đăng ký user (password plaintext – cải tiến sau) */
    public boolean dangKy(User newUser, String plainPassword) {

        if (kiemTraTonTaiUsername(newUser.getUsername())) {
            return false;
        }

        newUser.setPassword(plainPassword);
        return userDAO.insert(newUser);
    }

    // ================= DTO an toàn =================

    public static class UserView {
        private int id_user;
        private String username;
        private String vai_tro;
        private Integer id_nhan_vien;

        public int getId_user() { return id_user; }
        public String getUsername() { return username; }
        public String getVai_tro() { return vai_tro; }
        public Integer getId_nhan_vien() { return id_nhan_vien; }

        public static UserView from(User u) {
            UserView v = new UserView();
            v.id_user = u.getId_user();
            v.username = u.getUsername();
            v.vai_tro = u.getVai_tro();
            v.id_nhan_vien = u.getId_nhan_vien();
            return v;
        }
    }
}
