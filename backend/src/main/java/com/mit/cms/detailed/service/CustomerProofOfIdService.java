package com.mit.cms.detailed.service;

import com.mit.cms.detailed.entity.CustomerProofOfId;
import com.mit.cms.dto.PagedResponse;

import java.util.List;

public interface CustomerProofOfIdService {
    PagedResponse<CustomerProofOfId> list(int page, int size, String sortBy, String direction);
    CustomerProofOfId get(Long id);
    List<CustomerProofOfId> findByCustomer(Long customerNumber);
    CustomerProofOfId create(CustomerProofOfId e);
    CustomerProofOfId update(Long id, CustomerProofOfId e);
    void delete(Long id);
}
