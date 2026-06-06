package com.hopik.app.service.impl;

import com.hopik.app.dao.CartItemDAO;
import com.hopik.app.dao.impl.CartItemDAOImpl;
import com.hopik.app.exception.AppException;
import com.hopik.app.model.CartItem;
import com.hopik.app.service.CartService;
import com.hopik.app.service.ProductService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class CartServiceImpl implements CartService {
    private static final Logger logger = LogManager.getLogger();
    private final CartItemDAO cartItemDAO = new CartItemDAOImpl();
    private final ProductService productService = new ProductServiceImpl();

    @Override
    public List<CartItem> getCart(int userId) throws AppException {
        return cartItemDAO.findByUserId(userId);
    }

    @Override
    public void addToCart(int userId, int productId) throws AppException {
        boolean decreased = productService.decreaseQuantity(productId);
        if (!decreased) {
            throw new AppException("Товар закончился");
        }

        cartItemDAO.addOrUpdate(userId, productId);
    }

    @Override
    public void removeFromCart(int userId, int productId) throws AppException {
        productService.increaseQuantity(productId, 1);
        cartItemDAO.decreaseOrRemove(userId, productId);
    }
}
