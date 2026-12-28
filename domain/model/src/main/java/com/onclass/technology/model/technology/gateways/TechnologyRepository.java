package com.onclass.technology.model.technology.gateways;

import com.onclass.technology.model.technology.Technology;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TechnologyRepository {

    Mono<Boolean> existsByName(String name);

    Mono<Technology> save(Technology technology);

    Flux<Technology> findByIds(List<Long> ids);
}
