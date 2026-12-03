package com.neurokore.bootcamp.elias.beer.controller;

import com.neurokore.bootcamp.elias.beer.dtos.BeerDTO;
import com.neurokore.bootcamp.elias.beer.service.BeerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Pruebas unitarias de {@link BeerController}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeerController")
class BeerControllerTest {

    private static final Long ID = 42L;

    @Mock
    private BeerService beerService;

    @InjectMocks
    private BeerController sut;

    private BeerDTO createDto(Long id) {
        BeerDTO dto = new BeerDTO();
        dto.setId(id);
        dto.setBrand("Corona");
        dto.setCompany("Moctezuma");
        dto.setType("Lager");
        dto.setMililiters(355);
        dto.setAbv(4.5f);
        return dto;
    }

    @Test
    @DisplayName("Debe crear la cerveza delegando en save del servicio")
    void givenValidDto_whenCreateBeer_thenDelegatesToSaveAndReturnsResult() {
        // 1. GIVEN
        BeerDTO entrada = createDto(null);
        BeerDTO guardada = createDto(ID);
        given(beerService.save(entrada)).willReturn(guardada);

        // 2. WHEN
        BeerDTO result = sut.createBeer(entrada);

        // 3. THEN
        assertThat(result).isEqualTo(guardada);
        then(beerService).should().save(entrada);
        verifyNoMoreInteractions(beerService);
    }

    @Test
    @DisplayName("Debe editar la cerveza delegando en update del servicio")
    void givenValidDto_whenEditBeer_thenDelegatesToUpdateAndReturnsResult() {
        // 1. GIVEN
        BeerDTO entrada = createDto(ID);
        BeerDTO actualizada = createDto(ID);
        actualizada.setBrand("Victoria");
        given(beerService.update(entrada)).willReturn(actualizada);

        // 2. WHEN
        BeerDTO result = sut.editBeer(entrada);

        // 3. THEN
        assertThat(result).isEqualTo(actualizada);
        then(beerService).should().update(entrada);
        verifyNoMoreInteractions(beerService);
    }

    @Test
    @DisplayName("Debe propagar la excepción cuando el servicio falla al crear")
    void givenServiceFails_whenCreateBeer_thenPropagatesException() {
        // 1. GIVEN
        BeerDTO entrada = createDto(null);
        given(beerService.save(entrada)).willThrow(new IllegalStateException("error"));

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.createBeer(entrada))
                .isInstanceOf(IllegalStateException.class).hasMessage("error");
    }

    @Test
    @DisplayName("Debe propagar la excepción cuando el servicio falla al editar")
    void givenServiceFails_whenEditBeer_thenPropagatesException() {
        // 1. GIVEN
        BeerDTO entrada = createDto(ID);
        given(beerService.update(entrada)).willThrow(new IllegalStateException("error"));

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.editBeer(entrada))
                .isInstanceOf(IllegalStateException.class).hasMessage("error");
    }
}
