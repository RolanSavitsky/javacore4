package com.hopik.app.dao.impl;

import com.hopik.app.dao.UserDAO;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.User;
import com.hopik.app.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {
    private static final Logger logger = LogManager.getLogger(UserDAOImpl.class);

    private static final String SELECT_BY_EMAIL =
            "SELECT id, name, email, password FROM users WHERE email = ?";

    private static final String INSERT_USER =
            "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

    @Override
    public Optional<User> findByEmail(String email) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMAIL);

            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapUser(resultSet));
            }
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Failed to find user by email: {}", email, e);
            throw new AppException("Failed to find user by email", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    @Override
    public void save(User userToSave) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(INSERT_USER);

            statement.setString(1, userToSave.getName());
            statement.setString(2, userToSave.getEmail());
            statement.setString(3, userToSave.getPassword());
            statement.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to save user: {}", userToSave, e);
            throw new AppException("Failed to save user", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    private User mapUser(ResultSet queryResult) throws SQLException {
        User user = new User();
        user.setId(queryResult.getInt("id"));
        user.setName(queryResult.getString("name"));
        user.setEmail(queryResult.getString("email"));
        user.setPassword(queryResult.getString("password"));
        return user;
    }
}
