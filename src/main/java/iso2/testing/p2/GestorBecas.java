package iso2.testing.p2;

public class GestorBecas {

    public TipoBeca calcularBeca(Estudiante e) {

        if (e == null) {
            throw new IllegalArgumentException(
                "Estudiante nulo");
        }

        if (e.nota() >= 8.5 && e.renta() < 30000) {
            return TipoBeca.EXCELENCIA;
        }

        if (e.nota() >= 6.5 && e.nota() <= 8.4
                && e.renta() < 20000
                && e.distancia() > 50) {
            return TipoBeca.RESIDENCIA;
        }

        if (e.nota() >= 5 && e.renta() < 15000
                && e.hermanos() >= 3) {
            return TipoBeca.FAMILIA_NUMEROSA;
        }

        if (e.discapacidad() >= 33 && e.nota() >= 5) {
            return TipoBeca.INCLUSION;
        }

        return TipoBeca.SIN_BECA;
    }
}
