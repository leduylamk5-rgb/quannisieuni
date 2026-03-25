package com.example.demo.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.demo.dao.HoaDonDAO;
import com.example.demo.daointerface.StatisticTimeDAO;
import com.example.demo.model.HoaDon;

@Repository
public class HoaDonDAOImpl implements HoaDonDAO, StatisticTimeDAO {

    private final JdbcTemplate jdbcTemplate;

    public HoaDonDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ========================== ROW MAPPER ==========================

    private static class HoaDonRowMapper implements RowMapper<HoaDon> {
        @Override
        public HoaDon mapRow(ResultSet rs, int rowNum) throws SQLException {
            HoaDon hd = new HoaDon();
            hd.setId_hoa_don(rs.getInt("id_hoa_don"));
            hd.setId_kh(rs.getInt("id_kh"));
            hd.setId_nhan_vien(rs.getInt("id_nhan_vien"));

            if (rs.getTimestamp("ngay_lap") != null) {
                hd.setNgay_lap(rs.getTimestamp("ngay_lap").toLocalDateTime());
            }

            hd.setTong_tien(rs.getDouble("tong_tien"));
            hd.setGiam_gia(rs.getDouble("giam_gia"));
            hd.setPhuong_thuc_thanh_toan(rs.getString("phuong_thuc_thanh_toan"));
            hd.setGhi_chu(rs.getString("ghi_chu"));
            return hd;
        }
    }

    private final RowMapper<HoaDon> rowMapper = new HoaDonRowMapper();

    // ========================== INSERT ==========================

    @Override
    public Integer insertAndReturnId(HoaDon entity) {
        String sql = """
            INSERT INTO hoa_don
            (id_kh, id_nhan_vien, ngay_lap, tong_tien, giam_gia,
             phuong_thuc_thanh_toan, ghi_chu)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        jdbcTemplate.update(
                sql,
                entity.getId_kh(),
                entity.getId_nhan_vien(),
                entity.getNgay_lap(),
                entity.getTong_tien(),
                entity.getGiam_gia(),
                entity.getPhuong_thuc_thanh_toan(),
                entity.getGhi_chu()
        );

        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
    }

    @Override
    public boolean insert(HoaDon entity) {
        Integer id = insertAndReturnId(entity);
        if (id != null && id > 0) {
            entity.setId_hoa_don(id);
            return true;
        }
        return false;
    }

    // ========================== UPDATE / DELETE ==========================

    @Override
    public boolean update(HoaDon entity) {
        String sql = """
            UPDATE hoa_don
            SET id_kh = ?, id_nhan_vien = ?, ngay_lap = ?, tong_tien = ?,
                giam_gia = ?, phuong_thuc_thanh_toan = ?, ghi_chu = ?
            WHERE id_hoa_don = ?
        """;

        return jdbcTemplate.update(
                sql,
                entity.getId_kh(),
                entity.getId_nhan_vien(),
                entity.getNgay_lap(),
                entity.getTong_tien(),
                entity.getGiam_gia(),
                entity.getPhuong_thuc_thanh_toan(),
                entity.getGhi_chu(),
                entity.getId_hoa_don()
        ) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM hoa_don WHERE id_hoa_don = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    // ========================== QUERY ==========================

    @Override
    public HoaDon findById(Integer id) {
        String sql = "SELECT * FROM hoa_don WHERE id_hoa_don = ?";
        List<HoaDon> list = jdbcTemplate.query(sql, rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<HoaDon> findAll() {
        String sql = "SELECT * FROM hoa_don ORDER BY ngay_lap DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public List<HoaDon> findByDate(LocalDate date) {
        String sql = "SELECT * FROM hoa_don WHERE DATE(ngay_lap) = ? ORDER BY ngay_lap DESC";
        return jdbcTemplate.query(sql, rowMapper, date);
    }

    @Override
    public List<HoaDon> findByMonth(YearMonth ym) {
        String sql = """
            SELECT * FROM hoa_don
            WHERE YEAR(ngay_lap) = ? AND MONTH(ngay_lap) = ?
            ORDER BY ngay_lap DESC
        """;
        return jdbcTemplate.query(sql, rowMapper, ym.getYear(), ym.getMonthValue());
    }

    @Override
    public List<HoaDon> findByYear(int year) {
        String sql = "SELECT * FROM hoa_don WHERE YEAR(ngay_lap) = ? ORDER BY ngay_lap DESC";
        return jdbcTemplate.query(sql, rowMapper, year);
    }

    // ========================== THỐNG KÊ ==========================

    @Override
    public double sumAmountByDate(LocalDate date) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don WHERE DATE(ngay_lap) = ?",
                Double.class,
                date
        );
    }

    @Override
    public double sumAmountByMonth(YearMonth ym) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don WHERE YEAR(ngay_lap)=? AND MONTH(ngay_lap)=?",
                Double.class,
                ym.getYear(),
                ym.getMonthValue()
        );
    }

    @Override
    public double sumAmountByYear(int year) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don WHERE YEAR(ngay_lap)=?",
                Double.class,
                year
        );
    }

    @Override
    public int sumQuantityByDate(LocalDate date) {
        String sql = """
            SELECT COALESCE(SUM(ct.so_luong), 0)
            FROM hoa_don hd
            JOIN chi_tiet_hoa_don ct ON hd.id_hoa_don = ct.id_hoa_don
            WHERE DATE(hd.ngay_lap) = ?
        """;
        return jdbcTemplate.queryForObject(sql, Integer.class, date);
    }

    @Override
    public int sumQuantityByMonth(YearMonth ym) {
        String sql = """
            SELECT COALESCE(SUM(ct.so_luong), 0)
            FROM hoa_don hd
            JOIN chi_tiet_hoa_don ct ON hd.id_hoa_don = ct.id_hoa_don
            WHERE YEAR(hd.ngay_lap)=? AND MONTH(hd.ngay_lap)=?
        """;
        return jdbcTemplate.queryForObject(sql, Integer.class, ym.getYear(), ym.getMonthValue());
    }

    @Override
    public int sumQuantityByYear(int year) {
        String sql = """
            SELECT COALESCE(SUM(ct.so_luong), 0)
            FROM hoa_don hd
            JOIN chi_tiet_hoa_don ct ON hd.id_hoa_don = ct.id_hoa_don
            WHERE YEAR(hd.ngay_lap)=?
        """;
        return jdbcTemplate.queryForObject(sql, Integer.class, year);
    }
}