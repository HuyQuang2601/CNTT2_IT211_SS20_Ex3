package btvn.ex3.config;

import btvn.ex3.entity.*;
import btvn.ex3.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create test user
        if (appUserRepository.findByUsername("testuser").isEmpty()) {
            AppUser user = new AppUser();
            user.setUsername("testuser");
            user.setPassword(passwordEncoder.encode("password123"));
            user.setEmail("testuser@example.com");
            appUserRepository.save(user);

            // Create products
            Product product1 = new Product();
            product1.setName("Laptop");
            product1.setPrice(new BigDecimal("1500.00"));
            productRepository.save(product1);

            Product product2 = new Product();
            product2.setName("Mouse");
            product2.setPrice(new BigDecimal("25.00"));
            productRepository.save(product2);

            Product product3 = new Product();
            product3.setName("Keyboard");
            product3.setPrice(new BigDecimal("75.00"));
            productRepository.save(product3);

            // Create completed orders
            PurchaseOrder order1 = new PurchaseOrder();
            order1.setOrderDate(LocalDateTime.now().minusDays(5));
            order1.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
            order1.setUser(user);
            purchaseOrderRepository.save(order1);

            OrderItem item1 = new OrderItem();
            item1.setOrder(order1);
            item1.setProduct(product1);
            item1.setQuantity(1);
            item1.setUnitPrice(product1.getPrice());
            orderItemRepository.save(item1);

            OrderItem item2 = new OrderItem();
            item2.setOrder(order1);
            item2.setProduct(product2);
            item2.setQuantity(2);
            item2.setUnitPrice(product2.getPrice());
            orderItemRepository.save(item2);

            order1.setOrderItems(List.of(item1, item2));
            purchaseOrderRepository.save(order1);

            // Another completed order
            PurchaseOrder order2 = new PurchaseOrder();
            order2.setOrderDate(LocalDateTime.now().minusDays(2));
            order2.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
            order2.setUser(user);
            purchaseOrderRepository.save(order2);

            OrderItem item3 = new OrderItem();
            item3.setOrder(order2);
            item3.setProduct(product3);
            item3.setQuantity(1);
            item3.setUnitPrice(product3.getPrice());
            orderItemRepository.save(item3);

            order2.setOrderItems(List.of(item3));
            purchaseOrderRepository.save(order2);

            // Create a pending order (should not be counted in summary)
            PurchaseOrder order3 = new PurchaseOrder();
            order3.setOrderDate(LocalDateTime.now().minusDays(1));
            order3.setStatus(PurchaseOrder.OrderStatus.PENDING);
            order3.setUser(user);
            purchaseOrderRepository.save(order3);

            OrderItem item4 = new OrderItem();
            item4.setOrder(order3);
            item4.setProduct(product1);
            item4.setQuantity(1);
            item4.setUnitPrice(product1.getPrice());
            orderItemRepository.save(item4);

            order3.setOrderItems(List.of(item4));
            purchaseOrderRepository.save(order3);

            System.out.println("Data initialized successfully!");
            System.out.println("Test user: testuser / password123");
        }
    }
}
