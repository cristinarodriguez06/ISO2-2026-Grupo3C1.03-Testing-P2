package iso2.testing.p2;

import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in).useLocale(Locale.US);
        GestorBecas gestor = new GestorBecas();

        try {
            System.out.println("=== SISTEMA DE ASIGNACIÓN DE BECAS ===");
            
            System.out.print("Introduce la nota media (0 - 10, máx. 1 decimal): ");
            double nota = scanner.nextDouble();

            System.out.print("Introduce la renta familiar (€): ");
            double renta = scanner.nextDouble();

            System.out.print("Introduce la distancia al campus (km): ");
            double distancia = scanner.nextDouble();

            System.out.print("Introduce el grado de discapacidad (0 - 100): ");
            int discapacidad = scanner.nextInt();

            System.out.print("Introduce el número de hermanos: ");
            int hermanos = scanner.nextInt();

            Estudiante estudiante = new Estudiante(nota, renta, distancia, discapacidad, hermanos);
            TipoBeca beca = gestor.calcularBeca(estudiante);

            System.out.println("\nResultado: " + beca);

        } catch (InputMismatchException e) {
            System.err.println("\nError de entrada: el formato del dato introducido no es válido.");
        } catch (IllegalArgumentException e) {
            System.err.println("\nDatos no válidos: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}