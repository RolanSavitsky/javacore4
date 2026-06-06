package com.hopik.app.dao.impl;

import com.hopik.app.dao.CartItemDAO;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;
import com.hopik.app.model.Product;
import com.hopik.app.util.ConnectionPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CartItemDAOImpl implements CartItemDAO {
    private static final Logger logger = LogManager.getLogger();

    private static final String FIND_BY_USER =
            "SELECT ci.quantity, p.id, p.name, p.price, p.quantity as stock " +
                    "FROM cart_items ci JOIN products p ON ci.product_id = p.id " +
                    "WHERE ci.user_id = ?";

    private static final String ADD_OR_UPDATE =
            "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, 1) " +
                    "ON DUPLICATE KEY UPDATE quantity = quantity + 1";

    private static final String DECREASE =
            "UPDATE cart_items SET quantity = quantity - 1 " +
                    "WHERE user_id = ? AND product_id = ? AND quantity > 1";

    private static final String REMOVE =
            "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";

    private static final String GET_QUANTITY =
            "SELECT quantity FROM cart_items WHERE user_id = ? AND product_id = ?";

    @Override
    public List<CartItem> findByUserId(int userId) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(FIND_BY_USER);
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();

            List<CartItem> items = new ArrayList<>();
            while (resultSet.next()) {
                Product product = new Product();
                product.setId(resultSet.getInt("id"));
                product.setName(resultSet.getString("name"));
                product.setPrice(resultSet.getBigDecimal("price"));
                product.setQuantity(resultSet.getInt("stock"));

                CartItem item = new CartItem(product, resultSet.getInt("quantity"));
                items.add(item);
            }

            return items;

        } catch (SQLException e) {
            logger.error("Error finding cart items for user {}", userId, e);
            throw new AppException("Failed to load cart", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    @Override
    public void addOrUpdate(int userId, int productId) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement statement = connection.prepareStatement(ADD_OR_UPDATE);
            statement.setInt(1, userId);
            statement.setInt(2, productId);
            statement.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error adding to cart user={} product={}", userId, productId, e);
            throw new AppException("Failed to add to cart", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }

    @Override
    public void decreaseOrRemove(int userId, int productId) throws AppException {
        Connection connection = null;

        try {
            connection = ConnectionPool.getInstance().getConnection();
            PreparedStatement getQuantity = connection.prepareStatement(GET_QUANTITY);
            getQuantity.setInt(1, userId);
            getQuantity.setInt(2, productId);
            ResultSet resultSet = getQuantity.executeQuery();

            if (resultSet.next()) {
                int quantity = resultSet.getInt("quantity");
                if (quantity <= 1) {
                    PreparedStatement delete = connection.prepareStatement(REMOVE);
                    delete.setInt(1, userId);
                    delete.setInt(2, productId);
                    delete.executeUpdate();
                } else {
                    PreparedStatement decrease = connection.prepareStatement(DECREASE);
                    decrease.setInt(1, userId);
                    decrease.setInt(2, productId);
                    decrease.executeUpdate();
                }
            }

        } catch (SQLException e) {
            logger.error("Error decreasing cart item user={} product={}", userId, productId, e);
            throw new AppException("Failed to update cart", e);

        } finally {
            ConnectionPool.getInstance().releaseConnection(connection);
        }
    }
}
