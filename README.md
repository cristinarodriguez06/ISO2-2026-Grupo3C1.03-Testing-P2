# ISO2-2026-Grupo3C1.03-Testing-P2

## 1. Descripción del proyecto

Aplicación desarrollada en Java que determina el tipo de beca universitaria más adecuada para un estudiante en función de su nota media, renta familiar, distancia al campus, grado de discapacidad y número de hermanos.

- Asignatura: Ingeniería del Software II.
- Curso: 2026/2027.
- Grupo: 3C1.03.

## 2. Organización del equipo

### Pareja encargada de la implementación (P2)
- María Ramos Campaya.
- Adriana Rodríguez Delgado.

### Pareja encargada del trabajo teórico (P1)
- Pendiente de completar nombre y apellidos.
- Pendiente de completar nombre y apellidos.

### Pareja encargada de las pruebas de laboratorio (P3)
- Pendiente de completar nombre y apellidos.
- Pendiente de completar nombre y apellidos.

## 3. Estructura del proyecto

- **Estudiante:** encapsula y valida los datos del estudiante mediante un record de Java.
- **GestorBecas:** contiene la lógica de negocio para determinar la beca correspondiente.
- **TipoBeca:** enumeración que representa los posibles tipos de beca.
- **App:** gestiona la entrada y salida de datos mediante la consola y controla las excepciones.

## 4. Reglas de negocio

- **Beca de Excelencia:** nota media igual o superior a 8,5 y renta familiar inferior a 30.000 €.
- **Beca de Residencia:** nota media entre 6,5 y 8,4, renta familiar inferior a 20.000 € y distancia al campus superior a 50 km.
- **Beca de Familia Numerosa:** nota media igual o superior a 5, renta familiar inferior a 15.000 € y tres o más hermanos.
- **Beca de Inclusión:** grado de discapacidad igual o superior al 33 % y nota media igual o superior a 5.
- **Sin beca:** no se cumple ninguna de las condiciones anteriores.

## 5. Decisiones de diseño

- Se separa la lógica de negocio de la interfaz de usuario para facilitar la mantenibilidad y la testabilidad.
- Los datos del estudiante se encapsulan mediante un record de Java.
- Las validaciones se realizan en el constructor de Estudiante.
- La nota media debe estar comprendida entre 0 y 10.
- Se establece una precisión prevista de una cifra decimal para la nota media, utilizando una tolerancia numérica para evitar problemas de representación en coma flotante.
- La renta familiar y la distancia al campus deben ser valores finitos y no negativos.
- El grado de discapacidad debe ser un entero comprendido entre 0 y 100.
- El número de hermanos debe ser un entero no negativo.
- No se permite pasar un estudiante nulo al gestor de becas.
- Los datos inválidos provocan una IllegalArgumentException.
- Se utilizan enumerados para representar los posibles resultados.
- Para evitar ambigüedades, se establece el siguiente orden de prioridad: Excelencia, Residencia, Familia Numerosa e Inclusión.
- Solo se asigna una beca por estudiante.
- Si no se cumple ninguna regla, se devuelve SIN_BECA.
- Se utiliza el punto como separador decimal en la entrada por consola.

## 6. Tecnologías utilizadas

- Java 17.
- Maven.
- Git.
- GitHub.

## 7. Compilación y ejecución

Compilar el proyecto:

    mvn clean compile

Ejecutar el programa:

    java -cp target/classes iso2.testing.p2.App

## 8. Control de versiones

La implementación del programa se encuentra en la rama develop.

Se ha comprobado la compilación correcta del proyecto mediante Maven y se han realizado comprobaciones manuales de los distintos tipos de becas y de la validación de datos.

El diseño teórico de los casos de prueba se documenta mediante un PDF y un fichero CSV complementario.

La implementación de las pruebas unitarias con JUnit se realizará en una rama hotfix por la pareja encargada de las pruebas de laboratorio.

Los informes de ejecución y cobertura se generarán mediante Maven Surefire y JaCoCo, respectivamente, y se incorporarán al repositorio y se enlazarán desde la wiki del proyecto una vez finalizada la fase de laboratorio.