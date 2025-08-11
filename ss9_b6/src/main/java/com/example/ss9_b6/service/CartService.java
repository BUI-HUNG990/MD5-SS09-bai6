package com.example.ss9_b6.service;

import com.example.ss9_b6.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "cart";

    public List<Product> getCart(HttpSession session) {
        List<Product> cart = (List<Product>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public void addToCart(HttpSession session, Product product) {
        List<Product> cart = getCart(session);
        boolean found = false;
        for (Product p : cart) {
            if (p.getId().equals(product.getId())) {
                p.setQuantity(p.getQuantity() + product.getQuantity());
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(product);
        }
        session.setAttribute(CART_SESSION_KEY, cart);
    }
}
