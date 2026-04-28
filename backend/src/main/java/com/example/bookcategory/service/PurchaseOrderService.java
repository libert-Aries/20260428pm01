package com.example.bookcategory.service;

import com.example.bookcategory.entity.PurchaseOrder;
import com.example.bookcategory.entity.OrderStatus;
import java.util.List;
import java.util.Optional;

public interface PurchaseOrderService {
    List<PurchaseOrder> getAllOrders();
    
    List<PurchaseOrder> getOrdersByStatus(OrderStatus status);
    
    Optional<PurchaseOrder> getOrderById(Long id);
    
    PurchaseOrder createOrder(PurchaseOrder order);
    
    PurchaseOrder updateOrder(Long id, PurchaseOrder order);
    
    void deleteOrder(Long id);
    
    PurchaseOrder approveOrder(Long id, String approvedBy);
    
    PurchaseOrder receiveOrder(Long id);
    
    PurchaseOrder cancelOrder(Long id);
    
    long countByStatus(OrderStatus status);
}