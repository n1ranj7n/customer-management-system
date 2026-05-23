package com.mit.cms.detailed.repository;

import com.mit.cms.detailed.entity.CustomerContactInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerContactInformationRepository extends JpaRepository<CustomerContactInformation, Long> {
    List<CustomerContactInformation> findByCustomerNumber(Long customerNumber);
}
