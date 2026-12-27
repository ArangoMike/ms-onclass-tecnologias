package com.onclass.technology.r2dbc;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TechnologyR2dbcRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {

    @Query("SELECT EXISTS (SELECT 1 FROM technologies WHERE lower(name) = lower(:name))")
    Mono<Boolean> existsByNameIgnoringCase(@Param("name") String name);
}