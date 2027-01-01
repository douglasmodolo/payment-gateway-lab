package io.github.douglasmodolo.payment_gateway.domain.charge;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
