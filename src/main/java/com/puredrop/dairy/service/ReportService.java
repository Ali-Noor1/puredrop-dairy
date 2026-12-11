
package com.puredrop.dairy.service;

import com.puredrop.dairy.dto.RouteSummaryDto;
import com.puredrop.dairy.repository.DeliveryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final DeliveryRepository deliveryRepository;

    public ReportService(
            DeliveryRepository deliveryRepository) {

        this.deliveryRepository = deliveryRepository;
    }

    @Transactional(readOnly = true)
    public List<RouteSummaryDto> getRouteSummary() {

        return deliveryRepository.getRouteSummary();
    }
}
