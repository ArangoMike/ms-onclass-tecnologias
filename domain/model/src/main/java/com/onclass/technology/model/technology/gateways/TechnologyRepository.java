package com.onclass.technology.model.technology.gateways;

import com.onclass.technology.model.technology.Technology;
import reactor.core.publisher.Mono;

public interface TechnologyRepository {

    Mono<Boolean> existsByName(String name);

    Mono<Technology> save(Technology technology);
}