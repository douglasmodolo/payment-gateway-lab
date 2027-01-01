package io.github.douglasmodolo.payment_gateway.domain.charge;

import io.github.douglasmodolo.payment_gateway.exceptions.ChargeNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ChargeService {
    private final ChargeRepository repository;

    public ChargeService(ChargeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ChargeResponse create(ChargeRequest request) {
        var charge = new Charge(request);
        repository.save(charge);

        return new ChargeResponse(charge);
    }

    @Transactional(readOnly = true)
    public ChargeResponse getById(UUID id) {
        var charge = repository.findById(id)
                .orElseThrow(() -> new ChargeNotFoundException(id));

        return new ChargeResponse(charge);
    }
}
