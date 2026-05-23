package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.CustomerAddress;
import com.mit.cms.detailed.repository.CustomerAddressRepository;
import com.mit.cms.detailed.service.CustomerAddressService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerAddressServiceImpl implements CustomerAddressService {

    private final CustomerAddressRepository repository;

    @Override
    public PagedResponse<CustomerAddress> list(int page, int size, String sortBy, String direction) {
        return PagingUtil.toPaged(repository.findAll(PagingUtil.buildPageable(page, size, sortBy, direction)));
    }

    @Override
    public CustomerAddress get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerAddress not found with id " + id));
    }

    @Override
    public List<CustomerAddress> findByCustomer(Long customerNumber) {
        return repository.findByCustomerNumber(customerNumber);
    }

    @Override
    @Transactional
    public CustomerAddress create(CustomerAddress e) {
        e.setId(null);
        return repository.save(e);
    }

    @Override
    @Transactional
    public CustomerAddress update(Long id, CustomerAddress e) {
        CustomerAddress existing = get(id);
        existing.setCustomerNumber(e.getCustomerNumber());
        existing.setAddressComponentType(e.getAddressComponentType());
        existing.setAddressValue(e.getAddressValue());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }
}
