package com.garden.shop.repository;

import com.garden.shop.model.Order;
import com.garden.shop.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUser(User user, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId")
    Page<Order> findByUser_Id(@Param("userId") Long userId, Pageable pageable);
    
    List<Order> findByStatus(String status);
}