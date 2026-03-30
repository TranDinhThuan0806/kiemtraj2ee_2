package com.example.springsecurity.service;

import com.example.springsecurity.model.*;
import com.example.springsecurity.repository.AccountRepository;
import com.example.springsecurity.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CartService cartService;

    @Transactional
    public Order createOrder(HttpSession session, String customerName,
                             String customerPhone, String customerAddress,
                             String username) {
        Map<Long, CartItem> cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống!");
        }

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setCustomerAddress(customerAddress);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");

        // Link to account
        accountRepository.findByLoginName(username).ifPresent(order::setAccount);

        // Create order details
        Long totalAmount = 0L;
        order.setOrderDetails(new ArrayList<>());

        for (CartItem cartItem : cart.values()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(cartItem.getProduct());
            detail.setQuantity(cartItem.getQuantity());
            detail.setUnitPrice(cartItem.getProduct().getPrice());
            order.getOrderDetails().add(detail);
            totalAmount += cartItem.getSubtotal();
        }

        order.setTotalAmount(totalAmount);

        // Save order (cascade saves details)
        Order savedOrder = orderRepository.save(order);

        // Clear cart
        cartService.clearCart(session);

        return savedOrder;
    }
}
