package com.example.bookcategory.service.impl;

import com.example.bookcategory.entity.Book;
import com.example.bookcategory.entity.PurchaseOrder;
import com.example.bookcategory.entity.OrderStatus;
import com.example.bookcategory.repository.BookRepository;
import com.example.bookcategory.repository.PurchaseOrderRepository;
import com.example.bookcategory.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Autowired
    private BookRepository bookRepository;

    @Override
    public List<PurchaseOrder> getAllOrders() {
        return purchaseOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<PurchaseOrder> getOrdersByStatus(OrderStatus status) {
        return purchaseOrderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    public Optional<PurchaseOrder> getOrderById(Long id) {
        return purchaseOrderRepository.findById(id);
    }

    @Override
    @Transactional
    public PurchaseOrder createOrder(PurchaseOrder order) {
        if (order.getUnitPrice() != null && order.getQuantity() != null) {
            order.setTotalAmount(order.getUnitPrice().multiply(BigDecimal.valueOf(order.getQuantity())));
        }
        order.setStatus(OrderStatus.PENDING);
        return purchaseOrderRepository.save(order);
    }

    @Override
    @Transactional
    public PurchaseOrder updateOrder(Long id, PurchaseOrder order) {
        Optional<PurchaseOrder> existingOrderOpt = purchaseOrderRepository.findById(id);
        if (existingOrderOpt.isPresent()) {
            PurchaseOrder existingOrder = existingOrderOpt.get();
            if (!existingOrder.getStatus().equals(OrderStatus.PENDING)) {
                throw new RuntimeException("只能编辑待审批状态的订单");
            }
            existingOrder.setBookTitle(order.getBookTitle());
            existingOrder.setBookAuthor(order.getBookAuthor());
            existingOrder.setBookIsbn(order.getBookIsbn());
            existingOrder.setBook(order.getBook());
            existingOrder.setCategory(order.getCategory());
            existingOrder.setQuantity(order.getQuantity());
            existingOrder.setUnitPrice(order.getUnitPrice());
            existingOrder.setSupplierName(order.getSupplierName());
            existingOrder.setSupplierContact(order.getSupplierContact());
            existingOrder.setExpectedArrivalDate(order.getExpectedArrivalDate());
            existingOrder.setRemark(order.getRemark());
            if (existingOrder.getUnitPrice() != null && existingOrder.getQuantity() != null) {
                existingOrder.setTotalAmount(existingOrder.getUnitPrice().multiply(BigDecimal.valueOf(existingOrder.getQuantity())));
            }
            return purchaseOrderRepository.save(existingOrder);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Optional<PurchaseOrder> orderOpt = purchaseOrderRepository.findById(id);
        if (orderOpt.isPresent()) {
            PurchaseOrder order = orderOpt.get();
            if (!order.getStatus().equals(OrderStatus.PENDING)) {
                throw new RuntimeException("只能删除待审批状态的订单");
            }
            purchaseOrderRepository.deleteById(id);
        }
    }

    @Override
    @Transactional
    public PurchaseOrder approveOrder(Long id, String approvedBy) {
        Optional<PurchaseOrder> orderOpt = purchaseOrderRepository.findById(id);
        if (orderOpt.isPresent()) {
            PurchaseOrder order = orderOpt.get();
            if (!order.getStatus().equals(OrderStatus.PENDING)) {
                throw new RuntimeException("只能审批待审批状态的订单");
            }
            order.setStatus(OrderStatus.WAITING);
            order.setApprovedBy(approvedBy);
            order.setApprovedAt(LocalDateTime.now());
            return purchaseOrderRepository.save(order);
        }
        return null;
    }

    @Override
    @Transactional
    public PurchaseOrder receiveOrder(Long id) {
        Optional<PurchaseOrder> orderOpt = purchaseOrderRepository.findById(id);
        if (orderOpt.isPresent()) {
            PurchaseOrder order = orderOpt.get();
            if (!order.getStatus().equals(OrderStatus.WAITING)) {
                throw new RuntimeException("只能确认待到货状态的订单");
            }
            
            order.setStatus(OrderStatus.RECEIVED);
            order.setActualArrivalDate(LocalDate.now());
            
            if (order.getBook() != null) {
                Book book = order.getBook();
                book.setStock(book.getStock() + order.getQuantity());
                bookRepository.save(book);
            } else {
                Book newBook = new Book();
                newBook.setTitle(order.getBookTitle());
                newBook.setAuthor(order.getBookAuthor());
                newBook.setIsbn(order.getBookIsbn());
                newBook.setPrice(order.getUnitPrice());
                newBook.setStock(order.getQuantity());
                newBook.setMinStock(0);
                newBook.setCategory(order.getCategory());
                bookRepository.save(newBook);
            }
            
            return purchaseOrderRepository.save(order);
        }
        return null;
    }

    @Override
    @Transactional
    public PurchaseOrder cancelOrder(Long id) {
        Optional<PurchaseOrder> orderOpt = purchaseOrderRepository.findById(id);
        if (orderOpt.isPresent()) {
            PurchaseOrder order = orderOpt.get();
            if (order.getStatus().equals(OrderStatus.RECEIVED)) {
                throw new RuntimeException("已到货的订单不能取消");
            }
            order.setStatus(OrderStatus.CANCELLED);
            return purchaseOrderRepository.save(order);
        }
        return null;
    }

    @Override
    public long countByStatus(OrderStatus status) {
        return purchaseOrderRepository.countByStatus(status);
    }
}