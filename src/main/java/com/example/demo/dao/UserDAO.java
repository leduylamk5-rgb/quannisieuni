package com.example.demo.dao;

import java.util.Optional;

import com.example.demo.daointerface.BaseDAO;
import com.example.demo.model.User;

public interface UserDAO extends BaseDAO<User, Integer> {

	boolean updatePassword(int idUser, String hashedPassword);

	boolean existsByUsername(String username);

	Optional<User> findByUsername(String username);

}