# Guia para la defensa individual (Evaluacion Parcial 5)

15 minutos por estudiante, presencial, sin ayuda. Esta guia sigue el orden exacto de los
9 pasos de la pauta. No es un guion para leer: es para que sepas donde esta cada cosa y
puedas explicarla con tus palabras.

## Antes de empezar (10 minutos de preparacion)

1. Abrir **dos terminales** en `backend/` y levantar los microservicios:
   `gradlew.bat :ms-actividades:bootRun` y `gradlew.bat :ms-resultados:bootRun`.
2. Comprobar que responden: `curl http://localhost:8081/api/actividades`
3. Abrir el emulador y dejar la app corriendo.
4. Dejar abiertas estas pestanas: GitHub del proyecto, Trello,
   http://localhost:8081/h2-console y http://localhost:8082/h2-console.
5. Dejar un codigo temporal ya generado por si falla algo en vivo.

> La pauta dice que si el proyecto no se ejecuta, los items siguientes se evaluan con cero.
> Esta parte es la mas importante de todas.

---

## Paso 1. Inicio del proyecto y entorno

**Que mostrar:** la app corriendo en el emulador y los dos microservicios arriba.

**Que decir:**
- La app movil es Kotlin con Jetpack Compose, `minSdk 24` y `compileSdk 37`.
- Las dependencias importantes: Retrofit + Gson (consumo HTTP), Coil (imagenes de la API
  externa), Navigation Compose (navegacion), Lifecycle ViewModel (MVVM), MockK y
  kotlinx-coroutines-test (pruebas).
- Los microservicios son Spring Boot 3.3.5 con Spring Web, Spring Data JPA, Validation y
  base de datos H2 en archivo. Cada uno corre en su puerto: 8081 y 8082.
- El emulador llega al computador por la direccion `10.0.2.2`, que es como el emulador ve el
  `localhost` del equipo. En un celular fisico habria que poner la IP del computador.

## Paso 2. Arquitectura general

**Que mostrar:** el arbol de paquetes de la app y de un microservicio.

**App movil - MVVM:**
- `ui/pantallas`: solo dibuja lo que recibe y avisa los clics. No tiene logica.
- `viewmodel`: tiene el estado de cada pantalla en un `StateFlow` y decide que hacer.
- `datos/repositorio`: unico lugar que sabe de donde vienen los datos.
- `datos/remoto`: interfaces Retrofit (los dos microservicios y PokeAPI).
- `datos/local`: SQLite para las insignias ganadas y el ultimo codigo usado.
- `dominio/Validaciones`: validaciones puras, sin Android, por eso se pueden probar.
- `nucleo/Contenedor`: inyeccion de dependencias manual, se arma una vez en
  `MpazApplication` y entrega siempre la misma instancia de cada repositorio.
- `nativo`: voz, vibracion y notificaciones.

**Por que MVVM:** la pantalla se recrea al girar el telefono, y el ViewModel sobrevive a eso,
asi que el estado no se pierde. Ademas, al no tener logica en la vista, la logica se puede
probar con pruebas unitarias sin emulador.

**Microservicios - capas:**
- `controlador`: recibe HTTP y devuelve JSON, no tiene logica.
- `servicio`: la logica y las reglas de negocio. Lleva `@Transactional`.
- `repositorio`: interfaces de Spring Data JPA, la implementacion la genera Spring a partir
  del nombre del metodo.
- `modelo`: entidades JPA, son las tablas.
- `dto`: lo que llega desde la app, con las anotaciones de validacion.
- `excepcion`: excepciones propias y el `@RestControllerAdvice` que las traduce a 404, 409 o 400.

**Por que dos microservicios:** separan dos responsabilidades distintas del caso. El catalogo
pedagogico (que puede editar el docente) y el registro de lo que hizo cada estudiante. Cada
uno tiene su propia base de datos, asi que uno puede caerse sin borrar los datos del otro.

## Paso 3. Microservicios creados

**Que mostrar:** las entidades, los endpoints en el controlador y la consola H2 con datos.

**ms-actividades (8081)** - entidades `Actividad` y `Pregunta`, relacion 1 a N con
`@OneToMany(cascade = ALL, orphanRemoval = true)`. Las alternativas de cada pregunta estan
en una tabla aparte con `@ElementCollection`, porque son varias por pregunta.

**ms-resultados (8082)** - entidades `Asignacion` y `Resultado`. La asignacion guarda una
copia del nombre, modulo y dificultad de la actividad, para poder mostrar resultados aunque
el otro microservicio este apagado. El codigo temporal es `unique`.

**Endpoints que tienes que poder justificar:**
- `GET /api/actividades/disponibles` existe separado del `GET /api/actividades` porque la
  asistente solo puede asignar lo que el docente autorizo (estado DISPONIBLE). El docente si
  ve todo el catalogo.
- `PATCH /api/actividades/{id}/estado?valor=` es PATCH y no PUT porque cambia un solo campo:
  no hace falta reenviar el formulario completo.
- `GET /api/asignaciones/codigo/{codigo}` es la puerta de entrada del estudiante. Ademas de
  buscar, cambia el estado de PENDIENTE a EN_DESARROLLO, porque recien ahi empezo a trabajar.
- `POST /api/resultados` guarda cada respuesta como una fila nueva, no actualiza la anterior,
  para poder mostrar el historial de intentos que pide el caso.

**Mostrar el consumo en vivo:** entrar como docente (lista el catalogo), como asistente
(genera un codigo) y como estudiante (responde). Despues abrir la consola H2 y correr
`SELECT * FROM RESULTADOS;` para mostrar la fila nueva.

## Paso 4. Consumo de API externa

**Que mostrar:** `datos/remoto/ApiPokemon.kt`, `ClienteRetrofit.kt` e
`InsigniaRepositorio.kt`. Luego la pantalla "Mis insignias" y el boton
**Pedir insignia a PokeAPI**.

**Como funciona Retrofit:** se declara una interfaz con anotaciones (`@GET`, `@Path`,
`@Query`, `@Body`) y Retrofit genera la implementacion. `GsonConverterFactory` convierte el
JSON a las data class. En `ClienteRetrofit` hay tres clientes porque son tres servicios con
`baseUrl` distinta; comparten el mismo `OkHttpClient` con timeout de 15 segundos y un
interceptor que registra las llamadas.

**Diferencia entre API externa y microservicio propio:**
- La API externa es de terceros, publica, no la controlamos: no podemos cambiar su contrato,
  ni sus datos, ni garantizar que este arriba. Por eso su fallo no interrumpe la actividad:
  la insignia es un extra de motivacion.
- Los microservicios propios los desarrollamos nosotros, tienen nuestra base de datos y
  nuestras reglas de negocio, y si fallan la app no puede funcionar.
- Tecnicamente se consumen igual (Retrofit), pero la externa usa HTTPS y las propias HTTP
  local, que es por lo que hay que declarar `network_security_config.xml`.

**Donde se mezcla y donde no:** el `InsigniaRepositorio` es el unico que habla con PokeAPI y
guarda en SQLite. Los datos pedagogicos nunca pasan por ahi.

## Paso 5. Persistencia remota

**Que mostrar:** el flujo completo, insertando, actualizando y eliminando en vivo.

| Operacion | Donde se hace en la app | Que pasa en el microservicio |
|---|---|---|
| Insertar | Docente crea actividad / asistente asigna / estudiante responde | POST, se guarda una fila nueva |
| Actualizar | Docente edita, activa o desactiva / asistente guarda observacion o finaliza | PUT o PATCH |
| Eliminar | Docente elimina actividad / asistente elimina asignacion | DELETE, responde 204 |

**La cadena completa, por si te la preguntan:** pantalla -> ViewModel -> Repositorio ->
interfaz Retrofit -> HTTP -> Controlador -> Servicio -> Repositorio JPA -> H2.

**Reglas de negocio que puedes mostrar fallando a proposito:** responder cuando ya se
agotaron los intentos devuelve 409 y la app muestra "Se agotaron los intentos"; un codigo
inventado devuelve 404 y la app dice "El codigo no corresponde a ninguna sesion activa".

## Paso 6. Pruebas unitarias

**Que ejecutar en vivo:**
```bash
gradlew.bat test                   # app movil
cd backend && gradlew.bat test     # microservicios
```

Tambien se puede correr desde Android Studio: clic derecho en
`app/src/test/java` y **Run 'Tests in ...'**. Si piden cobertura, la misma
opcion pero **with Coverage** abre el panel con el porcentaje por paquete.

**Que se prueba y que se mockea:**
- Se prueba **logica**: validaciones, ViewModel y repositorios en la app; servicios y
  controladores en los microservicios. No se prueban los Composables: eso necesitaria
  emulador y seria prueba de interfaz, no unitaria.
- En la app se mockea con **MockK** la interfaz de Retrofit y el DAO de SQLite. Asi la prueba
  corre en la JVM del computador, en milisegundos y sin levantar el servidor: si falla, falla
  por la logica y no por la red.
- `ReglaDispatcherPrincipal` reemplaza `Dispatchers.Main` por un dispatcher de prueba,
  porque los ViewModel lanzan corrutinas en `viewModelScope` y el dispatcher de Android no
  existe en la JVM.
- En los microservicios se mockea el repositorio JPA con **Mockito** (`@Mock` + `@InjectMocks`)
  para probar el servicio, y el servicio con `@MockBean` + **MockMvc** para probar que el
  controlador devuelva los codigos correctos (200, 201, 204, 400, 404, 409).

**Ejemplo concreto que conviene explicar:** `ResultadoServicioTest.rechazaRespuestaSinIntentos`
pone una asignacion con 3 intentos usados de 3 permitidos, llama a `registrarRespuesta` y
verifica dos cosas: que lance `ReglaNegocioException` y que **no** se haya guardado nada
(`verify(resultadoRepositorio, never()).save(...)`). Eso prueba la regla del caso.

**Como apoyan las pruebas a la calidad (IE 3.2.2):**
- Seguridad: validan que las reglas no se puedan saltar desde la app (intentos agotados,
  asignacion finalizada, curso fuera de 1 a 4).
- Estabilidad: al mockear la red, se prueba que la app no se caiga cuando el servidor
  responde error o no responde: cada repositorio devuelve `Result.failure` y la pantalla
  muestra un mensaje en vez de cerrarse.
- Confiabilidad: son automaticas y repetibles, asi que si manana alguien cambia el codigo y
  rompe una regla, la prueba falla de inmediato y no se descubre en la sala de clases.

## Paso 7. Firma y generacion del APK

**Que mostrar:** `keystore/mpaz-neb-release.jks`, `keystore.properties`, el bloque
`signingConfigs` de `app/build.gradle.kts` y el APK en `entregables/`.

**Paso a paso, con las palabras tecnicas:**
1. Se genero la llave con `keytool`: alias `mpaz-neb`, algoritmo RSA de 2048 bits y validez
   de 10.000 dias, en un keystore `.jks` protegido con contrasena.
2. Las credenciales quedaron en `keystore.properties` (ruta, alias y claves) en vez de estar
   escritas dentro del build.
3. `app/build.gradle.kts` lee ese archivo en `signingConfigs.create("release")` y lo asigna
   al build type `release`.
4. `gradlew assembleRelease` compila, firma y deja el APK en
   `app/build/outputs/apk/release/app-release.apk`.
5. Se verifica con `apksigner verify --print-certs`.

**Para que sirve la firma:** Android solo instala APK firmados, y la firma identifica al
autor. Las actualizaciones tienen que ir firmadas con la misma llave: si se pierde la llave,
no se puede actualizar la app publicada.

## Paso 8. Colaboracion

**Que mostrar:** en GitHub el historial de commits (`git log --oneline`) y en Trello las
tarjetas con responsables.

Ten claro y di en una frase que hiciste tu: en este proyecto la integracion de la app con
los microservicios, el consumo de la API externa y las pruebas unitarias.

## Paso 9. Modificacion en tiempo real

Es el item que mas pesa (40%). El docente va a pedir un cambio. Estas tres son las rutas
mas rapidas y seguras; en todas conviene decir en voz alta que archivos vas a tocar antes de
escribir.

### A. Agregar un endpoint nuevo (ejemplo: buscar actividades por nombre)

1. `ActividadRepositorio.java`: agregar
   `List<Actividad> findByNombreContainingIgnoreCase(String texto);`
2. `ActividadServicio.java`: metodo `buscarPorNombre(String texto)` que lo llame.
3. `ActividadControlador.java`:
   ```java
   @GetMapping("/buscar")
   public List<Actividad> buscar(@RequestParam String texto) {
       return servicio.buscarPorNombre(texto);
   }
   ```
4. Reiniciar `bootRun` y probar con `curl "http://localhost:8081/api/actividades/buscar?texto=zorro"`.
5. Si piden consumirlo en la app: agregar el metodo en `ApiActividades.kt`, luego en
   `ActividadRepositorio.kt` y llamarlo desde el ViewModel.

### B. Agregar un campo a una entidad (ejemplo: tiempo estimado en minutos)

1. `Actividad.java`: `@Column(name = "minutos_estimados") private Integer minutosEstimados;`
   mas su getter y setter.
2. `ActividadRequest.java`: el mismo campo con `@Min(1) @Max(60)` y su getter/setter.
3. `ActividadServicio.copiarDatos(...)`: copiar el campo nuevo.
4. `Modelos.kt` en la app: agregar `val minutosEstimados: Int = 10` a `Actividad`.
5. Mostrarlo en la tarjeta del catalogo en `PantallaPanelDocente.kt`.
6. Como `spring.jpa.hibernate.ddl-auto=update`, Hibernate agrega la columna sola al reiniciar.

### C. Agregar una prueba unitaria

En `ActividadServicioTest.java`, copiar un test existente y cambiarlo:

```java
@Test
@DisplayName("cambiarEstado deja la actividad en BORRADOR")
void cambiarAEstadoBorrador() {
    when(repositorio.findById(1L)).thenReturn(Optional.of(actividadLectura));
    when(repositorio.save(any(Actividad.class))).thenAnswer(inv -> inv.getArgument(0));

    Actividad resultado = servicio.cambiarEstado(1L, EstadoActividad.BORRADOR);

    assertEquals(EstadoActividad.BORRADOR, resultado.getEstado());
}
```

Luego `gradlew.bat :ms-actividades:test --tests "*ActividadServicioTest*"`.

### D. Cambio solo en la app (ejemplo: cambiar una validacion)

En `dominio/Validaciones.kt`, por ejemplo subir el maximo de intentos de 10 a 15: se cambia
el `numero > 10` por `numero > 15` y el mensaje. Hay que acordarse de que la misma regla esta
tambien en el microservicio (`@Max(10)` en `ActividadRequest` y `AsignacionRequest`) y de
ajustar la prueba `ValidacionesTest` que verifica el limite. Decir eso en voz alta demuestra
que entiendes que la validacion esta en los dos lados a proposito: la de la app es para avisar
rapido al usuario y la del microservicio es la que realmente protege los datos.

---

## Preguntas que suelen caer

**Por que H2 y no MySQL?** Porque el MVP es academico y H2 no necesita instalar un servidor
aparte: guarda en archivo (`spring.datasource.url=jdbc:h2:file:./data/...`), asi que los
datos sobreviven al reinicio y el proyecto se puede levantar en cualquier computador. El
cambio a MySQL seria solo cambiar la dependencia y la URL, porque todo el acceso a datos
pasa por JPA.

**Donde esta la inyeccion de dependencias?** En los microservicios la hace Spring por
constructor. En la app es manual, en `nucleo/Contenedor`, y por eso los ViewModel reciben sus
repositorios como parametros con valor por defecto: en produccion usan los del contenedor y
en las pruebas se les pasa un mock.

**Por que `Result` en los repositorios?** Para que la pantalla no tenga que capturar
excepciones. El repositorio envuelve la llamada en `runCatching` y el ViewModel decide el
mensaje con `onSuccess` / `onFailure`.

**Por que `StateFlow` y no `LiveData`?** Porque Compose observa el flujo con
`collectAsState()` y siempre tiene un valor inicial, asi la pantalla nunca queda sin estado.

**Como se guardan los datos localmente?** Con `SQLiteOpenHelper` en `datos/local`: dos
tablas, una para las insignias ganadas y otra de clave-valor para el ultimo codigo y el
ultimo estudiante usados. Se usa para que las insignias se vean sin conexion y para no tener
que reescribir el codigo cada vez.

**Que pasa si se cae un microservicio?** La pantalla muestra el aviso con el puerto que falta
y un boton de reintentar. Se puede demostrar apagando una terminal y tocando reintentar.
