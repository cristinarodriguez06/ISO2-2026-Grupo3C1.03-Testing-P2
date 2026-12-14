package iso2.testing.p2;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Redirige los flujos globales de System")
class AppTest {
    @Test
    void muestraLaBecaAsignada() {
        SalidaConsola salida = ejecutarConEntrada("7.5\n17500\n80\n15\n1\n");

        assertTrue(salida.normal().lines().anyMatch("Resultado: RESIDENCIA"::equals), salida.normal());
        assertEquals("", salida.error());
    }

    @Test
    void informaDeUnFormatoDeEntradaInvalido() {
        SalidaConsola salida = ejecutarConEntrada("7.5\n17500\n80\n15.5\n1\n");

        assertEquals("Error de entrada: el formato del dato introducido no es válido.", salida.error().strip());
        assertFalse(salida.normal().contains("Resultado:"), salida.normal());
    }

    @Test
    void informaDeLosDatosRechazadosPorLaValidacion() {
        SalidaConsola salida = ejecutarConEntrada("7.5\n-100\n80\n15\n1\n");

        assertEquals("Datos no válidos: Renta no valida", salida.error().strip());
        assertFalse(salida.normal().contains("Resultado:"), salida.normal());
    }

    private static SalidaConsola ejecutarConEntrada(String entrada) {
        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;
        PrintStream errorOriginal = System.err;
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        ByteArrayOutputStream errorCapturado = new ByteArrayOutputStream();

        try (PrintStream salida = new PrintStream(salidaCapturada, true, UTF_8);
                PrintStream error = new PrintStream(errorCapturado, true, UTF_8)) {
            System.setIn(new ByteArrayInputStream(entrada.getBytes(UTF_8)));
            System.setOut(salida);
            System.setErr(error);
            App.main(new String[0]);
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
            System.setErr(errorOriginal);
        }

        return new SalidaConsola(salidaCapturada.toString(UTF_8), errorCapturado.toString(UTF_8));
    }

    private record SalidaConsola(String normal, String error) {
    }
}
