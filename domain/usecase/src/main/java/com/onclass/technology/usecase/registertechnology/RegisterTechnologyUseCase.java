package com.onclass.technology.usecase.registertechnology;

import com.onclass.technology.model.technology.Technology;
import com.onclass.technology.model.technology.exception.TechnologyAlreadyExistsException;
import com.onclass.technology.model.technology.gateways.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class RegisterTechnologyUseCase {

    private final TechnologyRepository technologyRepository;

    public Mono<Technology> register(String name, String description) {
        return Mono.fromSupplier(() -> Technology.create(name, description))
                .flatMap(this::ensureNameIsAvailable)
                .flatMap(technologyRepository::save);
    }

    private Mono<Technology> ensureNameIsAvailable(Technology technology) {
        return technologyRepository.existsByName(technology.name())
                .flatMap(exists -> Boolean.TRUE.equals(exists)
                        ? Mono.error(new TechnologyAlreadyExistsException(technology.name()))
                        : Mono.just(technology));
    }
}
