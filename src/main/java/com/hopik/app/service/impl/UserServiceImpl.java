package com.hopik.app.service.impl;

import com.hopik.app.dao.UserDAO;
import com.hopik.app.dao.impl.UserDAOImpl;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.User;
import com.hopik.app.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class UserServiceImpl implements UserService {
    private static final Logger logger = LogManager.getLogger();
    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    public void register(String userName, String userEmail, String userPassword) throws AppException {
        if (userName == null || userName.isBlank() ||
                userEmail == null || userEmail.isBlank() ||
                userPassword == null || userPassword.isBlank()) {
            logger.warn("Registration failed: empty fields");
            return;
        }

        Optional<User> existingUser = userDAO.findByEmail(userEmail);
        if (existingUser.isPresent()) {
            logger.warn("Registration failed: email already taken: {}", userEmail);
            return;
        }

        String hashedPassword = BCrypt.hashpw(userPassword, BCrypt.gensalt());

        User newUser = new User();
        newUser.setName(userName);
        newUser.setEmail(userEmail);
        newUser.setPassword(hashedPassword);

        userDAO.save(newUser);
    }

    @Override
    public Optional<User> login(String userEmail, String userPassword) throws AppException {
        if (userEmail == null || userEmail.isBlank() ||
                userPassword == null || userPassword.isBlank()) {
            return Optional.empty();
        }

        Optional<User> userOptional = userDAO.findByEmail(userEmail);
        if (userOptional.isEmpty()) {
            logger.warn("Login failed: user not found: {}", userEmail);
            return Optional.empty();
        }

        User user = userOptional.get();
        if (!BCrypt.checkpw(userPassword, user.getPassword())) {
            logger.warn("Login failed: wrong password for: {}", userEmail);
            return Optional.empty();
        }

        logger.info("User logged in successfully: {}", userEmail);
        return Optional.of(user);
    }
}
