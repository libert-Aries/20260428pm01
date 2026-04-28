package com.example.bookcategory.controller;

import com.example.bookcategory.common.Result;
import com.example.bookcategory.entity.PurchaseOrder;
import com.example.bookcategory.entity.OrderStatus;
import com.example.bookcategory.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @GetMapping
    public Result<List<PurchaseOrder>> getAllOrders() {
        List<PurchaseOrder> orders = purchaseOrderService.getAllOrders();
        return Result.success(orders);
    }

    @GetMapping("/status/{status}")
    public Result<List<PurchaseOrder>> getOrdersByStatus(@PathVariable String status) {
        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            List<PurchaseOrder> orders = purchaseOrderService.getOrdersByStatus(orderStatus);
            return Result.success(orders);
        } catch (IllegalArgumentException e) {
            return Result.error("无效的订单状态");
        }
    }

    @GetMapping("/{id}")
    public Result<PurchaseOrder> getOrderById(@PathVariable Long id) {
        Optional<PurchaseOrder> order = purchaseOrderService.getOrderById(id);
        return order.map(Result::success)
                .orElseGet(() -> Result.error(404, "订单不存在"));
    }

    @GetMapping("/count/{status}")
    public Result<Long> countByStatus(@PathVariable String status) {
        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            long count = purchaseOrderService.countByStatus(orderStatus);
            return Result.success(count);
        } catch (IllegalArgumentException e) {
            return Result.error("无效的订单状态");
        }
    }

    @PostMapping
    public Result<PurchaseOrder> createOrder(@RequestBody PurchaseOrder order) {
        try {
            PurchaseOrder created = purchaseOrderService.createOrder(order);
            return Result.success(created);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<PurchaseOrder> updateOrder(@PathVariable Long id, @RequestBody PurchaseOrder order) {
        try {
            PurchaseOrder updated = purchaseOrderService.updateOrder(id, order);
            return updated != null ? Result.success(updated) : Result.error(404, "订单不存在");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable Long id) {
        try {
            purchaseOrderService.deleteOrder(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public Result<PurchaseOrder> approveOrder(@PathVariable Long id) {
        try {
            PurchaseOrder order = purchaseOrderService.approveOrder(id, "管理员");
            return order != null ? Result.success(order) : Result.error(404, "订单不存在");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/receive")
    public Result<PurchaseOrder> receiveOrder(@PathVariable Long id) {
        try {
            PurchaseOrder order = purchaseOrderService.receiveOrder(id);
            return order != null ? Result.success(order) : Result.error(404, "订单不存在");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result<PurchaseOrder> cancelOrder(@PathVariable Long id) {
        try {
            PurchaseOrder order = purchaseOrderService.cancelOrder(id);
            return order != null ? Result.success(order) : Result.error(404, "订单不存在");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}