# AquaSur | Sistema de gestión de lavandería

Con AquaSur puedes registrar clientes y órdenes de lavandería, calcular cuánto cobrar y llevar el control de las entregas.  
Es el proyecto de Axel Chávez y Cristóbal Alonso Zamorano Contreras para Desarrollo Orientado a Objetos (DSY1102) en Duoc UC.

## 1. Requisitos

- JDK 21 recomendado (el código se compila para Java 17).
- Maven e IntelliJ IDEA con soporte Maven. Maven descarga JavaFX 21.0.2 y MySQL Connector/J 8.4.0.
- MySQL 8.x iniciado (puerto 3306 por defecto). Requiere acceso a Maven Central la primera vez.
- Scene Builder para visualizar y editar los FXML. No es necesario para ejecutar.

## 2. Preparar MySQL

1. Iniciar el servidor MySQL.
2. Abrir MySQL Workbench, phpMyAdmin si se dispone de él, o la consola MySQL.
3. Ejecutar **database/aquasur.sql** completo. Crea la base `aquasur_db` y las cuatro tablas. No borra datos existentes.
4. Opcional: ejecutar **database/datos_prueba_opcional.sql** para cargar dos clientes y dos órdenes ficticias.
5. Copiar `db.properties.example` como `db.properties` en la raíz (junto al pom.xml). Ajustar usuario, contraseña y puerto. Si no se crea el archivo, se usa localhost:3306, root y contraseña vacía, tal como el ejemplo de clase. Si el usuario root tiene clave, es obligatorio configurarla.
6. No subir el archivo `db.properties` a Git ni incluir credenciales reales en el ZIP. Se excluye mediante .gitignore.

## 3. Abrir y ejecutar en IntelliJ

1. Clonar el repositorio o descomprimir el ZIP de entrega.
2. Abrir IntelliJ > File > Open > seleccionar la carpeta AquaSur (la que contiene pom.xml).
3. Cargar el proyecto Maven y esperar que termine la descarga de dependencias.
4. En File > Project Structure seleccionar JDK 21.
5. En Maven (panel lateral): Lifecycle > compile. Si no aparece, usar Reload All Maven Projects.
6. En Maven > Plugins > javafx > javafx:run. También se puede usar la terminal integrada, desde la raíz:
   ```bash
   mvn clean javafx:run
   ```
   La ejecución mediante el plugin configura el module-path automáticamente.
7. Abrir `PruebaConexion.java` para comprobar la conexión desde IntelliJ si es necesario.

Si se usa el botón Run de IntelliJ directamente, ejecutar Launcher.java con el JDK configurado y dependencias Maven cargadas. Si indica que faltan componentes de JavaFX, usar el objetivo javafx:run.

## 4. Editar en Scene Builder

Los cuatro FXML se encuentran en `src/main/resources/cl/duoc/aquasur/view/`:
- principal.fxml: menú y contenedor principal.
- clientes.fxml: tabla y formulario de clientes.
- ordenes.fxml: tabla, filtros, resumen y acciones.
- orden-formulario.fxml: ventana secundaria de creación y edición.

En IntelliJ, clic derecho sobre un archivo FXML > Open in Scene Builder (configurar la ruta al ejecutable en Settings > Languages & Frameworks > JavaFX si es necesario). No cambiar los fx:id ni onAction sin actualizar el controlador Java correspondiente.

## 5. Arquitectura y decisiones de diseño

```
FXML -> Controller -> Repository -> interfaz DAO -> DAO concreto -> Conexion -> MySQL
                  \-----------> Modelo (objetos y reglas)
MySQL -> DAO -> Repository -> List -> ObservableList -> TableView
```

- Cliente: RUT inmutable, nombres, apellidos, teléfono y correo. El RUT se valida por patrón, sin verificar dígito. k se transforma en K.
- OrdenServicio: clase abstracta con código, cliente, fecha, modalidad y estado. Implementa ICalculable. LavadoPorPeso y LavadoEnSeco especializan el cálculo base mediante @Override.
- Las tarifas, descuento, recargo y valor final se calculan en el modelo, no en SQL ni en el controlador. BigDecimal evita errores decimales; solo el valor final se redondea al peso entero.
- Cada orden tiene un único subtipo. El código se escribe manualmente y se normaliza a mayúsculas. El estado solo cambia de PENDIENTE a ENTREGADA.
- Los controladores validan conversiones de campos y selecciones con ayuda del modelo, ejecutan métodos del Repository y actualizan la tabla.
- Los Repository dependen de interfaces DAO e implementan restricciones antes de persistir.
- DAO: PreparedStatement, ResultSet, try-with-resources; operaciones sobre ordenes + detalle usan una transacción de JDBC para evitar inserciones parciales.
- FK de cliente con RESTRICT impide eliminar un cliente con órdenes, y CASCADE en los detalles permite limpiar el subtipo al eliminar una orden pendiente.
- Por diseño no se almacena el valor final duplicado: se obtiene a partir de datos de servicio y tarifas fijas del enunciado. Si las tarifas cambiasen en otro caso de negocio, se necesitaría guardar la tarifa histórica de cada orden.
- MER: tablas CLIENTES, ORDENES, LAVADO_PESO y LAVADO_SECO. Cada fila de detalle tiene PK/FK código. La aplicación garantiza que solo haya un detalle por registro según el tipo. La relación cliente / órdenes es uno a muchos. Los atributos no clave dependen de su clave y no se repite el contacto del cliente en cada orden.
- DECIMAL(18,6) admite 12 dígitos enteros y 6 decimales. Los estados y categorías se representan con enum en Java y MySQL. No se exige formato específico de teléfono, así que solo se verifica que no esté vacío y que quepa en su columna.

## 6. Casos a verificar en el computador de entrega

| Prueba | Resultado esperado |
|---|---|
| Registrar cliente 12345678-k | Se guarda 12345678-K |
| Registrar nuevamente igual RUT | Error de duplicado |
| RUT con puntos o espacios, correo sin @ | Error de validación |
| Modificar cliente existente | RUT bloqueado, demás campos editables |
| Registrar peso 4,5 kg normal | $15.750 |
| Registrar 10 kg exprés | base $35.000, descuento $3.500, recargo $6.300, final $37.800 |
| Lavado en seco, 6 chaquetas exprés | $32.400 |
| Peso menor a 1 o cantidad no entera | Error; no se graba |
| Cancelar un formulario | No se alteran datos |
| Editar una orden pendiente | Código, fecha y tipo no cambian |
| Filtrar por cliente y por estado simultáneamente | Se actualizan tabla, cantidad y suma |
| Filtrar texto inexistente | Cantidad 0 y suma $0 |
| Eliminar cliente con órdenes | Bloqueado |
| Entregar una orden | Confirmación; pasa a Entregada |
| Seleccionar orden entregada | Solo consulta, restantes acciones deshabilitadas |
| Cerrar y reabrir la aplicación | Los registros siguen en MySQL |
| Desconectar MySQL y actualizar | Alerta de error, sin cierre inesperado |

## 7. Ejecutar las pruebas manuales

Desde PowerShell, en la carpeta que contiene `pom.xml`, con el JDK y Maven en PATH:

```powershell
mvn clean compile
New-Item -ItemType Directory -Force target/test-manual | Out-Null
javac -encoding UTF-8 -cp target/classes -d target/test-manual tests/PruebasModelo.java tests/PruebasRepositorios.java
java -cp "target/classes;target/test-manual" PruebasModelo
java -cp "target/classes;target/test-manual" PruebasRepositorios
```

Estas clases tienen su propio método `main` y no necesitan un servidor de base de datos.
Las pruebas del repositorio usan dobles de prueba.

### Verificación del 16/12/2026

- Windows, Temurin JDK 25.0.5, Maven 3.9.16 y JavaFX 21.0.2. Maven compiló las 27 fuentes para Java 17.
- Aprobaron 38 comprobaciones del modelo y 13 de los repositorios. Se incluyeron pesos a ambos lados del umbral de descuento, límites de precisión y normalización del código.
- En una instancia aislada de MariaDB 10.11.19 se ejecutó el script `database/aquasur.sql` y se cargaron datos ficticios. Con JavaFX se cargaron las cuatro vistas y se verificó la lectura de órdenes, el orden de $7.000, $15.750 y $37.800 en ambos sentidos, el formato de moneda y el filtro de estado.
- Se comprobó que los textos de los selectores de estado, cliente, tipo, modalidad y categoría quedaran dentro de sus controles en la verificación de diseño de JavaFX. Queda pendiente ejecutar las pruebas de integración en un servidor MySQL 8 independiente.

## 8. Repositorio y entrega

El proyecto está publicado en [AquaSur-DSY1102](https://github.com/Axelchavez2002/AquaSur-DSY1102).
La rama `desarrollo` reúne los cambios para revisión, `mejora/cristobal` contiene estos ajustes y `main` recibe la versión integrada para la entrega.

El ZIP de entrega debe incluir el proyecto, los scripts SQL y los modelos lógico y relacional con las carpetas asociadas. Excluir `target/`, la configuración local y cualquier credencial real. Adjuntar también la URL del repositorio en AVA y verificar el acceso del docente.
