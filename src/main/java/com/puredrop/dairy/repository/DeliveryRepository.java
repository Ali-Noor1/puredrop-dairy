
package com.puredrop.dairy.repository;

import com.puredrop.dairy.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
}
