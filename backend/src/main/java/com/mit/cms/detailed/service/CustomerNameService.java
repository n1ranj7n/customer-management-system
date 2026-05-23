package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerName;
import com.mit.cms.dto.PagedResponse;

import java.util.List;

public interface CustomerNameService {
    PagedResponse<CustomerName> list(int page, int size, String sortBy, String direction);
    CustomerName get(Long id);
    List<CustomerName> findByCustomer(Long customerNumber);
    CustomerName create(CustomerName e);
    CustomerName update(Long id, CustomerName e);
    void delete(Long id);
}
