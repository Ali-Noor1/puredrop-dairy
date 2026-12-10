
package com.puredrop.dairy.config;

import com.puredrop.dairy.entity.Customer;
import com.puredrop.dairy.entity.Route;
import com.puredrop.dairy.entity.Delivery;

import com.puredrop.dairy.repository.CustomerRepository;
import com.puredrop.dairy.repository.RouteRepository;
import com.puredrop.dairy.repository.DeliveryRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RouteRepository routeRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;

    public DataSeeder(RouteRepository routeRepository,
                      CustomerRepository customerRepository,
                      DeliveryRepository deliveryRepository) {

        this.routeRepository = routeRepository;
        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Prevent duplicate seeding
        if (deliveryRepository.count() > 0) {
            return;
        }

        // 1. Create five routes
        List<Route> routes = routeRepository.saveAll(
                List.of(
                        new Route("Route A", "Cantt"),
                        new Route("Route B", "Hayatabad"),
                        new Route("Route C", "University Town"),
                        new Route("Route D", "Saddar"),
                        new Route("Route E", "City")
                )
        );

        // 2. Create 500 customers
        List<Customer> customers = new ArrayList<>();

        int customerNumber = 1;

        for (Route route : routes) {

            for (int i = 0; i < 100; i++) {

                Customer customer = new Customer(
                        "Customer " + customerNumber,
                        "House " + (i + 1) + ", " + route.getArea(),
                        route
                );

                customers.add(customer);
                customerNumber++;
            }
        }

        customers = customerRepository.saveAll(customers);

        // 3. Create 10,000 delivery records
        List<Delivery> deliveries = new ArrayList<>();

        Random random = new Random(42);

        LocalDate startDate = LocalDate.of(2026, 11, 16);

        for (int day = 0; day < 20; day++) {

            LocalDate deliveryDate = startDate.plusDays(day);

            DayOfWeek dayOfWeek = deliveryDate.getDayOfWeek();

            boolean weekend =
                    dayOfWeek == DayOfWeek.SATURDAY ||
                            dayOfWeek == DayOfWeek.SUNDAY;

            for (Customer customer : customers) {

                // Weekdays: 1.50 - 2.50 litres
                int hundredths = 150 + random.nextInt(101);

                // Weekends: add one extra litre
                if (weekend) {
                    hundredths += 100;
                }

                BigDecimal litres =
                        BigDecimal.valueOf(hundredths, 2);

                Delivery delivery = new Delivery(
                        deliveryDate,
                        litres,
                        customer,
                        customer.getRoute()
                );

                deliveries.add(delivery);
            }
        }

        deliveryRepository.saveAll(deliveries);

        // 4. Display total records
        System.out.println("=================================");
        System.out.println("PureDrop Dairy Data Seeding Done");
        System.out.println("Routes: " + routeRepository.count());
        System.out.println("Customers: " + customerRepository.count());
        System.out.println("Deliveries: " + deliveryRepository.count());
        System.out.println("=================================");
    }
}
