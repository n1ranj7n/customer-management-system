package com.mit.cms.detailed.repository;

import com.mit.cms.detailed.entity.CustomerClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerClassificationRepository extends JpaRepository<CustomerClassification, Long> {
    List<CustomerClassification> findByClassificationType(String classificationType);
}
