package com.hopik.app.service;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.User;

import java.util.Optional;

public interface UserService {
    void register(String userName, String userEmail, String userPassword) throws AppException;
    Optional<User> login(String userEmail, String userPassword) throws AppException;
}
