package com.aarah.backend.storefront.controller;

import com.aarah.backend.discount.dto.DiscountResponse;
import com.aarah.backend.discount.dto.DiscountValidateRequest;
import com.aarah.backend.discount.dto.DiscountValidateResponse;
import com.aarah.backend.discount.service.DiscountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public coupon listing and validation.
 */
@RestController
@RequestMapping("/api/storefront/discounts")
public class StorefrontDiscountController {

    private final DiscountService discountService;

    public StorefrontDiscountController(DiscountService discountService) {
        this.discountService = discountService;
    }

    @GetMapping
    public List<DiscountResponse> listActive() {
        return discountService.listActiveStorefront();
    }

    @PostMapping("/validate")
    public DiscountValidateResponse validate(@Valid @RequestBody DiscountValidateRequest request) {
        return discountService.validate(request);
    }
}
