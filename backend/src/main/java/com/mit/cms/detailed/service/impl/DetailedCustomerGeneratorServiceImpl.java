package com.mit.cms.detailed.service.impl;

import com.mit.cms.detailed.entity.*;
import com.mit.cms.detailed.repository.*;
import com.mit.cms.detailed.service.DetailedCustomerGeneratorService;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Coherent bulk-generator for the detailed customer model.
 *
 * <p>For each generated customer, this builds an internally-consistent
 * fan-out across all seven tables — gender drives the first name, the
 * name fragments compose the {@code fullName} on {@link CustomerDetails},
 * the address country always equals {@code countryOfOrigin}, ~25% of
 * contact rows are deliberately expired, and proof-of-id end dates mix
 * past and future so downstream reports have both buckets to plot.</p>
 */
@Service
@Slf4j
public class DetailedCustomerGeneratorServiceImpl implements DetailedCustomerGeneratorService {

    private final CustomerDetailsRepository detailsRepo;
    private final CustomerNameRepository nameRepo;
    private final CustomerAddressRepository addressRepo;
    private final CustomerProofOfIdRepository proofRepo;
    private final CustomerContactInformationRepository contactRepo;
    private final CustomerIdentificationRepository idRepo;
    private final TransactionTemplate txTemplate;

    // Fixed pool so country-grouping reports aren't all unique values.
    private static final String[] COUNTRIES = {
            "India", "United States", "United Kingdom", "United Arab Emirates",
            "Singapore", "Germany", "Japan", "Brazil"
    };

    // Weighted language pool — English dominates, then Hindi, then a long tail.
    private static final String[] LANGUAGES = {
            "English", "English", "English", "English",
            "Hindi", "Hindi", "Hindi",
            "Arabic", "Arabic",
            "German",
            "Japanese",
            "Portuguese"
    };

    private static final String[] PROOF_TYPES = {"AADHAR", "PASSPORT", "DRIVING_LICENSE"};

    public DetailedCustomerGeneratorServiceImpl(
            CustomerDetailsRepository detailsRepo,
            CustomerNameRepository nameRepo,
            CustomerAddressRepository addressRepo,
            CustomerProofOfIdRepository proofRepo,
            CustomerContactInformationRepository contactRepo,
            CustomerIdentificationRepository idRepo,
            PlatformTransactionManager txManager) {
        this.detailsRepo = detailsRepo;
        this.nameRepo = nameRepo;
        this.addressRepo = addressRepo;
        this.proofRepo = proofRepo;
        this.contactRepo = contactRepo;
        this.idRepo = idRepo;
        this.txTemplate = new TransactionTemplate(txManager);
    }

    @Override
    public int generate(int count) {
        if (count <= 0) count = 500;
        if (count > 2000) count = 2000;

        Faker faker = new Faker(Locale.ENGLISH);
        Random rnd = new Random();
        int success = 0;
        int failures = 0;

        for (int i = 0; i < count; i++) {
            try {
                txTemplate.executeWithoutResult(status -> generateOne(faker, rnd));
                success++;
            } catch (Exception ex) {
                failures++;
                log.warn("Detailed customer #{} skipped: {}", i, ex.getMessage());
            }
        }

        log.info("Detailed generator finished — created={}, skipped={}", success, failures);
        return success;
    }

    /* ------------------------------------------------------------------ */
    /* Per-customer generation                                            */
    /* ------------------------------------------------------------------ */

    private void generateOne(Faker faker, Random rnd) {
        // 1. Gender — weighted so MALE/FEMALE dominate.
        String gender = pickGender(rnd);

        // 2. Names — match the chosen gender.
        String firstName = firstNameFor(gender, faker);
        boolean hasMiddle = rnd.nextInt(100) < 30;
        String middleName = hasMiddle ? firstNameFor(gender, faker) : null;
        String lastName = faker.name().lastName();

        String fullName = (middleName != null)
                ? firstName + " " + middleName + " " + lastName
                : firstName + " " + lastName;
        if (fullName.length() > 60) fullName = fullName.substring(0, 60);

        // 3. DOB across 18–80 to populate every age bucket.
        Date birthDate = faker.date().birthday(18, 80);
        LocalDate dob = birthDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // 4. Customer type — mostly INDIVIDUAL.
        String customerType = rnd.nextInt(100) < 80 ? "INDIVIDUAL" : "CORPORATE";

        // 5. Status — ~15% INACTIVE.
        String status = rnd.nextInt(100) < 15 ? "INACTIVE" : "ACTIVE";

        // 6. Country from the fixed pool — drives the address.country below.
        String country = COUNTRIES[rnd.nextInt(COUNTRIES.length)];

        // 7. Language — uneven distribution.
        String language = LANGUAGES[rnd.nextInt(LANGUAGES.length)];

        // 8. Email derived from the name.
        String email = (firstName + "." + lastName + "." + rnd.nextInt(100_000) + "@" + faker.internet().domainName())
                .toLowerCase()
                .replaceAll("[^a-z0-9._@-]", "");
        if (email.length() > 120) email = email.substring(0, 120);

        String mobile = faker.phoneNumber().cellPhone();
        if (mobile != null && mobile.length() > 30) mobile = mobile.substring(0, 30);

        // --- Save CustomerDetails first to obtain customerNumber. ----------
        CustomerDetails details = CustomerDetails.builder()
                .customerType(customerType)
                .fullName(fullName)
                .gender(gender)
                .dob(dob)
                .status(status)
                .email(email)
                .mobileNumber(mobile)
                .countryOfOrigin(country)
                .preferredLanguage(language)
                .build();
        details = detailsRepo.save(details);
        Long cn = details.getCustomerNumber();

        // --- CustomerName rows — components must compose the fullName. -----
        List<CustomerName> nameRows = new ArrayList<>(3);
        nameRows.add(nameRow(cn, "FIRST_NAME", firstName));
        if (middleName != null) {
            nameRows.add(nameRow(cn, "MIDDLE_NAME", middleName));
        }
        nameRows.add(nameRow(cn, "LAST_NAME", lastName));
        nameRepo.saveAll(nameRows);

        // --- CustomerAddress — country MUST equal countryOfOrigin. ---------
        String firstLine = faker.address().streetAddress();
        String city = faker.address().city();
        String state = faker.address().state();
        String pincode = faker.address().zipCode();

        List<CustomerAddress> addressRows = new ArrayList<>(5);
        addressRows.add(addressRow(cn, "FIRST_LINE", firstLine));
        addressRows.add(addressRow(cn, "CITY", city));
        // Slight variation between customers — STATE present ~80%.
        if (rnd.nextInt(100) < 80) addressRows.add(addressRow(cn, "STATE", state));
        addressRows.add(addressRow(cn, "COUNTRY", country)); // coherence guarantee
        if (rnd.nextInt(100) < 90) addressRows.add(addressRow(cn, "PINCODE", pincode));
        addressRepo.saveAll(addressRows);

        // --- CustomerProofOfId — 1 or 2 rows, mixed validity. --------------
        int proofCount = 1 + rnd.nextInt(2);
        Set<String> usedProofTypes = new HashSet<>();
        List<CustomerProofOfId> proofRows = new ArrayList<>(proofCount);
        for (int p = 0; p < proofCount; p++) {
            String pt;
            int guard = 0;
            do { pt = PROOF_TYPES[rnd.nextInt(PROOF_TYPES.length)]; guard++; }
            while (usedProofTypes.contains(pt) && guard < 5);
            usedProofTypes.add(pt);

            LocalDate start;
            LocalDate end;
            if ("AADHAR".equals(pt)) {
                start = LocalDate.now().minusYears(rnd.nextInt(15) + 1);
                end = LocalDate.of(9999, 12, 31); // lifetime
            } else {
                start = LocalDate.now().minusYears(rnd.nextInt(8) + 1);
                // ~30% expired
                end = (rnd.nextInt(100) < 30)
                        ? LocalDate.now().minusDays(rnd.nextInt(365 * 2) + 1)
                        : LocalDate.now().plusYears(rnd.nextInt(5) + 1);
            }

            proofRows.add(CustomerProofOfId.builder()
                    .customerNumber(cn)
                    .proofType(pt)
                    .proofValue(proofValueFor(pt, rnd))
                    .startDate(start)
                    .endDate(end)
                    .build());
        }
        proofRepo.saveAll(proofRows);

        // --- CustomerContactInformation — 1..3 rows, 20–30% expired. -------
        int contactCount = 1 + rnd.nextInt(3); // 1, 2, or 3
        List<CustomerContactInformation> contactRows = new ArrayList<>(contactCount);
        for (int c = 0; c < contactCount; c++) {
            boolean isEmail = rnd.nextBoolean();
            String type = isEmail ? "EMAIL" : "PHONE";
            String value = isEmail ? faker.internet().emailAddress() : faker.phoneNumber().cellPhone();
            if (value != null && value.length() > 120) value = value.substring(0, 120);

            LocalDate start = LocalDate.now().minusYears(rnd.nextInt(5) + 1);
            // ~25% expired (within the 20–30% requested band)
            LocalDate end = (rnd.nextInt(100) < 25)
                    ? LocalDate.now().minusDays(rnd.nextInt(365) + 1)
                    : LocalDate.now().plusYears(rnd.nextInt(5) + 1);

            contactRows.add(CustomerContactInformation.builder()
                    .customerNumber(cn)
                    .contactType(type)
                    .contactValue(value)
                    .startDate(start)
                    .endDate(end)
                    .build());
        }
        contactRepo.saveAll(contactRows);

        // --- CustomerIdentification — internal always, external ~60%. ------
        List<CustomerIdentification> idRows = new ArrayList<>(2);
        idRows.add(CustomerIdentification.builder()
                .customerNumber(cn)
                .identificationType("INTERNAL")
                .identificationItem("CUST-" + String.format("%08d", cn))
                .build());
        if (rnd.nextInt(100) < 60) {
            idRows.add(CustomerIdentification.builder()
                    .customerNumber(cn)
                    .identificationType("EXTERNAL")
                    .identificationItem("EXT-" + faker.regexify("[A-Z]{3}") + "-" + faker.regexify("[0-9]{6}"))
                    .build());
        }
        idRepo.saveAll(idRows);
    }

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private String pickGender(Random rnd) {
        int g = rnd.nextInt(100);
        if (g < 47) return "MALE";
        if (g < 94) return "FEMALE";
        return "OTHER";
    }

    private String firstNameFor(String gender, Faker faker) {
        // NOTE: datafaker 2.4.2 ships the male variant as `malefirstName()`
        // (lowercase `f`) while the female one is camelCase `femaleFirstName()`.
        return switch (gender) {
            case "MALE" -> faker.name().malefirstName();
            case "FEMALE" -> faker.name().femaleFirstName();
            default -> faker.name().firstName();
        };
    }

    private CustomerName nameRow(Long cn, String type, String value) {
        if (value != null && value.length() > 80) value = value.substring(0, 80);
        return CustomerName.builder()
                .customerNumber(cn)
                .nameComponentType(type)
                .nameValue(value)
                .build();
    }

    private CustomerAddress addressRow(Long cn, String type, String value) {
        if (value != null && value.length() > 200) value = value.substring(0, 200);
        return CustomerAddress.builder()
                .customerNumber(cn)
                .addressComponentType(type)
                .addressValue(value)
                .build();
    }

    private String proofValueFor(String proofType, Random rnd) {
        return switch (proofType) {
            case "AADHAR" -> String.format("%04d-%04d-%04d",
                    rnd.nextInt(10_000), rnd.nextInt(10_000), rnd.nextInt(10_000));
            case "PASSPORT" -> "P" + String.format("%07d", rnd.nextInt(10_000_000));
            case "DRIVING_LICENSE" -> "DL" + String.format("%010d", rnd.nextInt(1_000_000_000));
            default -> String.valueOf(rnd.nextInt(Integer.MAX_VALUE));
        };
    }
}
