package com.onclass.technology.usecase.registertechnology;

import com.onclass.technology.model.exception.BusinessException;
import com.onclass.technology.model.technology.Technology;
import com.onclass.technology.model.technology.gateways.TechnologyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterTechnologyUseCaseTest {

    private static final String NAME = "Java";
    private static final String DESCRIPTION = "Lenguaje de programación";

    @Mock
    private TechnologyRepository technologyRepository;

    @InjectMocks
    private RegisterTechnologyUseCase useCase;

    @Test
    @DisplayName("Registra la tecnología sin espacios en los extremos y devuelve el id generado")
    void shouldRegisterNormalizedTechnology() {
        Technology saved = new Technology(1L, NAME, DESCRIPTION);
        when(technologyRepository.existsByName(NAME)).thenReturn(Mono.just(false));
        when(technologyRepository.save(new Technology(null, NAME, DESCRIPTION))).thenReturn(Mono.just(saved));

        StepVerifier.create(useCase.register("  Java ", " Lenguaje de programación  "))
                .expectNext(saved)
                .verifyComplete();
    }

    @Test
    @DisplayName("Rechaza un nombre ya registrado y no guarda")
    void shouldRejectRepeatedName() {
        when(technologyRepository.existsByName(NAME)).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.register(NAME, DESCRIPTION))
                .expectErrorSatisfies(error -> assertCode("TECHNOLOGY_ALREADY_EXISTS", error))
                .verify();

        verify(technologyRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Rechaza un nombre ausente o vacío")
    void shouldRejectMissingName(String name) {
        assertRejected(name, DESCRIPTION, "TECHNOLOGY_NAME_REQUIRED");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Rechaza una descripción ausente o vacía")
    void shouldRejectMissingDescription(String description) {
        assertRejected(NAME, description, "TECHNOLOGY_DESCRIPTION_REQUIRED");
    }

    @Test
    @DisplayName("Rechaza un nombre de 51 caracteres")
    void shouldRejectNameOverLimit() {
        assertRejected("a".repeat(51), DESCRIPTION, "TECHNOLOGY_NAME_TOO_LONG");
    }

    @Test
    @DisplayName("Rechaza una descripción de 91 caracteres")
    void shouldRejectDescriptionOverLimit() {
        assertRejected(NAME, "a".repeat(91), "TECHNOLOGY_DESCRIPTION_TOO_LONG");
    }

    @Test
    @DisplayName("Acepta un nombre de 50 caracteres y una descripción de 90")
    void shouldAcceptValuesAtLimit() {
        Technology technology = new Technology(null, "a".repeat(50), "b".repeat(90));
        when(technologyRepository.existsByName(technology.name())).thenReturn(Mono.just(false));
        when(technologyRepository.save(technology)).thenReturn(Mono.just(technology));

        StepVerifier.create(useCase.register(technology.name(), technology.description()))
                .expectNext(technology)
                .verifyComplete();
    }

    private void assertRejected(String name, String description, String expectedCode) {
        StepVerifier.create(useCase.register(name, description))
                .expectErrorSatisfies(error -> assertCode(expectedCode, error))
                .verify();

        verifyNoInteractions(technologyRepository);
    }

    private static void assertCode(String expectedCode, Throwable error) {
        BusinessException exception = assertInstanceOf(BusinessException.class, error);
        assertEquals(expectedCode, exception.getCode());
    }
}
