package com.aarah.backend.admin.service;

import com.aarah.backend.admin.dto.AdminCustomerPatchRequest;
import com.aarah.backend.admin.dto.AdminCustomerResponse;
import com.aarah.backend.common.api.PageResponse;

/**
 * Admin customer operations.
 */
public interface AdminCustomerService {

    /**
     * Customer listing with pagination and search.
     *
     * @param search optional text
     * @param page page number
     * @param pageSize size
     * @return customers page
     */
    PageResponse<AdminCustomerResponse> getCustomers(String search, int page, int pageSize);

    /**
     * Updates basic customer data.
     *
     * @param request patch payload
     * @return updated customer
     */
    AdminCustomerResponse patchCustomer(AdminCustomerPatchRequest request);

    /**
     * Soft deletes a customer by deactivating the account.
     *
     * @param id user id
     */
    void deleteCustomer(Long id);
}
