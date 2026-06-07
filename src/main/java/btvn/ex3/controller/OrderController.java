package btvn.ex3.controller;

import btvn.ex3.dto.OrderSummaryDTO;
import btvn.ex3.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> getMySummary() {
        OrderSummaryDTO summary = orderService.getMyOrderSummary();
        return ResponseEntity.ok(summary);
    }
}
