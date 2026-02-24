package com.eagritrade.repository;

import com.eagritrade.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyer_UserId(Long buyerId);
    List<Order> findByProduct_Farmer_UserId(Long farmerId);
    Optional<Order> findByBid_BidId(Long bidId);
}
