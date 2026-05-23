package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.dto.CustomerDetailsRequest;
import com.mit.cms.detailed.dto.CustomerDetailsResponse;
import com.mit.cms.detailed.entity.CustomerDetails;
import com.mit.cms.detailed.repository.CustomerDetailsRepository;
import com.mit.cms.detailed.service.CustomerDetailsService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerDetailsServiceImpl implements CustomerDetailsService {

    private final CustomerDetailsRepository repository;

    @Override
    public PagedResponse<CustomerDetailsResponse> list(int page, int size, String sortBy, String direction) {
        String safeSort = (sortBy == null || sortBy.isBlank() || "id".equalsIgnoreCase(sortBy)) ? "customerNumber" : sortBy;
        Page<CustomerDetails> p = repository.findAll(PagingUtil.buildPageable(page, size, safeSort, direction));
        return PagingUtil.toPaged(p.map(CustomerDetailsResponse::from));
    }

    @Override
    public CustomerDetailsResponse get(Long id) {
        return CustomerDetailsResponse.from(findEntity(id));
    }

    @Override
    @Transactional
    public CustomerDetailsResponse create(CustomerDetailsRequest req) {
        CustomerDetails e = CustomerDetails.builder()
                .customerType(req.getCustomerType())
                .fullName(req.getFullName())
                .gender(req.getGender())
                .dob(req.getDob())
                .status(req.getStatus() == null || req.getStatus().isBlank() ? "ACTIVE" : req.getStatus())
                .email(req.getEmail())
                .mobileNumber(req.getMobileNumber())
                .countryOfOrigin(req.getCountryOfOrigin())
                .preferredLanguage(req.getPreferredLanguage())
                .build();
        return CustomerDetailsResponse.from(repository.save(e));
    }

    @Override
    @Transactional
    public CustomerDetailsResponse update(Long id, CustomerDetailsRequest req) {
        CustomerDetails e = findEntity(id);
        e.setCustomerType(req.getCustomerType());
        e.setFullName(req.getFullName());
        e.setGender(req.getGender());
        e.setDob(req.getDob());
        if (req.getStatus() != null && !req.getStatus().isBlank()) e.setStatus(req.getStatus());
        e.setEmail(req.getEmail());
        e.setMobileNumber(req.getMobileNumber());
        e.setCountryOfOrigin(req.getCountryOfOrigin());
        e.setPreferredLanguage(req.getPreferredLanguage());
        return CustomerDetailsResponse.from(repository.save(e));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private CustomerDetails findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerDetails not found with customerNumber " + id));
    }
}
