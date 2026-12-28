package com.onclass.technology.usecase.findtechnologiesbyids;

import com.onclass.technology.model.technology.Technology;
import com.onclass.technology.model.technology.gateways.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

import java.util.List;

@RequiredArgsConstructor
public class FindTechnologiesByIdsUseCase {

    private final TechnologyRepository technologyRepository;

    public Flux<Technology> find(List<Long> ids) {
        return technologyRepository.findByIds(ids);
    }
}