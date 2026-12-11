
package com.puredrop.dairy.dto;

import java.math.BigDecimal;

public class RouteSummaryDto {

    private String routeName;
    private BigDecimal totalLitres;
    private Long deliveryCount;

    public RouteSummaryDto(String routeName,
                           BigDecimal totalLitres,
                           Long deliveryCount) {

        this.routeName = routeName;
        this.totalLitres = totalLitres;
        this.deliveryCount = deliveryCount;
    }

    public String getRouteName() {
        return routeName;
    }

    public BigDecimal getTotalLitres() {
        return totalLitres;
    }

    public Long getDeliveryCount() {
        return deliveryCount;
    }
}
