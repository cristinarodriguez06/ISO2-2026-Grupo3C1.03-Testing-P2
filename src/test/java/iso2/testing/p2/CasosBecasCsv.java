package iso2.testing.p2;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.provider.Arguments;

import iso2.testing.p2.CasoBeca.DatosEstudiante;
import iso2.testing.p2.CasoBeca.Estrategia;
import iso2.testing.p2.CasoBeca.ResultadoEsperado;

final class CasosBecasCsv {
    private static final String RECURSO = "/P2-casos-de-prueba.csv";
    private static final String CABECERA =
            "caso;estrategia;nota;renta;distancia;discapacidad;hermanos;resultado_esperado;unidad";
    private static final int COLUMNAS = 9;
    private static final List<CasoBeca> CASOS = cargarCasos();

    private CasosBecasCsv() {
    }

    static Stream<Arguments> deEstrategia(Estrategia estrategia) {
        return CASOS.stream()
                .filter(caso -> caso.estrategia() == estrategia)
                .map(caso -> Arguments.of(Named.named(caso.nombreEnInforme(), caso)));
    }

    private static List<CasoBeca> cargarCasos() {
        InputStream recurso = CasosBecasCsv.class.getResourceAsStream(RECURSO);
        if (recurso == null) {
            throw new IllegalStateException("No se encuentra el recurso " + RECURSO);
        }

        try (BufferedReader lector = new BufferedReader(new InputStreamReader(recurso, UTF_8.newDecoder()))) {
            String cabecera = lector.readLine();
            if (cabecera != null && cabecera.startsWith("\uFEFF")) {
                cabecera = cabecera.substring(1);
            }
            if (!CABECERA.equals(cabecera)) {
                throw new IllegalArgumentException("Cabecera inesperada en " + RECURSO);
            }

            List<CasoBeca> casos = new ArrayList<>();
            Set<String> identificadores = new HashSet<>();
            String fila;
            int numeroLinea = 1;
            while ((fila = lector.readLine()) != null) {
                numeroLinea++;
                String[] columnas = fila.split(";", -1);
                try {
                    CasoBeca caso = leerCaso(columnas);
                    if (!identificadores.add(caso.identificador())) {
                        throw new IllegalArgumentException("Identificador duplicado");
                    }
                    casos.add(caso);
                } catch (IllegalArgumentException excepcion) {
                    throw new IllegalArgumentException(RECURSO + ", línea " + numeroLinea
                            + " [" + columnas[0] + "]: " + excepcion.getMessage(), excepcion);
                }
            }
            return List.copyOf(casos);
        } catch (IOException excepcion) {
            throw new UncheckedIOException("No se pudo leer " + RECURSO + " como UTF-8", excepcion);
        }
    }

    private static CasoBeca leerCaso(String[] columnas) {
        if (columnas.length != COLUMNAS) {
            throw new IllegalArgumentException("Se esperaban " + COLUMNAS + " columnas");
        }
        if (columnas[0].isBlank()) {
            throw new IllegalArgumentException("Identificador vacío");
        }

        Estrategia estrategia = Estrategia.desdeCsv(columnas[1]);
        ResultadoEsperado resultado = ResultadoEsperado.valueOf(columnas[7]);
        resultado.comprobarUnidad(columnas[8]);
        DatosEstudiante datos = leerDatos(columnas, resultado);
        return new CasoBeca(columnas[0], estrategia, resultado, datos);
    }

    private static DatosEstudiante leerDatos(String[] columnas, ResultadoEsperado resultado) {
        if (resultado == ResultadoEsperado.E0) {
            if (!Arrays.stream(columnas, 2, 7).allMatch(String::isEmpty)) {
                throw new IllegalArgumentException("E0 requiere los cinco campos de entrada vacíos");
            }
            return null;
        }

        return new DatosEstudiante(
                leerDecimal(columnas[2]), leerDecimal(columnas[3]), leerDecimal(columnas[4]),
                Integer.parseInt(columnas[5]), Integer.parseInt(columnas[6]));
    }

    private static double leerDecimal(String valor) {
        return switch (valor) {
            case "+Inf" -> Double.POSITIVE_INFINITY;
            case "-Inf" -> Double.NEGATIVE_INFINITY;
            default -> Double.parseDouble(valor);
        };
    }
}
