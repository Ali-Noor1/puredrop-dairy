
package com.puredrop.dairy.repository;

import com.puredrop.dairy.entity.Delivery;
import com.puredrop.dairy.dto.RouteSummaryDto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DeliveryRepository
        extends JpaRepository<Delivery, Long> {

    @Query("""
        SELECT new com.puredrop.dairy.dto.RouteSummaryDto(
            d.route.name,
            SUM(d.litres),
            COUNT(d.id)
        )
        FROM Delivery d
        GROUP BY d.route.id, d.route.name
        ORDER BY d.route.name
        """)
    List<RouteSummaryDto> getRouteSummary();
}
