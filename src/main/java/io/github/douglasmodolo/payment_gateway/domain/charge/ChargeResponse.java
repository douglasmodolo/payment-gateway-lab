package io.github.douglasmodolo.payment_gateway.domain.charge;

import java.util.UUID;

public record ChargeResponse(UUID id, Long amountInCents, ChargeStatus status, String customerName, String description) {
    public ChargeResponse(Charge charge) {
        this(charge.getId(), charge.getAmountInCents(), charge.getStatus(), charge.getCustomerName(), charge.getDescription());
    }
}
