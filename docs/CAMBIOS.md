# Cambios de esta entrega

Resumen tecnico de lo que se corrigio y se agrego respecto de la version anterior del
repositorio, ordenado por los indicadores de la pauta.

## Correcciones que impedian ejecutar el proyecto

| Problema | Correccion |
|---|---|
| `NavegacionApp.kt` navegaba a `PantallaPanelDocente`, pero esa pantalla no existia: el modulo `app` no compilaba. | Se creo `ui/pantallas/PantallaPanelDocente.kt` con el CRUD completo del catalogo y el editor de preguntas. |
| `ms-actividades` tenia `spring.jpa.open-in-view=false` y las alternativas de cada pregunta se cargan de forma diferida: al serializar el JSON, los endpoints del catalogo fallaban con `LazyInitializationException`. | Se dejo `open-in-view=true` y se agregaron `@Transactional` / `@Transactional(readOnly = true)` en los servicios. |
| El boton "Terminar actividad" llamaba a `finalizarSesion()` y navegaba hacia atras en la misma linea: la pantalla se destruia y cancelaba el PATCH antes de que llegara al microservicio. | Ahora se navega solo cuando el microservicio confirmo el cierre (`sesionFinalizada`), y en ese momento se dispara la notificacion local. |
| `LectorVoz.disponible` era una propiedad normal: Compose no se enteraba cuando el motor de voz quedaba listo y el boton "Escuchar el texto" quedaba deshabilitado. | `LectorVoz` ahora publica `listo: StateFlow<Boolean>` y las pantallas lo observan con `collectAsState()`. |
| `assembleRelease` fallaba si no estaba `keystore.properties`. | El build genera el APK sin firmar en ese caso, en vez de romperse. |
| El backend fijaba un toolchain de Java 17, lo que obliga a tener instalado exactamente ese JDK. | Se compila para Java 17 con el JDK que ejecute Gradle (sirve el JDK 21 de Android Studio). |

## IE 3.1.1 / 3.1.2 / 3.1.3 - app, microservicios e integracion

- Panel del docente nuevo: listar, filtrar por modulo, crear, editar, activar/desactivar y
  eliminar actividades, con confirmacion antes de borrar y editor de preguntas con
  alternativas, respuesta correcta y retroalimentacion.
- `DocenteViewModel` filtra por modulo contra el microservicio
  (`GET /api/actividades?modulo=`) en vez de traer siempre todo el catalogo.
- `ActividadServicio.filtrar(...)` ahora resuelve todas las combinaciones de filtros
  (antes ignoraba curso y dificultad si no venian los tres parametros).
- `PUT /api/asignaciones/{id}/observacion` recibe un DTO validado (`ObservacionRequest`,
  `@NotBlank` y `@Size(max = 400)`) en lugar de un `Map` sin validar: ahora responde 400
  cuando el texto viene vacio o es demasiado largo.

## IE 3.2.1 / 3.2.2 - pruebas unitarias

- Se agregaron 10 clases de prueba en la app movil (antes solo existia el
  `ExampleUnitTest` que venia de la plantilla, que se elimino):
  `ValidacionesTest`, `LoginViewModelTest`, `EstudianteViewModelTest`,
  `AsistenteViewModelTest`, `DocenteViewModelTest`, `InsigniasViewModelTest`,
  `ActividadRepositorioTest`, `AsignacionRepositorioTest`, `InsigniaRepositorioTest` y la
  regla `ReglaDispatcherPrincipal`.
- Herramientas: JUnit 4 + MockK + kotlinx-coroutines-test. Se mockean las interfaces de
  Retrofit y el DAO de SQLite, asi las pruebas corren en la JVM sin emulador ni servidor.
- En el backend se agregaron `ResultadoControladorTest` y pruebas nuevas de filtros y del
  endpoint de observacion.
- La cobertura se revisa desde Android Studio con **Run 'Tests' with Coverage**, sin
  configuracion extra en el build.

## IE 3.3.1 / 3.3.2 - APK firmado y entrega

- Llave de firma generada en `keystore/mpaz-neb-release.jks` (alias `mpaz-neb`, RSA 2048,
  10.000 dias) con sus credenciales en `keystore.properties`, ambos versionados porque la
  evaluacion pide entregar la configuracion tecnica de la firma.
- `.gitignore` corregido: ya no excluye la llave ni `keystore.properties`, y si excluye las
  bases H2 que generan los microservicios al ejecutarse.
- README reescrito con las seis secciones que pide la forma de entrega (nombre, integrantes,
  funcionalidades, endpoints de los microservicios y de la API externa, pasos para ejecutar,
  y APK firmado con su llave).
- `docs/GUIA_DEFENSA.md`: guia de la defensa individual siguiendo los 9 pasos de la pauta.

## Pendiente de hacer a mano

1. Generar el APK (`gradlew assembleRelease`) y copiarlo a `entregables/app-release.apk`.
2. Agregar a `docs/` las dos capturas que pide la entrega (`apk-firmado.png` y `llave-jks.png`),
   segun `docs/LEEME.md`.
3. Dejar de versionar `local.properties`, que es especifico de cada computador:
   `git rm --cached local.properties`.
