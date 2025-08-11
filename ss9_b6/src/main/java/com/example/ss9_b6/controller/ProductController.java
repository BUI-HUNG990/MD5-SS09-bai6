package com.example.ss9_b6.controller;

import com.example.ss9_b6.model.Product;
import com.example.ss9_b6.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ProductController {

    private final CartService cartService;

    public ProductController(CartService cartService) {
        this.cartService = cartService;
    }

    private List<Product> availableProducts = Arrays.asList(
            new Product(1L, "SP001", "Sản phẩm A", 100000, "Mô tả sản phẩm A", "/images/a.jpg", 1),
            new Product(2L, "SP002", "Sản phẩm B", 200000, "Mô tả sản phẩm B", "/images/b.jpg", 1),
            new Product(3L, "SP003", "Sản phẩm C", 300000, "Mô tả sản phẩm C", "/images/c.jpg", 1)
    );

    @GetMapping("/")
    public String showProducts(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Product> products;
        if (keyword == null || keyword.trim().isEmpty()) {
            products = availableProducts;
        } else {
            String lowerKeyword = keyword.toLowerCase();
            products = availableProducts.stream()
                    .filter(p -> p.getName().toLowerCase().contains(lowerKeyword)
                            || p.getCode().toLowerCase().contains(lowerKeyword))
                    .collect(Collectors.toList());
        }

        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("noResult", products.isEmpty());
        return "products";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam("id") Long id,
                            @RequestParam("quantity") int quantity,
                            HttpSession session) {

        Product selectedProduct = availableProducts.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (selectedProduct != null) {
            cartService.addToCart(session, new Product(id, selectedProduct.getCode(),
                    selectedProduct.getName(), selectedProduct.getPrice(),
                    selectedProduct.getDescription(), selectedProduct.getImageUrl(),
                    quantity));
        }
        return "redirect:/";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        return "cart";
    }
}

