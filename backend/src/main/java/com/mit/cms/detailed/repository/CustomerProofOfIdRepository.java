package com.mit.cms.detailed.repository;

import com.mit.cms.detailed.entity.CustomerProofOfId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerProofOfIdRepository extends JpaRepository<CustomerProofOfId, Long> {
    List<CustomerProofOfId> findByCustomerNumber(Long customerNumber);
}
