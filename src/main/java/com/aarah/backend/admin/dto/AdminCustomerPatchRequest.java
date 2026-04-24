package com.aarah.backend.admin.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

/**
 * Patch customer fields (supports identity updates and status-only bulk actions).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminCustomerPatchRequest {

    @NotNull
    private Long id;

    private String name;
    private String email;
    private String status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Display status from the admin UI: Active, Blocked, Pending.
     */
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
