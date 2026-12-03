package com.neurokore.bootcamp.elias.beer.entities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias de las implementaciones de {@link AlcoholicDrink#scheduleSell()}.
 */
@DisplayName("AlcoholicDrink - scheduleSell")
class AlcoholicDrinkTest {

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private PrintStream salidaOriginal;

    @BeforeEach
    void redirigirSalida() {
        salidaOriginal = System.out;
        System.setOut(new PrintStream(salida));
    }

    @AfterEach
    void restaurarSalida() {
        System.setOut(salidaOriginal);
    }

    static Stream<Arguments> bebidas() {
        return Stream.of(
                Arguments.of(new Beer(), "Selling beer in schedule"),
                Arguments.of(new ArtisanBeer(), "Selling Artisan beer in schedule"),
                Arguments.of(new ComercialBeer(), "Selling Comercial beer in schedule"),
                Arguments.of(new Tequila(), "Selling Tequila in schedule"),
                Arguments.of(new Gatorade(), "Selling Gatorade in schedule")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("bebidas")
    @DisplayName("Debe imprimir el mensaje de venta propio de cada bebida")
    void givenBebida_whenScheduleSell_thenImprimeMensaje(AlcoholicDrink bebida, String mensajeEsperado) {
        // 2. WHEN
        bebida.scheduleSell();

        // 3. THEN
        assertThat(salida.toString().trim()).isEqualTo(mensajeEsperado);
    }
}
