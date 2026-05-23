package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.CustomerClassification;
import com.mit.cms.detailed.repository.CustomerClassificationRepository;
import com.mit.cms.detailed.service.CustomerClassificationService;
import com.mit.cms.detailed.service.PagingUtil;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerClassificationServiceImpl implements CustomerClassificationService {

    private final CustomerClassificationRepository repository;

    @Override
    public PagedResponse<CustomerClassification> list(int page, int size, String sortBy, String direction) {
        String safeSort = (sortBy == null || sortBy.isBlank() || "id".equalsIgnoreCase(sortBy)) ? "classificationId" : sortBy;
        return PagingUtil.toPaged(repository.findAll(PagingUtil.buildPageable(page, size, safeSort, direction)));
    }

    @Override
    public CustomerClassification get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomerClassification not found with id " + id));
    }

    @Override
    @Transactional
    public CustomerClassification create(CustomerClassification e) {
        e.setClassificationId(null);
        return repository.save(e);
    }

    @Override
    @Transactional
    public CustomerClassification update(Long id, CustomerClassification e) {
        CustomerClassification existing = get(id);
        existing.setClassificationType(e.getClassificationType());
        existing.setClassificationValue(e.getClassificationValue());
        existing.setEffectiveDate(e.getEffectiveDate());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }
}
