package com.hopik.app.dao.impl;

import com.hopik.app.dao.ProductDAO;
import com.hopik.app.model.Product;
import com.hopik.app.exception.AppException;
import com.hopik.app.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAOImpl implements ProductDAO {
    private static final Logger logger = LogManager.getLogger();

    private static final String SELECT_ALL =
            "SELECT id, name, price, quantity " +
                    "FROM products";

    private static final String FIND_BY_ID =
            "SELECT id, name, price, quantity FROM products WHERE id = ?";

    private static final String UPDATE_QUANTITY =
            "UPDATE products SET quantity = ? WHERE id = ?";

    @Override
    public List<Product> findAll() throws AppException {
        List<Product> medicineList = new ArrayList<>();
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Product medicine = mapProduct(resultSet);
                medicineList.add(medicine);
            }

        } catch (SQLException databaseError) {
            logger.error("Failed to load all products", databaseError);
            throw new AppException("Failed to load all products", databaseError);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }

        return medicineList;
    }

    @Override
    public Optional<Product> findById(int id) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(FIND_BY_ID);
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(mapProduct(resultSet));
            }

            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Error finding product by id: {}", id, e);
            throw new AppException("Failed to find product by id", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    @Override
    public boolean updateQuantity(int productId, int newQuantity) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(UPDATE_QUANTITY);
            statement.setInt(1, newQuantity);
            statement.setInt(2, productId);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("Error updating quantity for product {}", productId, e);
            throw new AppException("Failed to update product quantity", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    private Product mapProduct(ResultSet queryResult) throws SQLException {
        Product product = new Product();
        product.setId(queryResult.getInt("id"));
        product.setName(queryResult.getString("name"));
        product.setPrice(queryResult.getBigDecimal("price"));
        product.setQuantity(queryResult.getInt("quantity"));
        return product;
    }
}