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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Pruebas unitarias de {@link BeerServiceImpl}.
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
        return entity;
    }

    @Test
    @DisplayName("Debe guardar la entidad con el id del DTO y devolver un DTO con el id guardado")
    void givenValidDto_whenSave_thenSavesEntityAndReturnsDtoWithId() {
        // 1. GIVEN
        given(beerRepository.save(any(BeerEntity.class))).willReturn(createEntity(ID));

        // 2. WHEN
        BeerDTO result = sut.save(createDto(7L));

        // 3. THEN
        then(beerRepository).should().save(entityCaptor.capture());
        assertThat(entityCaptor.getValue().getId()).isEqualTo(7L);
        assertThat(result.getId()).isEqualTo(ID);
    }

    @Test
    @DisplayName("Debe devolver solo el id: el resto de campos no se mapean todavía")
    void givenValidDto_whenSave_thenOnlyIdIsMapped() {
        // 1. GIVEN
        given(beerRepository.save(any(BeerEntity.class))).willReturn(createEntity(ID));

        // 2. WHEN
        BeerDTO result = sut.save(createDto(null));

        // 3. THEN
        then(beerRepository).should().save(entityCaptor.capture());
        assertThat(entityCaptor.getValue().getBrand()).isNull();
        assertThat(result.getBrand()).isNull();
        assertThat(result.getMililiters()).isZero();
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

    @Test
    @DisplayName("update aún no implementado: debe devolver null sin tocar el repositorio")
    void givenDto_whenUpdate_thenReturnsNull() {
        // 2. WHEN
        BeerDTO result = sut.update(createDto(ID));

        // 3. THEN
        assertThat(result).isNull();
        verifyNoInteractions(beerRepository);
    }

    @Test
    @DisplayName("delete aún no implementado: debe devolver null sin tocar el repositorio")
    void givenDto_whenDelete_thenReturnsNull() {
        // 2. WHEN
        BeerDTO result = sut.delete(createDto(ID));

        // 3. THEN
        assertThat(result).isNull();
        verifyNoInteractions(beerRepository);
    }

    @Test
    @DisplayName("findAll aún no implementado: debe devolver lista vacía")
    void whenFindAll_thenReturnsEmptyList() {
        // 2. WHEN
        List<BeerDTO> result = sut.findAll();

        // 3. THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(beerRepository);
    }

    @Test
    @DisplayName("findById aún no implementado: debe devolver null")
    void givenId_whenFindById_thenReturnsNull() {
        // 2. WHEN
        BeerDTO result = sut.findById(ID);

        // 3. THEN
        assertThat(result).isNull();
        verifyNoInteractions(beerRepository);
    }
}
