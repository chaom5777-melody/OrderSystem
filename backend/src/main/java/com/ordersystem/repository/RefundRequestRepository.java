package com.ordersystem.repository;

import com.ordersystem.model.RefundRequest;
import com.ordersystem.model.RefundRequest.RefundStatus;
import com.ordersystem.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RefundRequestRepository extends JpaRepository<RefundRequest, Long> {
    
    List<RefundRequest> findByOrderId(Long orderId);
    
    List<RefundRequest> findByStatus(RefundStatus status);
    
    Optional<RefundRequest> findByRefundId(String refundId);
    
    @Query("SELECT r FROM RefundRequest r WHERE r.order.id = :orderId AND r.status IN :statuses")
    List<RefundRequest> findByOrderIdAndStatusIn(@Param("orderId") Long orderId, @Param("statuses") List<RefundStatus> statuses);
    
    @Query("SELECT COUNT(r) FROM RefundRequest r WHERE r.status = :status")
    Long countByStatus(@Param("status") RefundStatus status);
}