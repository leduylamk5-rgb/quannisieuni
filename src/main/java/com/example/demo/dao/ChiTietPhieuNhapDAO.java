package com.example.demo.dao;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.example.demo.daointerface.BaseDAO;
import com.example.demo.daointerface.StatisticTimeDAO;
import com.example.demo.daointerface.TimeFilterDAO;
import com.example.demo.model.ChiTietPhieuNhap;
import com.example.demo.model.NhanVien;


public interface ChiTietPhieuNhapDAO extends
        BaseDAO<ChiTietPhieuNhap, Integer>,
        TimeFilterDAO<ChiTietPhieuNhap>,
        StatisticTimeDAO {
    
    List<ChiTietPhieuNhap> findByPhieuNhapId(int idPhieuNhap);
}
