package com.aarah.backend.admin.controller;

import com.aarah.backend.admin.dto.AdminCustomerPatchRequest;
import com.aarah.backend.admin.dto.AdminCustomerResponse;
import com.aarah.backend.admin.service.AdminCustomerService;
import com.aarah.backend.common.api.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Admin customer management endpoints.
 */
@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    public AdminCustomerController(AdminCustomerService adminCustomerService) {
        this.adminCustomerService = adminCustomerService;
    }

    /**
     * Returns paginated customers with optional search.
     *
     * @param search optional search term
     * @param page page number
     * @param pageSize page size
     * @return customers page
     */
    @GetMapping
    public PageResponse<AdminCustomerResponse> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return adminCustomerService.getCustomers(search, page, pageSize);
    }

    /**
     * Updates customer name and email.
     *
     * @param request patch payload
     * @return updated customer
     */
    @PatchMapping
    public AdminCustomerResponse patch(@Valid @RequestBody AdminCustomerPatchRequest request) {
        return adminCustomerService.patchCustomer(request);
    }

    /**
     * Soft deletes a customer.
     *
     * @param id customer id
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        adminCustomerService.deleteCustomer(id);
    }
}
