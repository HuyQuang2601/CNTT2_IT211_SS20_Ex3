package btvn.ex3.service;

import btvn.ex3.dto.OrderSummaryDTO;
import btvn.ex3.entity.AppUser;
import btvn.ex3.entity.OrderItem;
import btvn.ex3.entity.PurchaseOrder;
import btvn.ex3.repository.AppUserRepository;
import btvn.ex3.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderSummaryDTO getMyOrderSummary() {
        // Get current user from SecurityContextHolder
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Get user entity
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get all orders with order items for this user
        List<PurchaseOrder> orders = purchaseOrderRepository.findByUserWithOrderItems(user);

        // Process data using Stream API - NO TRADITIONAL LOOPS OR ARRAYS ALLOWED

        // Filter COMPLETED orders
        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == PurchaseOrder.OrderStatus.COMPLETED)
                .toList();

        // Calculate total spent using Stream API
        BigDecimal totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getUnitPrice().doubleValue() * item.getQuantity())
                .mapToObj(BigDecimal::valueOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Extract distinct product names using Stream API
        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .toList();

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
