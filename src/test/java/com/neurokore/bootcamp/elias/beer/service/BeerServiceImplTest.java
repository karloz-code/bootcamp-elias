package com.neurokore.bootcamp.elias.beer.service;

import com.neurokore.bootcamp.elias.beer.dtos.BeerDTO;
import com.neurokore.bootcamp.elias.beer.entities.BeerEntity;
import com.neurokore.bootcamp.elias.beer.repository.BeerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Pruebas unitarias de {@link BeerServiceImpl}.
 *
 * <p>Solo cubre {@code save}: {@code update}, {@code delete}, {@code findAll} y {@code findById}
 * están pendientes de implementar y se probarán cuando tengan comportamiento real.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeerServiceImpl")
class BeerServiceImplTest {

    private static final Long ID = 42L;

    @Mock
    private BeerRepository beerRepository;

    @InjectMocks
    private BeerServiceImpl sut;

    @Captor
    private ArgumentCaptor<BeerEntity> entityCaptor;

    private BeerDTO createDto(Long id) {
        BeerDTO dto = new BeerDTO();
        dto.setId(id);
        dto.setBrand("Corona");
        dto.setCompany("Moctezuma");
        dto.setType("Lager");
        dto.setColor("Dorado");
        dto.setMililiters(355);
        dto.setAbv(4.5f);
        dto.setFlavour("Suave");
        dto.setOlor("Cebada");
        dto.setPaisOrigen("México");
        return dto;
    }

    private BeerEntity createEntity(Long id) {
        BeerEntity entity = new BeerEntity();
        entity.setId(id);
        entity.setBrand("Corona");
        entity.setCompany("Moctezuma");
        entity.setType("Lager");
        entity.setColor("Dorado");
        entity.setMililiters(355);
        entity.setAbv(4.5f);
        entity.setFlavour("Suave");
        entity.setOlor("Cebada");
        entity.setPaisDeOrigen("México");
        return entity;
    }

    @Test
    @DisplayName("Debe mapear todos los campos del DTO a la entidad y devolverlos en el DTO guardado")
    void givenValidDto_whenSave_thenMapsAllFieldsBothWays() {
        // 1. GIVEN
        given(beerRepository.save(any(BeerEntity.class))).willReturn(createEntity(ID));

        // 2. WHEN
        BeerDTO result = sut.save(createDto(7L));

        // 3. THEN
        then(beerRepository).should().save(entityCaptor.capture());
        assertThat(entityCaptor.getValue()).usingRecursiveComparison().isEqualTo(createEntity(7L));
        assertThat(result).isEqualTo(createDto(ID));
    }

    @Test
    @DisplayName("Debe propagar la excepción cuando el repositorio falla al guardar")
    void givenRepositoryFails_whenSave_thenPropagatesException() {
        // 1. GIVEN
        given(beerRepository.save(any(BeerEntity.class))).willThrow(new IllegalStateException("db"));
        BeerDTO dto = createDto(null);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.save(dto))
                .isInstanceOf(IllegalStateException.class).hasMessage("db");
    }
}
