package com.fca.calidad.unitarias;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

public class CalculadoraTest {

    private Calculadora calculadora;

    @Before
    public void setUp() {
        calculadora = new Calculadora();
    }

    @Test
    public void testSuma_NumerosPositivos() {
        // Arrange
        double operador1 = 5.0;
        double operador2 = 3.0;
        double resultadoEsperado = 8.0;

        // Act
        double resultadoEjecucion = calculadora.suma(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testSuma_NumerosNegativos() {
        // Arrange
        double operador1 = -5.0;
        double operador2 = -3.0;
        double resultadoEsperado = -8.0;

        // Act
        double resultadoEjecucion = calculadora.suma(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testSuma_ConCero() {
        // Arrange
        double operador1 = 7.5;
        double operador2 = 0.0;
        double resultadoEsperado = 7.5;

        // Act
        double resultadoEjecucion = calculadora.suma(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testResta_Normal() {
        // Arrange
        double operador1 = 10.0;
        double operador2 = 4.0;
        double resultadoEsperado = 6.0;

        // Act
        double resultadoEjecucion = calculadora.resta(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testResta_ResultadoNegativo() {
        // Arrange
        double operador1 = 4.0;
        double operador2 = 10.0;
        double resultadoEsperado = -6.0;

        // Act
        double resultadoEjecucion = calculadora.resta(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testResta_NumerosNegativos() {
        // Arrange
        double operador1 = -5.0;
        double operador2 = -3.0;
        double resultadoEsperado = -2.0;

        // Act
        double resultadoEjecucion = calculadora.resta(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testMultiplica_Positiva() {
        // Arrange
        double operador1 = 4.0;
        double operador2 = 2.5;
        double resultadoEsperado = 10.0;

        // Act
        double resultadoEjecucion = calculadora.multiplica(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testMultiplica_NumerosNegativos() {
        // Arrange
        double operador1 = -4.0;
        double operador2 = -2.5;
        double resultadoEsperado = 10.0;

        // Act
        double resultadoEjecucion = calculadora.multiplica(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testMultiplica_PositivoPorNegativo() {
        // Arrange
        double operador1 = 4.0;
        double operador2 = -2.5;
        double resultadoEsperado = -10.0;

        // Act
        double resultadoEjecucion = calculadora.multiplica(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testMultiplica_PorCero() {
        // Arrange
        double operador1 = 7.5;
        double operador2 = 0.0;
        double resultadoEsperado = 0.0;

        // Act
        double resultadoEjecucion = calculadora.multiplica(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testDivide_Normal() {
        // Arrange
        double operador1 = 15.0;
        double operador2 = 3.0;
        double resultadoEsperado = 5.0;

        // Act
        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testDivide_NumerosNegativos() {
        // Arrange
        double operador1 = -12.0;
        double operador2 = -4.0;
        double resultadoEsperado = 3.0;

        // Act
        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testDivide_PositivoEntreNegativo() {
        // Arrange
        double operador1 = 12.0;
        double operador2 = -4.0;
        double resultadoEsperado = -3.0;

        // Act
        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }

    @Test
    public void testDivide_EntreCero() {
        // Arrange
        double operador1 = 10.0;
        double operador2 = 0.0;
        double resultadoEsperado = Double.POSITIVE_INFINITY;

        // Act
        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        // Assert: en Java con double (IEEE 754), dividir un positivo entre 0.0 retorna
        // Infinity
        assertTrue(Double.isInfinite(resultadoEjecucion));
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }
}
