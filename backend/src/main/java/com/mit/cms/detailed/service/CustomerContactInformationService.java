package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerContactInformation;
import com.mit.cms.dto.PagedResponse;

import java.util.List;

public interface CustomerContactInformationService {
    PagedResponse<CustomerContactInformation> list(int page, int size, String sortBy, String direction);
    CustomerContactInformation get(Long id);
    List<CustomerContactInformation> findByCustomer(Long customerNumber);
    CustomerContactInformation create(CustomerContactInformation e);
    CustomerContactInformation update(Long id, CustomerContactInformation e);
    void delete(Long id);
}
