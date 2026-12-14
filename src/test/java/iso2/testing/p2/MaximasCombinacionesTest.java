package iso2.testing.p2;

import static iso2.testing.p2.TipoBeca.EXCELENCIA;
import static iso2.testing.p2.TipoBeca.FAMILIA_NUMEROSA;
import static iso2.testing.p2.TipoBeca.INCLUSION;
import static iso2.testing.p2.TipoBeca.RESIDENCIA;
import static iso2.testing.p2.TipoBeca.SIN_BECA;
import static java.lang.Double.NaN;
import static java.lang.Double.NEGATIVE_INFINITY;
import static java.lang.Double.POSITIVE_INFINITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MaximasCombinacionesTest {
    private static final long TOTAL_CARTESIANO = 1_844_500;
    private static final long TOTAL_CON_NULO = 1_844_501;
    private static final long TOTAL_ADMITIDAS = 223_440;
    private static final List<TipoBeca> PRIORIDAD = List.of(EXCELENCIA, RESIDENCIA, FAMILIA_NUMEROSA, INCLUSION);
    private static final Set<TipoBeca> TODAS_LAS_BECAS = Set.copyOf(PRIORIDAD);

    // Los valores del apartado 4.4 se agrupan por las becas que permite cada atributo por separado.
    private static final List<Valor<Double>> NOTAS = agrupar(
            admitidos(Set.of(), 2.5, 0.0, 4.9, 0.1, 4.8),
            admitidos(Set.of(FAMILIA_NUMEROSA, INCLUSION), 5.5, 5.0, 6.4, 5.1, 6.3, 8.4000000005),
            admitidos(Set.of(RESIDENCIA, FAMILIA_NUMEROSA, INCLUSION), 7.5, 6.5, 8.4, 6.6, 8.3),
            admitidos(Set.of(EXCELENCIA, FAMILIA_NUMEROSA, INCLUSION), 9.0, 8.5, 10.0, 8.6, 9.9),
            rechazados(ErrorEsperado.E1, -1.0, 11.0, -0.1, 10.1, -0.2, 10.2, NaN, POSITIVE_INFINITY, NEGATIVE_INFINITY),
            rechazados(ErrorEsperado.E2, 7.25));

    private static final List<Valor<Double>> RENTAS = agrupar(
            admitidos(TODAS_LAS_BECAS, 10000.0, 0.0, 14999.99, 0.01, 14999.98),
            admitidos(Set.of(EXCELENCIA, RESIDENCIA, INCLUSION), 17500.0, 15000.0, 19999.99, 15000.01, 19999.98),
            admitidos(Set.of(EXCELENCIA, INCLUSION), 25000.0, 20000.0, 29999.99, 20000.01, 29999.98),
            admitidos(Set.of(INCLUSION), 40000.0, 30000.0, 30000.01, 1e308),
            rechazados(ErrorEsperado.E3, -100.0, -0.01, -0.02, NaN, POSITIVE_INFINITY, NEGATIVE_INFINITY));

    private static final List<Valor<Double>> DISTANCIAS = agrupar(
            admitidos(Set.of(EXCELENCIA, FAMILIA_NUMEROSA, INCLUSION), 20.0, 0.0, 50.0, 0.01, 49.99),
            admitidos(TODAS_LAS_BECAS, 80.0, 50.01, 50.02),
            rechazados(ErrorEsperado.E4, -10.0, -0.01, -0.02, NaN, POSITIVE_INFINITY, NEGATIVE_INFINITY));

    private static final List<Valor<Integer>> DISCAPACIDADES = agrupar(
            admitidos(Set.of(EXCELENCIA, RESIDENCIA, FAMILIA_NUMEROSA), 15, 0, 32, 1, 31),
            admitidos(TODAS_LAS_BECAS, 50, 33, 100, 34, 99),
            rechazados(ErrorEsperado.E5, -10, 110, -1, 101, -2, 102, 2_147_483_647));

    private static final List<Valor<Integer>> HERMANOS = agrupar(
            admitidos(Set.of(EXCELENCIA, RESIDENCIA, INCLUSION), 1, 0, 2),
            admitidos(TODAS_LAS_BECAS, 5, 3, 4, 2_147_483_647),
            rechazados(ErrorEsperado.E6, -5, -1, -2));

    @Test
    void compruebaTodasLasCombinacionesDeLosValoresSeleccionados() {
        comprobarFactor("nota", NOTAS, 31, 21);
        comprobarFactor("renta", RENTAS, 25, 19);
        comprobarFactor("distancia", DISTANCIAS, 14, 8);
        comprobarFactor("discapacidad", DISCAPACIDADES, 17, 10);
        comprobarFactor("hermanos", HERMANOS, 10, 7);
        long producto = (long) NOTAS.size() * RENTAS.size() * DISTANCIAS.size()
                * DISCAPACIDADES.size() * HERMANOS.size();
        assertEquals(TOTAL_CARTESIANO, producto, "Producto cartesiano del apartado 5");
        assertEquals(TOTAL_CON_NULO, producto + 1, "Producto cartesiano más el caso nulo independiente");

        GestorBecas gestor = new GestorBecas();
        Map<TipoBeca, Long> becas = new EnumMap<>(TipoBeca.class);
        Map<ErrorEsperado, Long> rechazos = new EnumMap<>(ErrorEsperado.class);
        long comprobadas = 0;

        // El orden de los factores conserva el primer error según la tabla de validación.
        for (Valor<Double> nota : NOTAS) {
            for (Valor<Double> renta : RENTAS) {
                ErrorEsperado errorHastaRenta = primerError(nota.error(), renta.error());
                for (Valor<Double> distancia : DISTANCIAS) {
                    ErrorEsperado errorHastaDistancia = primerError(errorHastaRenta, distancia.error());
                    for (Valor<Integer> discapacidad : DISCAPACIDADES) {
                        ErrorEsperado errorHastaDiscapacidad = primerError(errorHastaDistancia, discapacidad.error());
                        for (Valor<Integer> hermanos : HERMANOS) {
                            Combinacion combinacion = new Combinacion(nota, renta, distancia, discapacidad, hermanos);
                            ErrorEsperado error = primerError(errorHastaDiscapacidad, hermanos.error());
                            comprobarCombinacion(combinacion, error, gestor, becas, rechazos);
                            comprobadas++;
                        }
                    }
                }
            }
        }

        long admitidas = becas.values().stream().mapToLong(Long::longValue).sum();
        long rechazadas = rechazos.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(TOTAL_CARTESIANO, comprobadas, "Combinaciones comprobadas");
        assertEquals(TOTAL_ADMITIDAS, admitidas, "Producto de los valores admitidos");
        assertEquals(TOTAL_CARTESIANO - TOTAL_ADMITIDAS, rechazadas, "Combinaciones rechazadas");
        assertEquals(comprobadas, admitidas + rechazadas, "Combinaciones contabilizadas por resultado");

        System.out.printf("N-wise: %d combinaciones comprobadas, %d admitidas y %d rechazadas.%n",
                comprobadas, admitidas, rechazadas);
        System.out.println("Resultados de beca: " + becas);
        System.out.println("Códigos de rechazo del constructor: " + rechazos);
    }

    @Test
    void rechazaAlEstudianteNuloComoCasoIndependiente() {
        IllegalArgumentException excepcion = assertThrowsExactly(
                IllegalArgumentException.class, () -> new GestorBecas().calcularBeca(null), "estudiante=null");
        assertEquals(ErrorEsperado.E0.mensaje, excepcion.getMessage(), "estudiante=null");
        System.out.println("Caso independiente del estudiante nulo: E0=1.");
    }

    private static void comprobarCombinacion(
            Combinacion combinacion, ErrorEsperado error, GestorBecas gestor,
            Map<TipoBeca, Long> becas, Map<ErrorEsperado, Long> rechazos) {
        Estudiante estudiante;
        try {
            estudiante = new Estudiante(combinacion.nota().dato(), combinacion.renta().dato(),
                    combinacion.distancia().dato(), combinacion.discapacidad().dato(), combinacion.hermanos().dato());
        } catch (RuntimeException excepcion) {
            if (error == null) {
                fail("El constructor debía admitir " + combinacion.datos(), excepcion);
            } else if (excepcion.getClass() != IllegalArgumentException.class
                    || !error.mensaje.equals(excepcion.getMessage())) {
                fail(combinacion.datos() + ": se esperaba " + error + " (IllegalArgumentException: "
                        + error.mensaje + ") y se obtuvo " + excepcion, excepcion);
            }
            rechazos.merge(error, 1L, Long::sum);
            return;
        }

        if (error != null) {
            fail(combinacion.datos() + ": el constructor admitió los datos cuando se esperaba " + error
                    + " (IllegalArgumentException: " + error.mensaje + ")");
        }

        TipoBeca esperada = combinacion.becaEsperada();
        TipoBeca obtenida;
        try {
            obtenida = gestor.calcularBeca(estudiante);
        } catch (RuntimeException excepcion) {
            fail(combinacion.datos() + ": el gestor debía devolver " + esperada, excepcion);
            return;
        }
        assertEquals(esperada, obtenida, combinacion::datos);
        becas.merge(obtenida, 1L, Long::sum);
    }

    private static void comprobarFactor(String nombre, List<? extends Valor<?>> valores, int total, int admitidos) {
        assertEquals(total, valores.size(), "Valores seleccionados de " + nombre);
        assertEquals(total, valores.stream().map(Valor::dato).distinct().count(), "Valores únicos de " + nombre);
        assertEquals(admitidos, valores.stream().filter(valor -> valor.error() == null).count(),
                "Valores admitidos de " + nombre);
    }

    private static ErrorEsperado primerError(ErrorEsperado anterior, ErrorEsperado siguiente) {
        return anterior != null ? anterior : siguiente;
    }

    @SafeVarargs
    private static <T> List<Valor<T>> agrupar(List<Valor<T>>... grupos) {
        return Arrays.stream(grupos).flatMap(List::stream).toList();
    }

    @SafeVarargs
    private static <T> List<Valor<T>> admitidos(Set<TipoBeca> becas, T... datos) {
        return Arrays.stream(datos).map(dato -> new Valor<>(dato, becas, null)).toList();
    }

    @SafeVarargs
    private static <T> List<Valor<T>> rechazados(ErrorEsperado error, T... datos) {
        return Arrays.stream(datos).map(dato -> new Valor<>(dato, Set.of(), error)).toList();
    }

    private record Valor<T>(T dato, Set<TipoBeca> becas, ErrorEsperado error) {
    }

    private record Combinacion(
            Valor<Double> nota, Valor<Double> renta, Valor<Double> distancia,
            Valor<Integer> discapacidad, Valor<Integer> hermanos) {

        TipoBeca becaEsperada() {
            for (TipoBeca beca : PRIORIDAD) {
                if (nota.becas().contains(beca) && renta.becas().contains(beca) && distancia.becas().contains(beca)
                        && discapacidad.becas().contains(beca) && hermanos.becas().contains(beca)) {
                    return beca;
                }
            }
            return SIN_BECA;
        }

        String datos() {
            return "nota=" + nota.dato() + ", renta=" + renta.dato() + ", distancia=" + distancia.dato()
                    + ", discapacidad=" + discapacidad.dato() + ", hermanos=" + hermanos.dato();
        }
    }

    private enum ErrorEsperado {
        E0("Estudiante nulo"),
        E1("Nota no valida"),
        E2("La nota debe tener como maximo un decimal"),
        E3("Renta no valida"),
        E4("Distancia no valida"),
        E5("Discapacidad no valida"),
        E6("Numero de hermanos no valido");

        private final String mensaje;

        ErrorEsperado(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}
