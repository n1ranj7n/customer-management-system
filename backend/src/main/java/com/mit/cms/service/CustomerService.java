package com.mit.cms.service;

import com.mit.cms.dto.CustomerRequest;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.entity.Customer;

public interface CustomerService {

    PagedResponse<Customer> list(int page, int size, String sortBy, String direction,
                                 String name, String country, String status, String customerType);

    Customer get(Long id);

    Customer create(CustomerRequest req);

    Customer update(Long id, CustomerRequest req);

    void delete(Long id);

    int generate(int count);
}
