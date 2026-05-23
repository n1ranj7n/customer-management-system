package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerAddress;
import com.mit.cms.dto.PagedResponse;

import java.util.List;

public interface CustomerAddressService {
    PagedResponse<CustomerAddress> list(int page, int size, String sortBy, String direction);
    CustomerAddress get(Long id);
    List<CustomerAddress> findByCustomer(Long customerNumber);
    CustomerAddress create(CustomerAddress e);
    CustomerAddress update(Long id, CustomerAddress e);
    void delete(Long id);
}
