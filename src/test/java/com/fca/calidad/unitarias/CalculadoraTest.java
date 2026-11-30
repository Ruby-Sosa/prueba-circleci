package com.fca.calidad.unitarias;

import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;

public class CalculadoraTest {

    private Calculadora calculadora;

    @Before
    public void setUp() {
        calculadora = new Calculadora();
    }

    @Test
    public void testSuma() {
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
    public void testResta() {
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
    public void testMultiplica() {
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
    public void testDivide() {
        // Arrange
        double operador1 = 15.0;
        double operador2 = 3.0;
        double resultadoEsperado = 5.0;

        // Act
        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        // Assert
        assertEquals(resultadoEsperado, resultadoEjecucion, 0.01);
    }
}

