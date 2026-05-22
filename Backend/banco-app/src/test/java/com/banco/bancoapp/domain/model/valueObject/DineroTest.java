package com.banco.bancoapp.domain.model.valueObject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;


@DisplayName("Dinero Value Object")
class DineroTest {

    @Nested
    @DisplayName("Creación")
    class Creacion {

        @Test
        @DisplayName("Debe crear Dinero con escala 2")
        void debeCrearConEscalaCorrecta() {
            Dinero dinero = Dinero.de("100.999");
            assertThat(dinero.valor()).isEqualByComparingTo("101.00");
        }

        @Test
        @DisplayName("Debe lanzar excepción si el valor es nulo")
        void debeLanzarExcepcionSiEsNulo() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Dinero(null))
                    .withMessage("El valor del dinero no puede ser nulo");
        }

        @Test
        @DisplayName("CERO debe ser igual a BigDecimal.ZERO")
        void ceroDebeSerCero() {
            assertThat(Dinero.CERO.valor())
                    .isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Operaciones aritméticas")
    class Aritmetica {

        @Test
        @DisplayName("Sumar dos valores debe retornar la suma correcta")
        void debeSumarCorrectamente() {
            Dinero resultado = Dinero.de("100.00").sumar(Dinero.de("50.00"));
            assertThat(resultado.valor()).isEqualByComparingTo("150.00");
        }

        @Test
        @DisplayName("Restar debe retornar la diferencia correcta")
        void debeRestarCorrectamente() {
            Dinero resultado = Dinero.de("200.00").restar(Dinero.de("75.50"));
            assertThat(resultado.valor()).isEqualByComparingTo("124.50");
        }

        @Test
        @DisplayName("Restar más de lo disponible debe resultar en negativo")
        void restarMasDeLoDisponibleDebeSerNegativo() {
            Dinero resultado = Dinero.de("50.00").restar(Dinero.de("100.00"));
            assertThat(resultado.esNegativo()).isTrue();
        }
    }

    @Nested
    @DisplayName("Comparaciones")
    class Comparaciones {

        @Test
        @DisplayName("esMayorQue debe retornar true cuando corresponde")
        void esMayorQueDebeRetornarTrue() {
            assertThat(Dinero.de("200.00").esMayorQue(Dinero.de("100.00"))).isTrue();
        }

        @Test
        @DisplayName("esMenorQue debe retornar true cuando corresponde")
        void esMenorQueDebeRetornarTrue() {
            assertThat(Dinero.de("50.00").esMenorQue(Dinero.de("100.00"))).isTrue();
        }

        @Test
        @DisplayName("esCero debe retornar true para valor cero")
        void esCeroDebeRetornarTrue() {
            assertThat(Dinero.CERO.esCero()).isTrue();
        }

        @Test
        @DisplayName("LIMITE_DIARIO debe ser 1000.00")
        void limiteDiarioDebeSer1000() {
            assertThat(Dinero.LIMITE_DIARIO.valor())
                    .isEqualByComparingTo("1000.00");
        }
    }
}