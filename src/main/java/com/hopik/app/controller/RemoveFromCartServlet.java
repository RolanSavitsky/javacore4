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

@WebServlet("/cart/remove")
public class RemoveFromCartServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger();
    private final CartService cartService = new CartServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String productIdParam = request.getParameter("productId");
        if (productIdParam == null || productIdParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(productIdParam);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        User user = (User) request.getSession().getAttribute("user");

        try {
            cartService.removeFromCart(user.getId(), productId);
        } catch (AppException e) {
            logger.error("Remove from cart failed", e);
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
