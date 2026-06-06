package com.hopik.app.controller;

import com.hopik.app.exception.AppException;
import com.hopik.app.model.User;
import com.hopik.app.service.CartService;
import com.hopik.app.service.impl.CartServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

@WebServlet("/cart/add")
public class AddToCartServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger();
    private final CartService cartService = new CartServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String productIdParam = request.getParameter("productId");

        int productId;
        try {
            productId = Integer.parseInt(productIdParam);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        User user = (User) request.getSession().getAttribute("user");

        try {
            cartService.addToCart(user.getId(), productId);
        } catch (AppException e) {
            logger.warn("Add to cart failed: {}", e.getMessage());
            request.getSession().setAttribute("cartError", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/products");
    }
}
