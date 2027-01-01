package io.github.douglasmodolo.payment_gateway.domain.charge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ChargeRequest(
        @NotNull @Positive
        Long amountInCents,
        @NotBlank @Size (max = 120)
        String customerName,
        @NotBlank @Size(max =  255)
        String description) {
}
