package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerClassification;
import com.mit.cms.dto.PagedResponse;

public interface CustomerClassificationService {
    PagedResponse<CustomerClassification> list(int page, int size, String sortBy, String direction);
    CustomerClassification get(Long id);
    CustomerClassification create(CustomerClassification e);
    CustomerClassification update(Long id, CustomerClassification e);
    void delete(Long id);
}
