package com.ra.base_spring_boot.controller.paymentProvider;


import com.ra.base_spring_boot.dto.request.paymentProvider.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.paymentProvider.PaymentProviderResponseDTO;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.services.PaymentProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment-providers")
@RequiredArgsConstructor
public class PaymentProviderController {

    private final PaymentProviderService paymentProviderService;


    @GetMapping
    public ApiResponse<PaginationResponse<PaymentProviderResponseDTO>> listProviders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PaymentProviderStatus status
    ) {
        return paymentProviderService.listPaymentProviders(page, size, sort, keyword, status);
    }

    @PostMapping
    public ApiResponse<PaymentProviderResponseDTO> createProvider(
            @RequestBody PaymentProviderRequestDTO dto
    ) {
        return paymentProviderService.create(dto);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProvider(@PathVariable Integer id) {
        return paymentProviderService.delete(id);
    }
}
