package iso2.testing.p2;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PrioridadTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("casos")
    void compruebaResultadoEsperado(CasoBeca caso) {
        caso.comprobarResultado();
    }

    static Stream<Arguments> casos() {
        return CasosBecasCsv.deEstrategia(CasoBeca.Estrategia.PRIORIDAD);
    }
}
