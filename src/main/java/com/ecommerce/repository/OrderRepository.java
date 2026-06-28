package com.ecommerce.repository;

import com.ecommerce.domain.Order;
import com.ecommerce.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findAllByMemberId(String memberId);
    List<Order> findAllByMemberIdAndStatus(String memberId, OrderStatus status);
}
