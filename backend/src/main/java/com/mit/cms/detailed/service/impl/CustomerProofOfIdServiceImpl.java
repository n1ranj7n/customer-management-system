package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.CustomerProofOfId;
import com.mit.cms.detailed.repository.CustomerProofOfIdRepository;
import com.mit.cms.detailed.service.CustomerProofOfIdService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerProofOfIdServiceImpl implements CustomerProofOfIdService {

    private final CustomerProofOfIdRepository repository;

    @Override
    public PagedResponse<CustomerProofOfId> list(int page, int size, String sortBy, String direction) {
        return PagingUtil.toPaged(repository.findAll(PagingUtil.buildPageable(page, size, sortBy, direction)));
    }

    @Override
    public CustomerProofOfId get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerProofOfId not found with id " + id));
    }

    @Override
    public List<CustomerProofOfId> findByCustomer(Long customerNumber) {
        return repository.findByCustomerNumber(customerNumber);
    }

    @Override
    @Transactional
    public CustomerProofOfId create(CustomerProofOfId e) {
        e.setId(null);
        return repository.save(e);
    }

    @Override
    @Transactional
    public CustomerProofOfId update(Long id, CustomerProofOfId e) {
        CustomerProofOfId existing = get(id);
        existing.setCustomerNumber(e.getCustomerNumber());
        existing.setProofType(e.getProofType());
        existing.setProofValue(e.getProofValue());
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
