# SimOS

## Descripción general

SimOS es un simulador de consola desarrollado en Java que representa la administración de recursos de un sistema operativo: planificación de CPU, concurrencia, memoria, almacenamiento y seguridad. Es un proyecto académico de la asignatura de Sistemas Operativos (Ingeniería de Sistemas).

Toda la interacción se realiza por consola (`System.out` / `Scanner`) y el proyecto no usa frameworks ni librerías externas: solo el JDK estándar.

## Objetivo

Permitir que los estudiantes comparen algoritmos clásicos de sistemas operativos con datos de prueba conocidos, observen sus métricas y sustenten los resultados (por ejemplo, tiempos de espera/retorno y diagramas de Gantt) ante el docente.

## Problema que busca solucionar

Los conceptos de planificación, sincronización, paginación y planificación de disco suelen verse de forma teórica. SimOS ofrece una implementación ejecutable y auditable (con bitácora) para:

- Comparar el comportamiento de algoritmos con la misma entrada.
- Verificar cálculos manuales contra la salida del programa.
- Evidenciar problemas reales de concurrencia (condición de carrera) y su corrección con sincronización.

## Funcionalidades principales

### Implementadas

- **Inicio de sesión y control de acceso por rol**
  - Usuarios con rol `Administrador` o `Usuario`.
  - Contraseñas almacenadas como hash SHA-256 en `src/main/resources/usuarios.txt` (no en texto plano).
  - Máximo 3 intentos de login.
- **Bitácora de auditoría**
  - Registra fecha/hora, usuario, acción y resultado (`PERMITIDO`/`DENEGADO`).
  - Se guarda en `bitacora.txt` en la raíz del proyecto (archivo generado en ejecución, ignorado por Git).
- **Módulo 1 — Planificación de CPU**
  - Algoritmos: FCFS y Round Robin (quantum configurable).
  - Entrada de procesos por teclado o desde `src/main/resources/procesos.txt`.
  - Muestra diagrama de Gantt, tabla (llegada, ráfaga, fin, retorno, espera) y promedio de espera.
  - Conclusión automática indicando qué algoritmo tuvo menor promedio de espera para los datos ingresados.
- **Módulo 2 — Concurrencia y sincronización**
  - Demostración de condición de carrera: varios hilos incrementan un contador compartido sin sincronización.
  - Versión corregida con sincronización (`synchronized`).
  - Simulación Productor–Consumidor con buffer de tamaño fijo (5) usando `Semaphore`.
- **Módulo 5 — Seguridad y protección**
  - Listado de usuarios registrados (sin mostrar hashes/claves).
  - Consulta de los últimos 20 registros de la bitácora.

### Implementados e integrados en el menú principal

- **Módulo 3 — Memoria (paginación):** algoritmos FIFO y LRU.
- **Módulo 4 — Almacenamiento (planificación de disco):** algoritmos FCFS, SSTF y SCAN.

### Pendientes

- Pruebas automatizadas (no hay suite de pruebas en el repositorio).

## Tecnologías y herramientas utilizadas

- **Lenguaje:** Java 17 (JDK 17).
- **Build:** Maven (configurado en `pom.xml`).
- **Dependencias externas:** ninguna; solo JDK estándar (`java.util`, `java.util.concurrent`, `java.nio`, `java.security`, `java.time`).
- **Interfaz:** consola de texto.

## Requisitos previos

- JDK 17 o superior instalado (`java -version`).
- Maven 3.8 o superior instalado (`mvn -v`).
- Un sistema operativo con consola (Windows, Linux o macOS). El proyecto se probó en Windows con PowerShell/Git Bash.

> Nota: en este entorno de desarrollo se usó el Maven cacheado por el wrapper en `~/.m2/wrapper/dists/apache-maven-3.10.0/.../bin/mvn.cmd`; si `mvn` está en el PATH se puede usar directamente.

## Instalación

1. Clonar o descargar el repositorio:
   ```bash
   git clone <URL-del-repositorio>
   cd SimOS_SistemasOperativos
   ```
2. Compilar:
   ```bash
   mvn -q clean compile
   ```

No se requieren variables de entorno ni instalación de dependencias adicionales.

## Configuración necesaria

- **Usuarios iniciales:** definidos en `src/main/resources/usuarios.txt` con el formato:
  ```text
  usuario;hashSHA256;rol
  ```
  Usuarios incluidos por defecto:

  | Usuario | Clave | Rol |
  |---------|-------|-----|
  | `admin` | `admin123` | Administrador |
  | `usuario` | `usuario123` | Usuario |

- **Procesos de CPU de ejemplo:** `src/main/resources/procesos.txt` (formato `nombre;llegada;rafaga`; líneas vacías y las que empiezan con `#` se ignoran).
- **Bitácora:** se crea automáticamente como `bitacora.txt` en el directorio donde se ejecuta el programa. No requiere configuración previa.

No hay archivos de configuración sensibles adicionales.

## Instrucciones para ejecutar el proyecto

Desde la raíz del proyecto:

```bash
# Compilar
mvn -q clean compile

# Ejecutar
mvn -q exec:java -Dexec.mainClass=simos.Main

# Empaquetar JAR
mvn -q clean package

# Ejecutar el JAR generado
java -jar target/simos.jar
```

En Windows PowerShell, los comandos son los mismos. Si `mvn` no está en el PATH, use la ruta completa a `mvn.cmd`.

## Estructura de carpetas y archivos

```text
SimOS_SistemasOperativos/
├── pom.xml                          # Configuración Maven (Java 17, plugins compiler/jar/exec)
├── README.md                        # Este archivo
├── .gitignore                       # Ignora target/, bitacora.txt, .class, IDEs
├── docs/
│   └── casos_prueba.md              # Casos de prueba manuales y datos esperados
├── src/
│   └── main/
│       ├── java/
│       │   └── simos/
│       │       ├── Main.java                 # Punto de entrada: login, menú, control de permisos
│       │       ├── cpu/
│       │       │   ├── ModuloCPU.java        # Menú del módulo de CPU
│       │       │   ├── PlanificadorCPU.java  # Algoritmos FCFS y Round Robin
│       │       │   ├── Proceso.java          # Modelo de proceso (nombre, llegada, ráfaga)
│       │       │   ├── ResultadoCPU.java     # Resultado: Gantt, tabla y promedio de espera
│       │       │   └── LectorProcesos.java   # Carga procesos por teclado o desde archivo
│       │       ├── concurrencia/
│       │       │   ├── ModuloConcurrencia.java   # Menú del módulo de concurrencia
│       │       │   ├── ContadorCompartido.java   # Demo condición de carrera con/sin sincronización
│       │       │   ├── BufferCompartido.java      # Buffer fijo (5) con semáforos
│       │       │   ├── Productor.java            # Hilo productor
│       │       │   └── Consumidor.java           # Hilo consumidor
│       │       └── seguridad/
│       │           ├── ModuloSeguridad.java  # Menú: listar usuarios y consultar bitácora
│       │           ├── GestorUsuarios.java   # Carga y autentica usuarios desde recursos
│       │           ├── Usuario.java          # Modelo de usuario (nombre, hash, rol)
│       │           ├── Rol.java              # Roles y sus permisos
│       │           ├── Permiso.java          # Enum de permisos por módulo
│       │           ├── Bitacora.java         # Registro append-only de acciones
│       │           └── HashSHA256.java       # Utilidad de hash SHA-256
│       └── resources/
│           ├── usuarios.txt                 # Usuarios iniciales (usuario;hash;rol)
│           └── procesos.txt                 # Procesos de ejemplo para CPU
└── bitacora.txt                     # (generado en ejecución; no versionado)
```

## Descripción de los módulos principales

### `simos.Main`
Punto de entrada. Muestra el login (máximo 3 intentos), valida credenciales con `GestorUsuarios`, registra en bitácora y presenta el menú principal. Antes de abrir cada módulo verifica el permiso del rol; si se deniega, lo registra y no ejecuta el módulo.

### `simos.seguridad`
Implementa autenticación, roles/permisos y auditoría. `GestorUsuarios` lee `usuarios.txt` del classpath. `HashSHA256` calcula el hash de la clave ingresada para compararla con la almacenada. `Bitacora` escribe líneas en formato `fecha/hora;usuario;acción;resultado` usando escritura sincronizada.

### `simos.cpu`
Implementa FCFS y Round Robin. `PlanificadorCPU` calcula los resultados sin imprimir (devuelve `ResultadoCPU`), lo que separa el cálculo de la presentación. `LectorProcesos` carga procesos desde teclado o desde `procesos.txt`. `ModuloCPU` imprime Gantt, tabla y comparación de promedios.

Reglas de negocio aplicadas:
- Retorno = fin - llegada.
- Espera = retorno - ráfaga.
- Round Robin: el quantum se consume por turno; si quedan <= quantum unidades, el proceso termina en ese turno. Las llegadas ocurridas durante el quantum se encolan antes de reencolar el proceso desalojado.

### `simos.concurrencia`
`ContadorCompartido` ejecuta dos demostraciones: una sin sincronización (condición de carrera sobre una variable estática compartida) y otra protegida con `synchronized`. `BufferCompartido` implementa un buffer de capacidad fija (5) con tres semáforos (`espaciosDisponibles`, `elementosDisponibles`, `mutex`). `Productor` y `Consumidor` son hilos que usan el buffer.

> Nota: la condición de carrera es no determinista; según la planificación del SO/JVM, una ejecución sin sincronización puede o no perder incrementos en una corrida puntual. El objetivo pedagógico es mostrar el acceso concurrente no protegido frente al protegido.

## Ejemplos de uso

### 1) Iniciar sesión como administrador

```text
Usuario: admin
Clave: admin123
```

Resultado esperado: acceso al menú principal con rol Administrador.

### 2) Comparar FCFS vs Round Robin (caso de prueba documentado)

- Entrar como `admin`.
- Opción `1` (Planificación de CPU).
- Opción `2` (Leer procesos desde `procesos.txt`).
- Quantum: `3`.

Datos cargados (`procesos.txt`): `P1(0,8), P2(1,4), P3(2,9), P4(3,5), P5(6,2)`.

Resultados esperados (verificados):
- FCFS: promedio de espera `11.00`.
- Round Robin (q=3): promedio de espera `14.20`.
- Gantt RR: `| P1 | P2 | P3 | P4 | P1 | P5 | P2 | P3 | P4 | P1 | P3 |`.

### 3) Verificar control de permisos

- Iniciar sesión como `usuario` / `usuario123`.
- Elegir opción `5` (Seguridad).
- Resultado esperado: acceso denegado y registro en `bitacora.txt` con `ABRIR MÓDULO 5 - SEGURIDAD;DENEGADO`.

### 4) Concurrencia

- Opción `2` (Concurrencia).
- Opción `1` (contador sin sincronización) u opción `2` (con sincronización): indicar hilos e incrementos (por ejemplo 10 y 1000).
- Opción `3` (Productor–Consumidor): indicar cantidad de elementos a procesar.

## Estado actual del proyecto

**Estado:** en desarrollo (fase académica).

- **Completado:** base Maven, login, roles/permisos, bitácora, módulos de Seguridad, CPU (FCFS/RR), Concurrencia (contador + productor-consumidor), Memoria (FIFO/LRU) y Almacenamiento (FCFS/SSTF/SCAN), integrados en el menú principal.
- **Pendiente:** pruebas automatizadas y evidencia/casos de prueba calculados a mano para memoria y disco.
- **Verificación realizada en esta revisión:** `mvn clean compile` y `mvn test` (sin tests definidos) ejecutan sin errores; se ejecutó el caso de CPU documentado y coincidió con los valores esperados; se verificó login y denegación de permiso por rol; se verificó la apertura del módulo de Concurrencia desde el menú.

## Equipo y distribución de módulos

| Integrante | Módulo(s) a cargo |
|---|---|
| Mónica Ortiz | Módulo 1: Planificación de CPU; Módulo 5: Seguridad y Protección |
| Cristian Bermeo | Módulo 2: Concurrencia y Sincronización |
| Jhovanny Rodríguez | Módulo 3: Paginación |
| Juan Esteban Aguilar | Módulo 4: Almacenamiento |
