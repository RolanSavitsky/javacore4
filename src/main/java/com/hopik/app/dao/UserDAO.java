package com.hopik.app.dao;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.User;

import java.util.Optional;

public interface UserDAO {
    Optional<User> findByEmail(String email) throws AppException;
    void save(User userToSave) throws AppException;
}