package io.github.douglasmodolo.payment_gateway.domain.charge;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Table(name = "charges")
@Entity(name = "charge")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Charge {
    @Id
    private UUID id;
    private Long amountInCents;
    @Enumerated(EnumType.STRING)
    private ChargeStatus status;
    private String customerName;
    private String description;
    private Instant createdAt;

    public Charge(ChargeRequest request) {
        this.id = UUID.randomUUID();
        this.amountInCents = request.amountInCents();
        this.status = ChargeStatus.PENDING;
        this.customerName = request.customerName();
        this.description = request.description();
        this.createdAt = Instant.now();
    }
}
