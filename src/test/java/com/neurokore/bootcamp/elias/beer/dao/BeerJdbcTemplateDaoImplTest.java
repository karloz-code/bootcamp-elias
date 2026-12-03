package com.neurokore.bootcamp.elias.beer.dao;

import com.neurokore.bootcamp.elias.beer.entities.Beer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Pruebas unitarias de {@link BeerJdbcTemplateDaoImpl} con {@link JdbcTemplate} simulado.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeerJdbcTemplateDaoImpl")
class BeerJdbcTemplateDaoImplTest {

    private static final Long ID = 42L;
    private static final String SELECT_BY_ID = "SELECT id, brand, company, type, color, mililiters, abv, flavour, olor "
            + "FROM beer WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT id, brand, company, type, color, mililiters, abv, flavour, olor FROM beer";
    private static final String UPDATE = "UPDATE beer SET brand = ?, company = ?, type = ?, color = ?, mililiters = ?, "
            + "abv = ?, flavour = ?, olor = ? WHERE id = ?";

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private BeerJdbcTemplateDaoImpl sut;

    private Beer createBeer(Long id) {
        Beer beer = new Beer();
        beer.setId(id);
        beer.setBrand("Corona");
        beer.setCompany("Moctezuma");
        beer.setType("Lager");
        beer.setColor("Dorado");
        beer.setMililiters(355);
        beer.setAbv(4.5f);
        beer.setFlavour("Suave");
        beer.setOlor("Cebada");
        return beer;
    }

    private void givenRow(Long id) throws SQLException {
        given(resultSet.getLong("id")).willReturn(id);
        given(resultSet.getString("brand")).willReturn("Corona");
        given(resultSet.getString("company")).willReturn("Moctezuma");
        given(resultSet.getString("type")).willReturn("Lager");
        given(resultSet.getString("color")).willReturn("Dorado");
        given(resultSet.getInt("mililiters")).willReturn(355);
        given(resultSet.getFloat("abv")).willReturn(4.5f);
        given(resultSet.getString("flavour")).willReturn("Suave");
        given(resultSet.getString("olor")).willReturn("Cebada");
    }

    @Test
    @DisplayName("Debe insertar la cerveza, enlazar los campos y asignar el id generado")
    void givenValidBeer_whenSave_thenBindsFieldsAndAssignsGeneratedId() throws SQLException {
        // 1. GIVEN
        given(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).willReturn(statement);
        given(jdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .willAnswer(invocation -> {
                    PreparedStatementCreator creator = invocation.getArgument(0);
                    assertThat(creator.createPreparedStatement(connection)).isSameAs(statement);
                    GeneratedKeyHolder keyHolder = invocation.getArgument(1);
                    keyHolder.getKeyList().add(Map.of("id", ID));
                    return 1;
                });

        // 2. WHEN
        Beer result = sut.save(createBeer(null));

        // 3. THEN
        assertThat(result.getId()).isEqualTo(ID);
        then(statement).should().setString(1, "Corona");
        then(statement).should().setString(2, "Moctezuma");
        then(statement).should().setString(3, "Lager");
        then(statement).should().setString(4, "Dorado");
        then(statement).should().setInt(5, 355);
        then(statement).should().setFloat(6, 4.5f);
        then(statement).should().setString(7, "Suave");
        then(statement).should().setString(8, "Cebada");
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Debe devolver la cerveza mapeada cuando el id existe")
    void givenExistingId_whenFindById_thenReturnsMappedBeer() throws SQLException {
        // 1. GIVEN
        givenRow(ID);
        given(jdbcTemplate.query(eq(SELECT_BY_ID), any(RowMapper.class), eq(ID)))
                .willAnswer(invocation -> {
                    RowMapper<Beer> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(resultSet, 0));
                });

        // 2. WHEN
        Optional<Beer> result = sut.findById(ID);

        // 3. THEN
        assertThat(result).isPresent();
        assertThat(result.get()).usingRecursiveComparison().isEqualTo(createBeer(ID));
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Debe devolver Optional vacío cuando el id no existe")
    void givenUnknownId_whenFindById_thenReturnsEmpty() {
        // 1. GIVEN
        given(jdbcTemplate.query(eq(SELECT_BY_ID), any(RowMapper.class), eq(ID))).willReturn(List.of());

        // 2. WHEN
        Optional<Beer> result = sut.findById(ID);

        // 3. THEN
        assertThat(result).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Debe devolver todas las cervezas mapeadas")
    void givenStoredBeers_whenFindAll_thenReturnsAllBeers() throws SQLException {
        // 1. GIVEN
        givenRow(ID);
        given(jdbcTemplate.query(eq(SELECT_ALL), any(RowMapper.class)))
                .willAnswer(invocation -> {
                    RowMapper<Beer> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(resultSet, 0));
                });

        // 2. WHEN
        List<Beer> result = sut.findAll();

        // 3. THEN
        assertThat(result).singleElement().usingRecursiveComparison().isEqualTo(createBeer(ID));
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Debe devolver lista vacía cuando no hay registros")
    void givenNoBeers_whenFindAll_thenReturnsEmptyList() {
        // 1. GIVEN
        given(jdbcTemplate.query(eq(SELECT_ALL), any(RowMapper.class))).willReturn(List.of());

        // 2. WHEN
        List<Beer> result = sut.findAll();

        // 3. THEN
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe actualizar la cerveza con todos los campos y el id")
    void givenExistingBeer_whenUpdate_thenExecutesUpdateWithAllFields() {
        // 1. GIVEN
        Beer beer = createBeer(ID);

        // 2. WHEN
        Beer result = sut.update(beer);

        // 3. THEN
        assertThat(result).isSameAs(beer);
        then(jdbcTemplate).should().update(UPDATE, "Corona", "Moctezuma", "Lager", "Dorado",
                355, 4.5f, "Suave", "Cebada", ID);
    }

    @Test
    @DisplayName("Debe eliminar la cerveza por id")
    void givenId_whenDeleteById_thenExecutesDelete() {
        // 2. WHEN
        sut.deleteById(ID);

        // 3. THEN
        then(jdbcTemplate).should().update("DELETE FROM beer WHERE id = ?", ID);
    }
}
