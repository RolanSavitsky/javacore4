package com.hopik.app.service.impl;

import com.hopik.app.dao.CartItemDAO;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
        return List.of();
    }

    @Override
    public void addOrUpdate(int userId, int productId) throws AppException {

    }

    @Override
    public void decreaseOrRemove(int userId, int productId) throws AppException {

    }

    @Override
    public void remove(int userId, int productId) throws AppException {

    }
}
