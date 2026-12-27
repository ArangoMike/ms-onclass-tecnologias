package com.onclass.technology.r2dbc;

import com.onclass.technology.model.technology.Technology;
import com.onclass.technology.model.technology.exception.TechnologyAlreadyExistsException;
import com.onclass.technology.model.technology.gateways.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class TechnologyRepositoryAdapter implements TechnologyRepository {

    private final TechnologyR2dbcRepository repository;

    @Override
    public Mono<Boolean> existsByName(String name) {
        return repository.existsByNameIgnoringCase(name);
    }

    @Override
    public Mono<Technology> save(Technology technology) {
        return repository.save(TechnologyEntity.from(technology))
                .map(TechnologyEntity::toModel)
                .onErrorMap(DuplicateKeyException.class,
                        error -> new TechnologyAlreadyExistsException(technology.name()));
    }
}