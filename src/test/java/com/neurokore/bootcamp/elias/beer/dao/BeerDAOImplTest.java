package com.neurokore.bootcamp.elias.beer.dao;

import com.neurokore.bootcamp.elias.beer.entities.Beer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;

/**
 * Pruebas unitarias de {@link BeerDAOImpl} con mocks de JDBC.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeerDAOImpl")
class BeerDAOImplTest {

    private static final Long ID = 42L;

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private BeerDAOImpl sut;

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

    private void givenRow(ResultSet rs, Long id, Long... masIds) throws SQLException {
        given(rs.getLong("id")).willReturn(id, masIds);
        given(rs.getString("brand")).willReturn("Corona");
        given(rs.getString("company")).willReturn("Moctezuma");
        given(rs.getString("type")).willReturn("Lager");
        given(rs.getString("color")).willReturn("Dorado");
        given(rs.getInt("mililiters")).willReturn(355);
        given(rs.getFloat("abv")).willReturn(4.5f);
        given(rs.getString("flavour")).willReturn("Suave");
        given(rs.getString("olor")).willReturn("Cebada");
    }

    private void thenBeerWasBound() throws SQLException {
        then(statement).should().setString(1, "Corona");
        then(statement).should().setString(2, "Moctezuma");
        then(statement).should().setString(3, "Lager");
        then(statement).should().setString(4, "Dorado");
        then(statement).should().setInt(5, 355);
        then(statement).should().setFloat(6, 4.5f);
        then(statement).should().setString(7, "Suave");
        then(statement).should().setString(8, "Cebada");
    }

    // ---------- save ----------

    @Test
    @DisplayName("Debe insertar la cerveza y asignar el id generado")
    void givenValidBeer_whenSave_thenInsertsAndAssignsGeneratedId() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).willReturn(statement);
        given(statement.getGeneratedKeys()).willReturn(resultSet);
        given(resultSet.next()).willReturn(true);
        given(resultSet.getLong(1)).willReturn(ID);

        // 2. WHEN
        Beer result = sut.save(createBeer(null));

        // 3. THEN
        assertThat(result.getId()).isEqualTo(ID);
        thenBeerWasBound();
        InOrder order = inOrder(statement, connection);
        order.verify(statement).executeUpdate();
        order.verify(statement).close();
        order.verify(connection).close();
    }

    @Test
    @DisplayName("Debe dejar el id en null cuando no se generan llaves")
    void givenNoGeneratedKeys_whenSave_thenIdRemainsNull() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).willReturn(statement);
        given(statement.getGeneratedKeys()).willReturn(resultSet);
        given(resultSet.next()).willReturn(false);

        // 2. WHEN
        Beer result = sut.save(createBeer(null));

        // 3. THEN
        assertThat(result.getId()).isNull();
        then(resultSet).should(never()).getLong(1);
    }

    @Test
    @DisplayName("Debe envolver SQLException en BeerPersistenceException al guardar")
    void givenSqlError_whenSave_thenThrowsBeerPersistenceException() throws SQLException {
        // 1. GIVEN
        SQLException causa = new SQLException("boom");
        given(dataSource.getConnection()).willThrow(causa);
        Beer beer = createBeer(null);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.save(beer))
                .isInstanceOf(BeerPersistenceException.class)
                .hasMessage("Error al guardar la cerveza")
                .hasCause(causa);
    }

    // ---------- findById ----------

    @Test
    @DisplayName("Debe devolver la cerveza mapeada cuando el id existe")
    void givenExistingId_whenFindById_thenReturnsMappedBeer() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString())).willReturn(statement);
        given(statement.executeQuery()).willReturn(resultSet);
        given(resultSet.next()).willReturn(true);
        givenRow(resultSet, ID);

        // 2. WHEN
        Optional<Beer> result = sut.findById(ID);

        // 3. THEN
        assertThat(result).isPresent();
        assertThat(result.get()).usingRecursiveComparison().isEqualTo(createBeer(ID));
        then(statement).should().setLong(1, ID);
    }

    @Test
    @DisplayName("Debe devolver Optional vacío cuando el id no existe")
    void givenUnknownId_whenFindById_thenReturnsEmpty() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString())).willReturn(statement);
        given(statement.executeQuery()).willReturn(resultSet);
        given(resultSet.next()).willReturn(false);

        // 2. WHEN
        Optional<Beer> result = sut.findById(ID);

        // 3. THEN
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe envolver SQLException en BeerPersistenceException al buscar por id")
    void givenSqlError_whenFindById_thenThrowsBeerPersistenceException() throws SQLException {
        // 1. GIVEN
        SQLException causa = new SQLException("boom");
        given(dataSource.getConnection()).willThrow(causa);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.findById(ID))
                .isInstanceOf(BeerPersistenceException.class)
                .hasMessage("Error al buscar la cerveza con id " + ID)
                .hasCause(causa);
    }

    // ---------- findAll ----------

    @Test
    @DisplayName("Debe devolver todas las cervezas mapeadas")
    void givenStoredBeers_whenFindAll_thenReturnsAllBeers() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString())).willReturn(statement);
        given(statement.executeQuery()).willReturn(resultSet);
        given(resultSet.next()).willReturn(true, true, false);
        givenRow(resultSet, ID, 100L);

        // 2. WHEN
        List<Beer> result = sut.findAll();

        // 3. THEN
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Beer::getId).containsExactly(ID, 100L);
        assertThat(result.get(0)).usingRecursiveComparison().isEqualTo(createBeer(ID));
    }

    @Test
    @DisplayName("Debe devolver lista vacía cuando no hay registros")
    void givenNoBeers_whenFindAll_thenReturnsEmptyList() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString())).willReturn(statement);
        given(statement.executeQuery()).willReturn(resultSet);
        given(resultSet.next()).willReturn(false);

        // 2. WHEN
        List<Beer> result = sut.findAll();

        // 3. THEN
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe envolver SQLException en BeerPersistenceException al listar")
    void givenSqlError_whenFindAll_thenThrowsBeerPersistenceException() throws SQLException {
        // 1. GIVEN
        SQLException causa = new SQLException("boom");
        given(dataSource.getConnection()).willThrow(causa);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.findAll())
                .isInstanceOf(BeerPersistenceException.class)
                .hasMessage("Error al listar las cervezas")
                .hasCause(causa);
    }

    // ---------- update ----------

    @Test
    @DisplayName("Debe actualizar la cerveza enlazando todos los campos y el id")
    void givenExistingBeer_whenUpdate_thenBindsFieldsAndId() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement(anyString())).willReturn(statement);
        Beer beer = createBeer(ID);

        // 2. WHEN
        Beer result = sut.update(beer);

        // 3. THEN
        assertThat(result).isSameAs(beer);
        thenBeerWasBound();
        then(statement).should().setLong(9, ID);
        then(statement).should().executeUpdate();
    }

    @Test
    @DisplayName("Debe envolver SQLException en BeerPersistenceException al actualizar")
    void givenSqlError_whenUpdate_thenThrowsBeerPersistenceException() throws SQLException {
        // 1. GIVEN
        SQLException causa = new SQLException("boom");
        given(dataSource.getConnection()).willThrow(causa);
        Beer beer = createBeer(ID);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.update(beer))
                .isInstanceOf(BeerPersistenceException.class)
                .hasMessage("Error al actualizar la cerveza con id " + ID)
                .hasCause(causa);
    }

    // ---------- deleteById ----------

    @Test
    @DisplayName("Debe eliminar la cerveza por id")
    void givenId_whenDeleteById_thenExecutesDelete() throws SQLException {
        // 1. GIVEN
        given(dataSource.getConnection()).willReturn(connection);
        given(connection.prepareStatement("DELETE FROM beer WHERE id = ?")).willReturn(statement);

        // 2. WHEN
        sut.deleteById(ID);

        // 3. THEN
        then(statement).should().setLong(1, ID);
        then(statement).should().executeUpdate();
    }

    @Test
    @DisplayName("Debe envolver SQLException en BeerPersistenceException al eliminar")
    void givenSqlError_whenDeleteById_thenThrowsBeerPersistenceException() throws SQLException {
        // 1. GIVEN
        SQLException causa = new SQLException("boom");
        given(dataSource.getConnection()).willThrow(causa);

        // 2. WHEN / 3. THEN
        assertThatThrownBy(() -> sut.deleteById(ID))
                .isInstanceOf(BeerPersistenceException.class)
                .hasMessage("Error al eliminar la cerveza con id " + ID)
                .hasCause(causa);
    }
}
