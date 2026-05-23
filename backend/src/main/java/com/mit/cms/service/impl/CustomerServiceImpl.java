package com.mit.cms.service.impl;

import com.mit.cms.dto.CustomerRequest;
import com.mit.cms.dto.PagedResponse;
import com.mit.cms.entity.Customer;
import com.mit.cms.exception.DuplicateResourceException;
import com.mit.cms.exception.ResourceNotFoundException;
import com.mit.cms.repository.CustomerRepository;
import com.mit.cms.service.CustomerService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;

    private static final String[] CUSTOMER_TYPES = {"INDIVIDUAL", "CORPORATE"};
    private static final String[] STATUSES = {"ACTIVE", "INACTIVE"};
    private static final String[] LANGUAGES = {"English", "Spanish", "French", "German", "Mandarin", "Hindi", "Arabic", "Portuguese", "Japanese", "Russian"};

    @Override
    public PagedResponse<Customer> list(int page, int size, String sortBy, String direction,
                                        String name, String country, String status, String customerType) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        if (size > 200) size = 200;
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String safeSort = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, safeSort));

        Specification<Customer> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(cb.equal(root.get("country"), country));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (customerType != null && !customerType.isBlank()) {
                predicates.add(cb.equal(root.get("customerType"), customerType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Customer> result = repository.findAll(spec, pageable);
        return new PagedResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements(),
                result.getSize()
        );
    }

    @Override
    public Customer get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    @Override
    @Transactional
    public Customer create(CustomerRequest req) {
        if (repository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + req.getEmail());
        }
        Customer c = Customer.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .dob(req.getDob())
                .country(req.getCountry())
                .customerType(req.getCustomerType())
                .preferredLanguage(req.getPreferredLanguage())
                .status(req.getStatus() == null || req.getStatus().isBlank() ? "ACTIVE" : req.getStatus())
                .build();
        return repository.save(c);
    }

    @Override
    @Transactional
    public Customer update(Long id, CustomerRequest req) {
        Customer existing = get(id);
        if (!existing.getEmail().equalsIgnoreCase(req.getEmail()) && repository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + req.getEmail());
        }
        existing.setName(req.getName());
        existing.setEmail(req.getEmail());
        existing.setPhone(req.getPhone());
        existing.setDob(req.getDob());
        existing.setCountry(req.getCountry());
        existing.setCustomerType(req.getCustomerType());
        existing.setPreferredLanguage(req.getPreferredLanguage());
        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            existing.setStatus(req.getStatus());
        }
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer c = get(id);
        repository.delete(c);
    }

    @Override
    @Transactional
    public int generate(int count) {
        if (count <= 0) count = 500;
        if (count > 2000) count = 2000;

        Faker faker = new Faker(new Locale("en"));
        Random rnd = new Random();

        List<Customer> batch = new ArrayList<>(count);
        int saved = 0;
        final int BATCH_SIZE = 100;

        for (int i = 0; i < count; i++) {
            String first = faker.name().firstName();
            String last = faker.name().lastName();
            String name = (first + " " + last);
            if (name.length() > 60) name = name.substring(0, 60);

            // Build unique-ish email to avoid collisions
            String email = (first + "." + last + "." + System.nanoTime() + rnd.nextInt(100000) + "@" + faker.internet().domainName())
                    .toLowerCase()
                    .replaceAll("[^a-z0-9._@-]", "");

            String phone = faker.phoneNumber().cellPhone();
            if (phone != null && phone.length() > 30) phone = phone.substring(0, 30);

            Date birthDate = faker.date().birthday(18, 80);
            LocalDate dob = birthDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            String country = faker.country().name();
            if (country != null && country.length() > 60) country = country.substring(0, 60);

            String customerType = CUSTOMER_TYPES[rnd.nextInt(CUSTOMER_TYPES.length)];
            String language = LANGUAGES[rnd.nextInt(LANGUAGES.length)];
            String status = STATUSES[rnd.nextInt(STATUSES.length)];

            Customer c = Customer.builder()
                    .name(name)
                    .email(email)
                    .phone(phone)
                    .dob(dob)
                    .country(country)
                    .customerType(customerType)
                    .preferredLanguage(language)
                    .status(status)
                    .build();
            batch.add(c);

            if (batch.size() >= BATCH_SIZE) {
                repository.saveAll(batch);
                saved += batch.size();
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            repository.saveAll(batch);
            saved += batch.size();
        }
        return saved;
    }
}
