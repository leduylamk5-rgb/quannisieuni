package com.example.demo.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.demo.dao.LoSanPhamDAO;
import com.example.demo.model.LoSanPham;

@Repository
public class LoSanPhamDAOImpl implements LoSanPhamDAO {

    private final JdbcTemplate jdbcTemplate;

    public LoSanPhamDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ========================== ROW MAPPER ==========================

    private static class LoSanPhamRowMapper implements RowMapper<LoSanPham> {
        @Override
        public LoSanPham mapRow(ResultSet rs, int rowNum) throws SQLException {
            LoSanPham lo = new LoSanPham();
            lo.setId_lo(rs.getInt("id_lo"));
            lo.setId_sp(rs.getInt("id_sp"));
            lo.setId_phieu_nhap(rs.getInt("id_phieu_nhap"));
            lo.setSo_luong_nhap(rs.getInt("so_luong_nhap"));
            lo.setSo_luong_con(rs.getInt("so_luong_con"));
            lo.setDon_gia_nhap(rs.getDouble("don_gia_nhap"));

            if (rs.getTimestamp("ngay_nhap") != null) {
                lo.setNgay_nhap(rs.getTimestamp("ngay_nhap").toLocalDateTime());
            }
            if (rs.getTimestamp("ngay_san_xuat") != null) {
                lo.setNgay_san_xuat(rs.getTimestamp("ngay_san_xuat").toLocalDateTime());
            }
            if (rs.getTimestamp("han_su_dung") != null) {
                lo.setHan_su_dung(rs.getTimestamp("han_su_dung").toLocalDateTime());
            }
            return lo;
        }
    }

    private final RowMapper<LoSanPham> rowMapper = new LoSanPhamRowMapper();

    // ========================== INSERT ==========================

    @Override
    public Integer insertAndReturnId(LoSanPham entity) {
        String sql = """
            INSERT INTO lo_san_pham
            (id_sp, id_phieu_nhap, so_luong_nhap, so_luong_con, don_gia_nhap,
             ngay_nhap, ngay_san_xuat, han_su_dung)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        jdbcTemplate.update(
                sql,
                entity.getId_sp(),
                entity.getId_phieu_nhap(),
                entity.getSo_luong_nhap(),
                entity.getSo_luong_con(),
                entity.getDon_gia_nhap(),
                entity.getNgay_nhap(),
                entity.getNgay_san_xuat(),
                entity.getHan_su_dung()
        );

        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
    }

    @Override
    public boolean insert(LoSanPham entity) {
        Integer id = insertAndReturnId(entity);
        if (id != null && id > 0) {
            entity.setId_lo(id);
            return true;
        }
        return false;
    }

    // ========================== UPDATE / DELETE ==========================

    @Override
    public boolean update(LoSanPham entity) {
        String sql = """
            UPDATE lo_san_pham
            SET id_sp = ?, id_phieu_nhap = ?, so_luong_nhap = ?, so_luong_con = ?,
                don_gia_nhap = ?, ngay_nhap = ?, ngay_san_xuat = ?, han_su_dung = ?
            WHERE id_lo = ?
        """;

        return jdbcTemplate.update(
                sql,
                entity.getId_sp(),
                entity.getId_phieu_nhap(),
                entity.getSo_luong_nhap(),
                entity.getSo_luong_con(),
                entity.getDon_gia_nhap(),
                entity.getNgay_nhap(),
                entity.getNgay_san_xuat(),
                entity.getHan_su_dung(),
                entity.getId_lo()
        ) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        return jdbcTemplate.update(
                "DELETE FROM lo_san_pham WHERE id_lo = ?",
                id
        ) > 0;
    }

    // ========================== QUERY ==========================

    @Override
    public LoSanPham findById(Integer id) {
        List<LoSanPham> list = jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE id_lo = ?",
                rowMapper,
                id
        );
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<LoSanPham> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham ORDER BY id_lo DESC",
                rowMapper
        );
    }

    // ========================== TÌM THEO THỜI GIAN ==========================

    @Override
    public List<LoSanPham> findByDate(LocalDate date) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE DATE(ngay_nhap) = ?",
                rowMapper,
                date
        );
    }

    @Override
    public List<LoSanPham> findByMonth(YearMonth ym) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE YEAR(ngay_nhap) = ? AND MONTH(ngay_nhap) = ?",
                rowMapper,
                ym.getYear(),
                ym.getMonthValue()
        );
    }

    @Override
    public List<LoSanPham> findByYear(int year) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE YEAR(ngay_nhap) = ?",
                rowMapper,
                year
        );
    }

    // ========================== HẠN SỬ DỤNG ==========================

    @Override
    public List<LoSanPham> findByExpiryDate(LocalDate date) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE DATE(han_su_dung) = ?",
                rowMapper,
                date
        );
    }

    @Override
    public List<LoSanPham> findByExpiryBetween(LocalDate start, LocalDate end) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE DATE(han_su_dung) BETWEEN ? AND ?",
                rowMapper,
                start,
                end
        );
    }

    @Override
    public List<LoSanPham> findExpiringWithinDays(int days) {
        return jdbcTemplate.query(
                """
                SELECT * FROM lo_san_pham
                WHERE DATE(han_su_dung)
                BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)
                """,
                rowMapper,
                days
        );
    }

    @Override
    public List<LoSanPham> findExpired() {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE DATE(han_su_dung) < CURDATE()",
                rowMapper
        );
    }

    // ========================== THEO SẢN PHẨM / PHIẾU NHẬP ==========================

    @Override
    public List<LoSanPham> findBySanPhamId(int idSp) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE id_sp = ? ORDER BY id_lo DESC",
                rowMapper,
                idSp
        );
    }

    @Override
    public List<LoSanPham> findByPhieuNhapId(int idPhieuNhap) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE id_phieu_nhap = ? ORDER BY id_lo DESC",
                rowMapper,
                idPhieuNhap
        );
    }

    // ========================== TỒN KHO ==========================

    @Override
    public List<LoSanPham> findConHang() {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE so_luong_con > 0 ORDER BY han_su_dung ASC",
                rowMapper
        );
    }

    @Override
    public List<LoSanPham> findConHangBySanPhamId(int idSp) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE id_sp = ? AND so_luong_con > 0 ORDER BY han_su_dung ASC",
                rowMapper,
                idSp
        );
    }

    @Override
    public List<LoSanPham> findBySanPhamIdOrderByExpiryAsc(int idSp) {
        return jdbcTemplate.query(
                "SELECT * FROM lo_san_pham WHERE id_sp = ? ORDER BY han_su_dung ASC",
                rowMapper,
                idSp
        );
    }

    // ========================== CẬP NHẬT SỐ LƯỢNG ==========================

    @Override
    public boolean updateSoLuongCon(int idLo, int soLuongConMoi) {
        return jdbcTemplate.update(
                "UPDATE lo_san_pham SET so_luong_con = ? WHERE id_lo = ?",
                soLuongConMoi,
                idLo
        ) > 0;
    }

    @Override
    public boolean tangSoLuongCon(int idLo, int soLuongThem) {
        return jdbcTemplate.update(
                "UPDATE lo_san_pham SET so_luong_con = so_luong_con + ? WHERE id_lo = ?",
                soLuongThem,
                idLo
        ) > 0;
    }

    @Override
    public boolean giamSoLuongCon(int idLo, int soLuongBot) {
        return jdbcTemplate.update(
                """
                UPDATE lo_san_pham
                SET so_luong_con = so_luong_con - ?
                WHERE id_lo = ? AND so_luong_con >= ?
                """,
                soLuongBot,
                idLo,
                soLuongBot
        ) > 0;
    }
}
