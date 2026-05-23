package com.mit.cms.detailed.repository;

import com.mit.cms.detailed.entity.CustomerName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerNameRepository extends JpaRepository<CustomerName, Long> {
    List<CustomerName> findByCustomerNumber(Long customerNumber);
}
