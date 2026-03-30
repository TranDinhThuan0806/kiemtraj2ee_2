package com.example.springsecurity.controller;

import com.example.springsecurity.model.CartItem;
import com.example.springsecurity.model.Order;
import com.example.springsecurity.model.Product;
import com.example.springsecurity.service.CartService;
import com.example.springsecurity.service.OrderService;
import com.example.springsecurity.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    // Hiển thị giỏ hàng
    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        Map<Long, CartItem> cart = cartService.getCart(session);
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalAmount", cartService.getTotalAmount(session));
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));
        return "cart";
    }

    // Thêm sản phẩm vào giỏ
    @PostMapping("/cart/add/{productId}")
    public String addToCart(@PathVariable("productId") Long productId,
                           @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                           @RequestParam(value = "redirectUrl", defaultValue = "/products") String redirectUrl,
                           HttpSession session) {
        Product product = productService.getProductById(productId);
        if (product != null) {
            cartService.addToCart(session, product, quantity);
        }
        return "redirect:" + redirectUrl;
    }

    // Cập nhật số lượng
    @PostMapping("/cart/update/{productId}")
    public String updateQuantity(@PathVariable("productId") Long productId,
                                 @RequestParam("quantity") int quantity,
                                 HttpSession session) {
        cartService.updateQuantity(session, productId, quantity);
        return "redirect:/cart";
    }

    // Xóa khỏi giỏ
    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable("productId") Long productId,
                                HttpSession session) {
        cartService.removeFromCart(session, productId);
        return "redirect:/cart";
    }

    // Form đặt hàng
    @GetMapping("/checkout")
    public String showCheckout(Model model, HttpSession session) {
        Map<Long, CartItem> cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("username", auth.getName());
        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalAmount", cartService.getTotalAmount(session));
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));
        return "checkout";
    }

    // Xử lý đặt hàng
    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("customerName") String customerName,
                                  @RequestParam("customerPhone") String customerPhone,
                                  @RequestParam("customerAddress") String customerAddress,
                                  HttpSession session, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        try {
            Order order = orderService.createOrder(session, customerName, customerPhone, customerAddress, username);
            model.addAttribute("order", order);
            model.addAttribute("cartItemCount", 0);
            return "order-success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }
}
