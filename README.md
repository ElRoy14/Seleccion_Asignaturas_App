# Selección de asignaturas

App Android (Kotlin + Jetpack Compose) para consultar el catálogo de asignaturas, ver cuáles
están disponibles o bloqueadas y por qué, inscribir y retirar asignaturas, registrar las ya
aprobadas, y mantener el catálogo: agregar, editar y eliminar asignaturas (teóricas o
laboratorios, con prerrequisitos, correquisitos y horario).

El catálogo y la selección del estudiante se guardan en **Room**: sobreviven a cerrar la app.

## Arquitectura

Tres capas con dependencias en una sola dirección, y **MVVM** en la capa de interfaz:

```text
ui  ──►  domain  ◄──  data
```

- **domain** — Kotlin puro: modelo, reglas académicas, interfaces de repositorio y casos de
  uso. No importa nada de Android, de Room, de `data` ni de `ui`.
- **data** — implementa las interfaces de `domain` con Room. Las entidades de Room no salen
  de esta capa: los mapeadores las convierten en modelos de dominio.
- **ui** — pantallas Compose y un `ViewModel` por pantalla. Cada `ViewModel` llama a casos
  de uso y expone su estado; la pantalla lo dibuja y le avisa de los eventos.
- **di** — `ContenedorDeDependencias`, inyección manual. Es el único lugar que conoce las
  clases concretas de `data`.

```text
app/src/main/java/academia/
├── AplicacionSeleccion.kt        Application: crea el contenedor y siembra el catálogo
├── MainActivity.kt
├── di/ContenedorDeDependencias.kt
├── domain/
│   ├── modelo/                   Asignatura (Teorica | Laboratorio), Bloque, EstadoAcademico,
│   │                             MotivoDeBloqueo, Resultado, Disponibilidad, DetalleAsignatura, Cupos
│   ├── reglas/                   ReglasDeSeleccion (cada regla es una Regla<Asignatura, motivo>),
│   │                             Dependencias (quién depende de quién, ciclos)
│   ├── repositorio/              AsignaturaRepository, EstadoAcademicoRepository, CuposRepository
│   └── casodeuso/                ObservarCatalogo, ObservarCupos, ObservarDisponibilidadConCupos,
│                                 ObservarDetalle, InscribirAsignatura, RetirarAsignatura,
│                                 AprobarAsignatura, QuitarAprobada, CrearAsignatura,
│                                 EditarAsignatura, EliminarAsignatura
├── data/
│   ├── local/                    BaseDeDatosAcademica, entidades, DAOs, Convertidores, Migraciones
│   ├── remoto/CuposFijos.kt      capacidad fija por asignatura; libres = capacidad − inscritos
│   ├── mapeo/Mapeadores.kt       Entity ⇄ modelo de dominio
│   ├── repositorio/              AsignaturaRepositoryRoom, EstadoAcademicoRepositoryRoom
│   └── semilla/CatalogoInicial.kt    las 9 asignaturas con que arranca la BD
└── ui/
    ├── AppSeleccion.kt           NavHost: une cada ruta con su ViewModel
    ├── tema/Tema.kt              colores propios, claro y oscuro
    ├── comun/Textos.kt           motivos, horarios y créditos a texto; búsqueda sin tildes
    ├── lista/                    ListaAsignaturasScreen, ListaViewModel, ListaUiState
    ├── detalle/                  DetalleAsignaturaScreen, DetalleViewModel, DetalleUiState
    └── nueva/                    formulario para crear y editar (Screen, ViewModel, UiState)
app/src/main/res/                 ícono adaptativo de la app
app/schemas/                      esquema exportado de Room (versionado)
libreria/                         módulo Kotlin puro: Catalogo<out T>, Regla<in T, out M>
```

### `:libreria`

Módulo Kotlin sin Android, reutilizable fuera de esta app. Solo lo usa `domain`.

- `Catalogo<out T>` — colección de solo lectura, covariante: un `Catalogo<Int>` sirve donde
  se pide un `Catalogo<Number>`. Operaciones `transformar`, `filtrar`, `acumular`, `buscar`
  y `reducir`.
- `Regla<in T, out M>` — comprueba un valor y devuelve `Veredicto.Cumple` o
  `Veredicto.NoCumple(motivo)`. `evaluarTodas` compone una lista de reglas y acumula los
  motivos de las que fallan.
- `ordenado()` (solo para elementos `Comparable`) y `deTipo<R>()` (filtra por subtipo con
  `reified`).

### Cómo fluye un dato: inscribir una asignatura

1. En el detalle, el estudiante pulsa **Inscribir**. La pantalla llama a `DetalleViewModel.inscribir()`.
2. El `ViewModel` lanza el caso de uso `InscribirAsignatura` en `viewModelScope`.
3. El caso de uso lee catálogo y estado, aplica `motivosDeBloqueo` y, solo si no hay
   motivos, guarda con `EstadoAcademicoRepository.seleccionar()`. Si los hay, devuelve
   `Resultado.Fallo` con los motivos.
4. `EstadoAcademicoRepositoryRoom` escribe la fila en `estado_asignatura`.
5. Room emite el cambio por su `Flow`; `ObservarDetalle` y `ObservarDisponibilidadConCupos`
   recalculan y los `StateFlow` de los `ViewModel` actualizan ambas pantallas sin que nadie
   las "refresque".

### Cupos

La lista y el detalle muestran cuántos cupos libres le quedan a cada asignatura, y una
asignatura sin cupos queda bloqueada con el motivo "Sin cupos".

Los cupos vienen de `CuposFijos`: cada asignatura tiene una capacidad fija (25 para las
creadas desde la app) y los libres solo cambian con lo que hace el estudiante: inscribir
ocupa uno y retirar lo devuelve. Se calculan a partir de Room, así que no cambian solos y
se mantienen al cerrar la app.

`CuposRepository` está pensado para poder cambiar `CuposFijos` por una fuente remota real.
Por eso `ObservarCupos` ya tolera fallos (`FalloDeCupos`), y `ObservarDisponibilidadConCupos`
lo junta con Room:

```text
Room (catálogo) ───────────────────────────────────────────────────┐
Room (estado) ─────────────────────────────────────────────────────┼─ combine ─► ListaViewModel (stateIn)
cupos ─► filter (vacío) ─► map ─► retryWhen (3 seguidos) ─► catch ─┘
         └──────────────────── ObservarCupos ───────────────────┘
```

- **`combine`**, no `zip`: emite con el último valor de cada fuente en cuanto cualquiera
  cambia; `zip` esperaría a que cambien las dos.
- **`retryWhen`** reintenta solo `FalloDeCupos`, con 2 s de espera, hasta 3 fallos
  seguidos. El contador vuelve a cero con cada dato bueno.
- **`catch`** va después del reintento y solo en la rama de cupos: si se agotan los
  reintentos, los cupos pasan a `NoDisponibles` y la lista sigue reaccionando a Room.
- **`stateIn(WhileSubscribed(5_000))`** en el `ViewModel`: la pantalla siempre tiene un valor
  actual y una rotación no reinicia la fuente.

### Persistencia

| Tabla | Contenido |
|---|---|
| `asignaturas` | código (PK), nombre, créditos, prerrequisitos, correquisitos, horario y tipo (`TEORICA` o `LABORATORIO`). Las listas se guardan como texto con `Convertidores` |
| `estado_asignatura` | código (PK) y tipo (`APROBADA` o `SELECCIONADA`) |

Al primer arranque, `AplicacionSeleccion` inserta `CatalogoInicial` si la tabla está vacía.

La base va por la **versión 2**. `MIGRACION_1_2` agrega la columna `tipo` sin borrar datos:
las filas existentes quedan como `TEORICA`, salvo los códigos que terminan en número
seguido de L (FIS101L), que pasan a `LABORATORIO`. Los esquemas exportados están en
`app/schemas/`.

## Reglas académicas

Una asignatura está disponible si no está aprobada ni seleccionada y además:

- sus **prerrequisitos** están aprobados;
- sus **correquisitos** están aprobados o seleccionados en el mismo período;
- su **horario** no choca con lo ya seleccionado;
- le queda al menos un **cupo** libre (si todavía no se conocen los cupos, no bloquea);
- sumada a lo ya inscrito no pasa de **20 créditos** por período
  (`CREDITOS_MAXIMOS_POR_PERIODO`). La lista muestra cuántos llevas inscritos.

Si no, aparece como bloqueada con sus `MotivoDeBloqueo`. FIS101L (correquisito de FIS101)
e INF202 (mismo horario que FIS101) sirven para verlo en la app.

Lo inscrito siempre cumple sus requisitos. Si un cambio deja una asignatura inscrita sin ellos
(retirar su correquisito, quitar de aprobadas su prerrequisito o editarla con requisitos
nuevos), se retira sola, en cadena, y el detalle avisa qué se retiró.

## Pantallas

- **Lista** — créditos inscritos, búsqueda por código o nombre (sin importar tildes ni
  mayúsculas) y secciones: inscritas, disponibles con sus cupos y, con el interruptor,
  aprobadas y bloqueadas con su motivo. El botón + agrega una asignatura.
- **Detalle** — tipo, créditos, cupos, horario y requisitos; inscribir, retirar, marcar como
  aprobada, compartir, editar y eliminar.
- **Formulario** — el mismo para crear y para editar: código, nombre, créditos, si es
  laboratorio, prerrequisitos, correquisitos y horario por bloques.

La app usa colores propios (azul y verde, en claro y en oscuro según el sistema) y un ícono
adaptativo con la misma paleta.

## Compilar y probar

Requisitos: Android Studio con Android SDK 35 y un emulador o teléfono con Android 8.0
(API 26) o superior. Gradle 8.14, AGP 8.12.2, Kotlin 2.0.21, Room 2.6.1 con KSP.

Abre la carpeta `seleccion-asignaturas-clean` en Android Studio, sincroniza Gradle y ejecuta
el módulo **app**. Desde la terminal:

```powershell
.\gradlew.bat :app:assembleDebug                 # APK en app/build/outputs/apk/debug/
.\gradlew.bat :app:testDebugUnitTest :libreria:test
```

Pruebas unitarias (JUnit 4, sin emulador):

- `PruebasDeReglas` — las reglas de selección.
- `PruebasDeCasosDeUso` — los casos de uso con `RepositoriosFalsos` en memoria.
- `PruebasDeConvertidores` — lo que se guarda como texto en Room vuelve igual.
- `PruebasDeMapeadores` — el subtipo (teórica o laboratorio) sobrevive a la ida y vuelta por Room.
- `PruebasDeCupos` — la regla "Sin cupos", reintentos ante fallos de la fuente,
  `NoDisponibles` tras agotarlos y que la lista siga reaccionando a Room (tiempo virtual de
  `runTest`).
- `PruebasDeCuposFijos` — los cupos solo cambian al inscribir o retirar.
- `PruebasDelFormulario` — lectura de horas, bloques de horario, validación y guardado
  del formulario de nueva asignatura (prueba de `ViewModel`).
- `PruebasDeEdicion` — editar (datos precargados, código fijo, sin ciclos) y eliminar (no
  si otra asignatura la pide como requisito).
- `PruebasDeCascada` — lo inscrito que deja de cumplir sus requisitos se retira en cadena.
- `PruebasDeLista` — búsqueda sin tildes y agrupado de la lista en secciones.
- En `:libreria`, `PruebasDeCatalogo` y `PruebasDeReglas` — varianza, `ordenado`, `deTipo` y
  la composición de reglas.

`gradle.properties` incluye `android.overridePathCheck=true` y `-Dfile.encoding=COMPAT`
porque la ruta del proyecto tiene acentos.
