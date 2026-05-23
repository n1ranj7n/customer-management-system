package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.CustomerContactInformation;
import com.mit.cms.detailed.repository.CustomerContactInformationRepository;
import com.mit.cms.detailed.service.CustomerContactInformationService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerContactInformationServiceImpl implements CustomerContactInformationService {

    private final CustomerContactInformationRepository repository;

    @Override
    public PagedResponse<CustomerContactInformation> list(int page, int size, String sortBy, String direction) {
        return PagingUtil.toPaged(repository.findAll(PagingUtil.buildPageable(page, size, sortBy, direction)));
    }

    @Override
    public CustomerContactInformation get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerContactInformation not found with id " + id));
    }

    @Override
    public List<CustomerContactInformation> findByCustomer(Long customerNumber) {
        return repository.findByCustomerNumber(customerNumber);
    }

    @Override
    @Transactional
    public CustomerContactInformation create(CustomerContactInformation e) {
        e.setId(null);
        return repository.save(e);
    }

    @Override
    @Transactional
    public CustomerContactInformation update(Long id, CustomerContactInformation e) {
        CustomerContactInformation existing = get(id);
        existing.setCustomerNumber(e.getCustomerNumber());
        existing.setContactType(e.getContactType());
        existing.setContactValue(e.getContactValue());
        existing.setStartDate(e.getStartDate());
        existing.setEndDate(e.getEndDate());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }
}
