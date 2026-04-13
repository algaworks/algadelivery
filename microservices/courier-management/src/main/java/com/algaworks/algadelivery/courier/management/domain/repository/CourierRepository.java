package com.algaworks.algadelivery.courier.management.domain.repository;

import com.algaworks.algadelivery.courier.management.domain.model.Courier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CourierRepository extends JpaRepository<Courier, UUID> {
    Optional<Courier> findTop1ByOrderByLastFulfilledDeliveryAtAsc();

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END FROM Courier c JOIN c.pendingDeliveries d WHERE d.id = :deliveryId")
    boolean existsByPendingDeliveries_id(@Param("deliveryId") UUID deliveryId);

    @Query("SELECT c FROM Courier c JOIN c.pendingDeliveries d WHERE d.id = :deliveryId")
    Optional<Courier> findByPendingDeliveries_id(@Param("deliveryId") UUID deliveryId);
}
