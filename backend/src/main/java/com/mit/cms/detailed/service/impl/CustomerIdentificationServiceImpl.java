package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.CustomerIdentification;
import com.mit.cms.detailed.repository.CustomerIdentificationRepository;
import com.mit.cms.detailed.service.CustomerIdentificationService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerIdentificationServiceImpl implements CustomerIdentificationService {

    private final CustomerIdentificationRepository repository;

    @Override
    public PagedResponse<CustomerIdentification> list(int page, int size, String sortBy, String direction) {
        return PagingUtil.toPaged(repository.findAll(PagingUtil.buildPageable(page, size, sortBy, direction)));
    }

    @Override
    public CustomerIdentification get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerIdentification not found with id " + id));
    }

    @Override
    public List<CustomerIdentification> findByCustomer(Long customerNumber) {
        return repository.findByCustomerNumber(customerNumber);
    }

    @Override
    @Transactional
    public CustomerIdentification create(CustomerIdentification e) {
        e.setId(null);
        return repository.save(e);
    }

    @Override
    @Transactional
    public CustomerIdentification update(Long id, CustomerIdentification e) {
        CustomerIdentification existing = get(id);
        existing.setCustomerNumber(e.getCustomerNumber());
        existing.setIdentificationType(e.getIdentificationType());
        existing.setIdentificationItem(e.getIdentificationItem());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }
}
