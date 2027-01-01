package io.github.douglasmodolo.payment_gateway.domain.charge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChargeRepository extends JpaRepository<Charge, UUID> {
}
