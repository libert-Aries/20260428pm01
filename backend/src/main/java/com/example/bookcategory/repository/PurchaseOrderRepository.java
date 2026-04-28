package com.example.bookcategory.repository;

import com.example.bookcategory.entity.PurchaseOrder;
import com.example.bookcategory.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    
    List<PurchaseOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    
    List<PurchaseOrder> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT COUNT(p) FROM PurchaseOrder p WHERE p.status = ?1")
    long countByStatus(OrderStatus status);
}