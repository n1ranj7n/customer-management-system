package com.mit.cms.detailed.repository;

import com.mit.cms.detailed.entity.CustomerIdentification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerIdentificationRepository extends JpaRepository<CustomerIdentification, Long> {
    List<CustomerIdentification> findByCustomerNumber(Long customerNumber);
}
