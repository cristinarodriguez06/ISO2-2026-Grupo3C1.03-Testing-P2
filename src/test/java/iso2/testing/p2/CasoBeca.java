package iso2.testing.p2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import org.junit.jupiter.api.function.Executable;

record CasoBeca(
        String identificador,
        Estrategia estrategia,
        ResultadoEsperado resultadoEsperado,
        DatosEstudiante datos) {

    void comprobarResultado() {
        String contexto = nombreEnInforme();
        // Surefire conserva esta traza en el XML aunque nombre la invocación por su índice.
        System.out.println(contexto);
        if (resultadoEsperado.beca != null) {
            Estudiante estudiante = datos.crearEstudiante();
            TipoBeca beca = new GestorBecas().calcularBeca(estudiante);
            assertEquals(resultadoEsperado.beca, beca, contexto);
            return;
        }

        Executable operacion;
        if (resultadoEsperado == ResultadoEsperado.E0) {
            operacion = () -> new GestorBecas().calcularBeca(null);
        } else {
            operacion = datos::crearEstudiante;
        }

        IllegalArgumentException excepcion =
                assertThrowsExactly(IllegalArgumentException.class, operacion, contexto);
        assertEquals(resultadoEsperado.mensaje, excepcion.getMessage(), contexto);
    }

    String nombreEnInforme() {
        return identificador + " | " + estrategia.etiqueta + " | " + resultadoEsperado;
    }

    record DatosEstudiante(double nota, double renta, double distancia, int discapacidad, int hermanos) {
        Estudiante crearEstudiante() {
            return new Estudiante(nota, renta, distancia, discapacidad, hermanos);
        }
    }

    enum Estrategia {
        EACH_USE("Each Use"),
        PAIRWISE("Pairwise"),
        DECISIONES("Decisiones"),
        MC_DC("MC/DC"),
        PRIORIDAD("Prioridad"),
        VALIDACION_AISLADA("Validacion aislada");

        private final String etiqueta;

        Estrategia(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        static Estrategia desdeCsv(String etiqueta) {
            for (Estrategia estrategia : values()) {
                if (estrategia.etiqueta.equals(etiqueta)) {
                    return estrategia;
                }
            }
            throw new IllegalArgumentException("Estrategia desconocida: " + etiqueta);
        }
    }

    enum ResultadoEsperado {
        EX(TipoBeca.EXCELENCIA),
        RE(TipoBeca.RESIDENCIA),
        FN(TipoBeca.FAMILIA_NUMEROSA),
        IN(TipoBeca.INCLUSION),
        SB(TipoBeca.SIN_BECA),
        E0("GestorBecas", "Estudiante nulo"),
        E1("Estudiante", "Nota no valida"),
        E2("Estudiante", "La nota debe tener como maximo un decimal"),
        E3("Estudiante", "Renta no valida"),
        E4("Estudiante", "Distancia no valida"),
        E5("Estudiante", "Discapacidad no valida"),
        E6("Estudiante", "Numero de hermanos no valido");

        private final String unidad;
        private final TipoBeca beca;
        private final String mensaje;

        ResultadoEsperado(TipoBeca beca) {
            this.unidad = "GestorBecas";
            this.beca = beca;
            this.mensaje = null;
        }

        ResultadoEsperado(String unidad, String mensaje) {
            this.unidad = unidad;
            this.beca = null;
            this.mensaje = mensaje;
        }

        void comprobarUnidad(String unidadCsv) {
            if (!unidad.equals(unidadCsv)) {
                throw new IllegalArgumentException("El código " + this + " corresponde a " + unidad
                        + " y el CSV indica " + unidadCsv);
            }
        }
    }
}
