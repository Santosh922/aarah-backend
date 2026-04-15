package com.aarah.backend.admin.service.impl;

import com.aarah.backend.admin.dto.AdminCustomerPatchRequest;
import com.aarah.backend.admin.dto.AdminCustomerResponse;
import com.aarah.backend.admin.service.AdminCustomerService;
import com.aarah.backend.common.api.PageResponse;
import com.aarah.backend.exception.ResourceNotFoundException;
import com.aarah.backend.user.entity.User;
import com.aarah.backend.user.enums.UserStatus;
import com.aarah.backend.user.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation for admin customer features.
 */
@Service
public class AdminCustomerServiceImpl implements AdminCustomerService {

    private final UserRepository userRepository;

    public AdminCustomerServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResponse<AdminCustomerResponse> getCustomers(String search, int page, int pageSize) {
        var p = userRepository.findCustomers(search, PageRequest.of(page, pageSize))
                .map(this::toResponse);
        return PageResponse.from(p);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public AdminCustomerResponse patchCustomer(AdminCustomerPatchRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        String[] parts = request.getName().trim().split("\\s+", 2);
        user.setFirstName(parts[0]);
        user.setLastName(parts.length > 1 ? parts[1] : "");
        user.setEmail(request.getEmail().trim().toLowerCase());
        return toResponse(userRepository.save(user));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        user.setStatus(UserStatus.BLOCKED);
        userRepository.save(user);
    }

    private AdminCustomerResponse toResponse(User u) {
        String name = (u.getFirstName() + " " + u.getLastName()).trim();
        return new AdminCustomerResponse(
                u.getId(),
                name,
                u.getEmail(),
                u.getPhoneNumber(),
                u.getCreatedAt()
        );
    }
}
