package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerIdentification;
import com.mit.cms.dto.PagedResponse;

import java.util.List;

public interface CustomerIdentificationService {
    PagedResponse<CustomerIdentification> list(int page, int size, String sortBy, String direction);
    CustomerIdentification get(Long id);
    List<CustomerIdentification> findByCustomer(Long customerNumber);
    CustomerIdentification create(CustomerIdentification e);
    CustomerIdentification update(Long id, CustomerIdentification e);
    void delete(Long id);
}
