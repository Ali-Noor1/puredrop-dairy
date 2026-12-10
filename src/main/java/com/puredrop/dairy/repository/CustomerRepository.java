
package com.puredrop.dairy.repository;

import com.puredrop.dairy.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
