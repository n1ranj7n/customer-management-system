package com.mit.cms.detailed.service;

public interface DetailedCustomerGeneratorService {
    /**
     * Generate {@code count} coherent customers across all detailed tables
     * (details + name + address + proofOfId + contact + identification).
     *
     * <p>Each customer is generated in its own transaction; if one customer
     * fails, the failure is logged and that customer is skipped — the run
     * does not abort. The returned number is the count of customers that
     * were saved successfully.</p>
     *
     * @param count requested count (default 500, capped at 2000)
     * @return number of customers actually created
     */
    int generate(int count);
}
