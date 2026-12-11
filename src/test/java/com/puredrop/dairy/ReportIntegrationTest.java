
package com.puredrop.dairy;

import com.puredrop.dairy.dto.RouteSummaryDto;
import com.puredrop.dairy.entity.Delivery;
import com.puredrop.dairy.repository.CustomerRepository;
import com.puredrop.dairy.repository.DeliveryRepository;
import com.puredrop.dairy.repository.RouteRepository;
import com.puredrop.dairy.service.ReportService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ReportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private ReportService reportService;

    // Test 1: Application startup
    @Test
    void contextLoads() {
        assertThat(reportService).isNotNull();
    }

    // Test 2: Verify delivery count
    @Test
    void shouldContainExactly10000Deliveries() {
        assertThat(deliveryRepository.count())
                .isEqualTo(10000L);
    }

    // Test 3: Verify routes and customers
    @Test
    void shouldContainFiveRoutesAnd500Customers() {

        assertThat(routeRepository.count())
                .isEqualTo(5L);

        assertThat(customerRepository.count())
                .isEqualTo(500L);
    }

    // Test 4: Verify REST endpoint
    @Test
    void shouldReturnRouteSummary() throws Exception {

        mockMvc.perform(get("/api/reports/route-summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        "application/json"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].routeName")
                        .value("Route A"))
                .andExpect(jsonPath("$[0].totalLitres")
                        .isNumber())
                .andExpect(jsonPath("$[0].deliveryCount")
                        .value(2000));
    }

    // Test 5: Verify reporting accuracy
    @Test
    void shouldReturnAccurateRouteTotals() {

        List<RouteSummaryDto> summaries =
                reportService.getRouteSummary();

        List<Delivery> deliveries =
                deliveryRepository.findAll();

        assertThat(summaries).hasSize(5);

        long totalDeliveries = summaries.stream()
                .mapToLong(RouteSummaryDto::getDeliveryCount)
                .sum();

        BigDecimal reportedLitres = summaries.stream()
                .map(RouteSummaryDto::getTotalLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal actualLitres = deliveries.stream()
                .map(Delivery::getLitres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(totalDeliveries)
                .isEqualTo(10000L);

        assertThat(reportedLitres)
                .isEqualByComparingTo(actualLitres);

        assertThat(summaries)
                .allSatisfy(summary ->
                        assertThat(summary.getDeliveryCount())
                                .isEqualTo(2000L));
    }

    // Test 6: Verify planted weekly pattern
    @Test
    void shouldDeliverMoreMilkOnWeekends() {

        List<Delivery> deliveries =
                deliveryRepository.findAll();

        double weekdayAverage = deliveries.stream()
                .filter(delivery -> !isWeekend(delivery))
                .mapToDouble(delivery ->
                        delivery.getLitres().doubleValue())
                .average()
                .orElseThrow();

        double weekendAverage = deliveries.stream()
                .filter(this::isWeekend)
                .mapToDouble(delivery ->
                        delivery.getLitres().doubleValue())
                .average()
                .orElseThrow();

        assertThat(weekendAverage)
                .isGreaterThan(weekdayAverage);

        assertThat(weekdayAverage)
                .isBetween(1.50, 2.50);

        assertThat(weekendAverage)
                .isBetween(2.50, 3.50);
    }

    private boolean isWeekend(Delivery delivery) {

        DayOfWeek day = delivery.getDeliveryDate()
                .getDayOfWeek();

        return day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY;
    }
}
