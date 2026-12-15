# Informe final de testing del P2

## Objetivo y alcance

Las pruebas verifican la asignación de becas universitarias, la prioridad cuando coinciden varias reglas y el rechazo de entradas no válidas. Abarcan el constructor de `Estudiante`, el método `GestorBecas.calcularBeca` y tres escenarios de la aplicación de consola. Los valores de `TipoBeca` se comprueban al comparar el resultado del gestor con la constante esperada.

Versión del proyecto **1.0.1**.

## Entorno y ejecución de referencia

| Componente | Versión o configuración |
|---|---|
| Sistema operativo | Windows 11 de 64 bits |
| JDK de ejecución | Oracle JDK 25.0.3 |
| Versión de compilación | Java 17, mediante `--release 17` |
| Apache Maven | 3.10.0 |
| JUnit Jupiter | 6.1.3 |
| Maven Surefire y Surefire Report Plugin | 3.5.6 |
| JaCoCo Maven Plugin | 0.8.16 |

La ejecución definitiva de `mvn clean verify` se completó el **14 de diciembre de 2026 a las 18:44:00**, hora peninsular española, en la rama `hotfix/pruebas-junit`. Maven registró **24,665 s** y terminó con `BUILD SUCCESS`. Surefire registró **8,398 s** para la clase que comprueba el apartado 5.

## Estrategias, correspondencia con el estudio y distribución JUnit

Los apartados 1 a 3 del estudio teórico describen el pseudocódigo, las unidades y las entradas de referencia. El apartado 4 define clases de equivalencia, valores límite y conjeturas de errores, incluida la nota especial `8.4000000005`. El apartado 10 compara las estrategias y sus objetivos teóricos. La correspondencia con la suite ejecutada se recoge a continuación.

| Apartado del estudio | Estrategia o alcance | Clase JUnit | Pruebas y evidencia XML |
|---|---|---|---:|
| 5 | Producto cartesiano de los valores del apartado 4 y caso nulo independiente | `MaximasCombinacionesTest` | [2](informes/surefire/xml/TEST-iso2.testing.p2.MaximasCombinacionesTest.xml) |
| 6 | Each Use, con los 97 valores seleccionados y el caso nulo | `EachUseTest` | [32](informes/surefire/xml/TEST-iso2.testing.p2.EachUseTest.xml) |
| 7 | Pairwise, con 3.619 pares generales y 1.605 pares admitidos | `PairwiseTest` | [863](informes/surefire/xml/TEST-iso2.testing.p2.PairwiseTest.xml) |
| 8 | Cobertura de decisiones, con resultados verdaderos y falsos | `DecisionesTest` | [12](informes/surefire/xml/TEST-iso2.testing.p2.DecisionesTest.xml) |
| 9 | MC/DC, con los casos que comprueban la influencia independiente de cada condición | `McdcTest` | [27](informes/surefire/xml/TEST-iso2.testing.p2.McdcTest.xml) |
| Anexo | Prioridad cuando se cumplen varias reglas de beca | `PrioridadTest` | [7](informes/surefire/xml/TEST-iso2.testing.p2.PrioridadTest.xml) |
| Anexo | Validación de datos incorrectos de forma aislada | `ValidacionAisladaTest` | [32](informes/surefire/xml/TEST-iso2.testing.p2.ValidacionAisladaTest.xml) |
| Anexo | Consola, con asignación correcta, formato inválido y datos rechazados | `AppTest` | [3](informes/surefire/xml/TEST-iso2.testing.p2.AppTest.xml) |
| | **Total** | | **978** |

### Trazabilidad de los 973 casos del CSV

El [CSV definitivo](src/test/resources/P2-casos-de-prueba.csv) contiene los datos, el código esperado y la unidad de cada prueba. Las seis clases parametrizadas usan `@MethodSource` y un lector compartido que conserva los identificadores, admite el BOM de UTF-8 y respeta los campos vacíos, los valores no finitos y la precisión numérica. Se ejecuta una invocación por fila.

| Estrategia | Identificadores | Invocaciones |
|---|---|---:|
| Each Use | `EU00`–`EU31` | 32 |
| Pairwise | `PW000`–`PW862` | 863 |
| Decisiones | `CD01`–`CD12` | 12 |
| MC/DC | `M01`–`M27` | 27 |
| Prioridad | `A01`–`A07` | 7 |
| Validación aislada | `VA01`–`VA32` | 32 |
| **Total** | | **973** |

El oráculo traduce el código esperado de cada fila a una constante de `TipoBeca` o a una excepción de tipo exacto `IllegalArgumentException` con su mensaje. La prueba comprueba la excepción en la unidad indicada. Los XML conservan el identificador, la estrategia y el código esperado de cada caso en `system-out`. Los 973 registros coinciden con el CSV.

## Apartado 5. Máximo número de combinaciones

El producto de los valores seleccionados para nota, renta, distancia, discapacidad y hermanos es **31 × 25 × 14 × 17 × 10 = 1.844.500**. El producto de los valores admitidos por el constructor es **21 × 19 × 8 × 10 × 7 = 223.440**. Los bucles comprobaron todas las combinaciones y contabilizaron **1.621.060 rechazos** del constructor.

La segunda prueba JUnit de la clase comprueba `calcularBeca(null)`, que produce `E0`. La clase realiza **1.844.501 comprobaciones** en total y figura como **2 pruebas JUnit** en Surefire. El oráculo usa las tablas de valores compatibles con cada beca, el orden de prioridad y el primer error de validación descritos en el PDF. Las clases de producción proporcionan el resultado observado en cada combinación.

| Beca obtenida | Casos admitidos | Código y motivo del rechazo | Casos rechazados |
|---|---:|---|---:|
| `EXCELENCIA` | 42.000 | `E1` · nota fuera de rango o no finita | 535.500 |
| `RESIDENCIA` | 10.500 | `E2` · precisión de la nota | 59.500 |
| `FAMILIA_NUMEROSA` | 14.600 | `E3` · renta inválida | 299.880 |
| `INCLUSION` | 51.570 | `E4` · distancia inválida | 406.980 |
| `SIN_BECA` | 104.770 | `E5` · discapacidad inválida | 223.440 |
| | | `E6` · número de hermanos inválido | 95.760 |
| **Total** | **223.440** | **Total del constructor** | **1.621.060** |

`E0` se contabiliza aparte con **1 caso**. El desglose completo queda registrado en el [XML de Máximas Combinaciones](informes/surefire/xml/TEST-iso2.testing.p2.MaximasCombinacionesTest.xml).

## Resultados de Surefire y JaCoCo

Surefire registró **978 pruebas aprobadas, 0 fallos, 0 errores y 0 omitidas**. Su [informe HTML](informes/surefire/surefire.html) muestra el resumen y las pruebas por clase. En el HTML las invocaciones parametrizadas se identifican por índice. La correspondencia con los identificadores del CSV y el resumen del apartado 5 están en los XML, porque el HTML omite la salida capturada de las pruebas.

| Clase | Líneas cubiertas | Cobertura de líneas | Ramas cubiertas | Cobertura de ramas |
|---|---:|---:|---:|---:|
| `Estudiante` | 15/15 | 100 % | 22/22 | 100 % |
| `GestorBecas` | 15/15 | 100 % | 24/24 | 100 % |
| `TipoBeca` | 6/6 | 100 % | 0/0 | Sin ramas medibles |
| `App` | 22/23 | 95,65 % | 0/0 | Sin ramas medibles |
| **Global** | **58/59** | **98,31 %** | **46/46** | **100 %** |

La única línea sin cubrir es la [declaración de `App`](src/main/java/iso2/testing/p2/App.java#L7). JaCoCo atribuye a esa línea el constructor implícito. La aplicación se ejecuta mediante el método estático `App.main`, y las pruebas de consola verifican su comportamiento a través de ese punto de entrada.

El [informe HTML de JaCoCo](informes/jacoco/index.html) permite navegar por la cobertura de cada clase. Sus datos también están disponibles en [XML](informes/jacoco/jacoco.xml) y [CSV](informes/jacoco/jacoco.csv). La cobertura de ramas de JaCoCo mide las ramas del código compilado. Los apartados 8 y 9 del estudio documentan el diseño y los criterios teóricos de decisiones y MC/DC.

JaCoCo registró **273 de 276 instrucciones cubiertas (98,91 %)**.

El [POM](pom.xml) ejecuta `jacoco:check` durante `verify` sobre el proyecto completo (`BUNDLE`). Exige un mínimo de **80 %** para líneas y otro de **80 %** para ramas mediante `COVEREDRATIO`. Con `haltOnFailure=true`, incumplir cualquiera de los dos límites hace fallar la compilación. Ambos se superaron. La cobertura de instrucciones es informativa.

## Reproducción de la ejecución y los informes

Ejecuta `mvn clean verify` desde la raíz. Surefire escribe los XML en `target/surefire-reports/`. Durante `verify`, el objetivo `report-only` genera `target/reports/surefire.html` sin repetir las pruebas. JaCoCo genera `target/site/jacoco/index.html` y comprueba los dos límites.

Para actualizar las copias públicas, conserva los recursos de ambos informes HTML en `informes/surefire/` e `informes/jacoco/`. En los ocho XML de `informes/surefire/xml/`, vacía el bloque `properties` para excluir las propiedades locales de la JVM. Sustituye el identificador de sesión por `P2-verify` en `jacoco.xml` y `jacoco-sessions.html`. Estas medidas conservan los resultados y la salida de las pruebas.

## Caso exploratorio pendiente

El anexo del PDF identifica la entrada vacía o el fin de fichero antes de introducir todos los datos. En este escenario, `Scanner` puede lanzar `NoSuchElementException`, que queda fuera de las excepciones tratadas por `App.main`. El caso está pendiente de exploración y queda fuera de las 978 pruebas registradas.

## Conclusiones

La ejecución definitiva pasó todas las pruebas, confirmó las cardinalidades del estudio teórico y superó el mínimo obligatorio de cobertura. Los XML permiten seguir cada caso del CSV hasta su invocación JUnit y revisar los recuentos del apartado 5. El fin de entrada en la consola queda como caso exploratorio de robustez pendiente.
