package com.mit.cms.detailed.service;

import com.mit.cms.detailed.dto.CustomerDetailsRequest;
import com.mit.cms.detailed.dto.CustomerDetailsResponse;
import com.mit.cms.dto.PagedResponse;

public interface CustomerDetailsService {
    PagedResponse<CustomerDetailsResponse> list(int page, int size, String sortBy, String direction);
    CustomerDetailsResponse get(Long id);
    CustomerDetailsResponse create(CustomerDetailsRequest req);
    CustomerDetailsResponse update(Long id, CustomerDetailsRequest req);
    void delete(Long id);
}
