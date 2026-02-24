package com.eagritrade.repository;

import com.eagritrade.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByProduct_ProductId(Long productId);
    List<Bid> findByBuyer_UserId(Long buyerId);
    List<Bid> findByProduct_Farmer_UserId(Long farmerId);
}
