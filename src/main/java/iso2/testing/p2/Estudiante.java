package iso2.testing.p2;

public record Estudiante(
    double nota,
    double renta,
    double distancia,
    int discapacidad,
    int hermanos
) {

    public Estudiante {

        if (!Double.isFinite(nota)
                || nota < 0 || nota > 10) {
            throw new IllegalArgumentException(
                "Nota no valida");
        }

        if (Math.abs(nota * 10
                - Math.rint(nota * 10)) > 0.00000001) {
            throw new IllegalArgumentException(
                "La nota debe tener como maximo un decimal");
        }

        if (!Double.isFinite(renta) || renta < 0) {
            throw new IllegalArgumentException(
                "Renta no valida");
        }

        if (!Double.isFinite(distancia) || distancia < 0) {
            throw new IllegalArgumentException(
                "Distancia no valida");
        }

        if (discapacidad < 0 || discapacidad > 100) {
            throw new IllegalArgumentException(
                "Discapacidad no valida");
        }

        if (hermanos < 0) {
            throw new IllegalArgumentException(
                "Numero de hermanos no valido");
        }
    }
}
