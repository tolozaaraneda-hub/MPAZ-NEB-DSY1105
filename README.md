# MPAZ NEB - Aplicacion movil de nivelacion en Lectura y Matematica

Evaluacion Final Transversal (EFT) de **Desarrollo de Aplicaciones Moviles (DSY1105)** - Duoc UC, Sede San Bernardo.

Aplicacion movil Android (Kotlin + Jetpack Compose) conectada a dos microservicios propios
desarrollados en Spring Boot y a una API externa publica (PokeAPI).

---

## 1. Nombre del proyecto 

**MPAZ NEB**: aplicacion movil de nivelacion en Lectura y Matematica para 1.o a 4.o basico,
desarrollada para el caso de la **Escuela Escritora Marcela Paz** (establecimiento publico,
gratuito e inclusivo de San Bernardo).

La aplicacion centraliza las actividades de refuerzo de los dos modulos del caso (Lectura y
Matematica), permite asignarlas a un estudiante ficticio mediante un codigo temporal y
registra respuestas, intentos y resultados basicos para orientar el acompanamiento de las
asistentes de aula, bajo supervision docente y administrativa. **Todos los datos son ficticios**:
no se usan nombres reales, RUT, diagnosticos, antecedentes PIE ni calificaciones oficiales.

## 2. Autor

| Estudiante | Rol en el desarrollo |
|---|---|
| [ Esteban Alonso Toloza Araneda ] | Desarrollo integral (Entrega individual EFT): arquitectura MVVM, jerarquia POO de 4 roles, interfaz Jetpack Compose (8 pantallas), integracion con microservicios Spring Boot y PokeAPI, persistencia local SQLite, pruebas unitarias y generacion de APK firmado |

Docente: Jose Miguel Candia Hernandez  
Asignatura: DSY1105 - Desarrollo de Aplicaciones Moviles

## 3. Funcionalidades y Arquitectura POO

### Jerarquia de Roles (4 Perfiles de Acceso)

El sistema implementa programacion orientada a objetos mediante una jerarquia de herencia y polimorfismo (`UsuarioBase` y metodo polimorfico `permisos()`), gestionando **4 roles** diferenciados desde `PantallaLogin` (que ademas permite registro de cuenta, recuperacion de contrasena y edicion de perfil):

1. **Estudiante** (`EstudianteUsuario` - entra con el codigo temporal de 4 digitos entregado por su asistente)
    - Ve solo la actividad que le fue asignada, nunca el catalogo completo.
    - **Modulo de Lectura**: texto, preguntas de comprension con alternativas y boton para escuchar el texto con la voz del dispositivo (`TextToSpeech`).
    - **Modulo de Matematica**: enunciado del problema y campo numerico validado.
    - Retroalimentacion inmediata, respetuosa, con indicador de avance e intentos restantes.
    - Gana insignias de motivacion obtenidas desde la API externa (PokeAPI) y respaldadas localmente.

2. **Asistente de aula** (`AsistenteUsuario`)
    - Filtra el catalogo autorizado por modulo, curso y dificultad.
    - Asigna una actividad a un estudiante ficticio y el sistema genera el codigo temporal.
    - Revisa el avance de cada asignacion: aciertos, errores e intentos usados.
    - Escribe observaciones pedagogicas ficticias (maximo 400 caracteres).
    - Puede finalizar o eliminar una asignacion, sin alterar respuestas correctas ni objetivos pedagogicos.

3. **Administracion pedagogica / Docente / UTP** (`DocenteUsuario`)
    - CRUD completo del catalogo: crear, editar, activar/desactivar y eliminar actividades (`POST`, `GET`, `PUT`, `PATCH`, `DELETE`).
    - Define modulo, curso (1 a 4 basico), dificultad, contenido, objetivo pedagogico, instrucciones, intentos permitidos y estado (`BORRADOR` / `DISPONIBLE` / `DESACTIVADA`).
    - Editor de preguntas con alternativas, respuesta correcta y retroalimentacion.

4. **Administrador General** (`AdministradorUsuario` - `PantallaPanelAdmin`)
    - Supervision general del sistema y visualizacion de la matriz polimorfica de permisos de los 4 roles.
    - Acceso directo de supervision hacia los paneles de Administracion Pedagogica (Docente) y Asistente de Aula.
    - Verificacion del estado operativo de los microservicios y modulos del sistema.

### Caracteristicas tecnicas

- Arquitectura **MVVM** con Jetpack Compose y Navigation Compose (`NavegacionApp`).
- Jerarquia **POO** (`UsuarioBase`, `EstudianteUsuario`, `AsistenteUsuario`, `DocenteUsuario`, `AdministradorUsuario`) con herencia, encapsulamiento y polimorfismo.
- Validaciones por campo con iconos y mensajes (clase `Validaciones`, sin dependencias de Android).
- **Persistencia remota** en los dos microservicios (H2) y **persistencia local** en SQLite (`BaseDatosLocal` / `DaoLocal` para insignias ganadas, ultimo codigo usado y perfil de usuario).
- Tres recursos nativos: sintesis de voz (`TextToSpeech`), vibracion (`Vibrador`) y notificaciones locales (`Notificador`).
- Accesibilidad segun el caso: textos legibles, alto contraste, botones amplios, instrucciones breves e indicador de avance.
- Pruebas unitarias con JUnit + MockK en la app y JUnit 5 + Mockito + MockMvc en los microservicios.

## 4. Endpoints utilizados

### Microservicio propio 1: `ms-actividades` (puerto 8081)

Catalogo de actividades de Lectura y Matematica. Base de datos H2 (`actividadesdb`).

| Metodo | Endpoint | Para que se usa en la app |
|---|---|---|
| GET | `/api/actividades?modulo=&curso=&dificultad=` | Catalogo completo o filtrado (panel del docente) |
| GET | `/api/actividades/disponibles?modulo=` | Solo las autorizadas (panel de la asistente) |
| GET | `/api/actividades/{id}` | Actividad que resuelve el estudiante |
| POST | `/api/actividades` | Crear una actividad nueva |
| PUT | `/api/actividades/{id}` | Editar una actividad existente |
| PATCH | `/api/actividades/{id}/estado?valor=DISPONIBLE` | Activar o desactivar |
| DELETE | `/api/actividades/{id}` | Eliminar del catalogo |

Entidades: `Actividad` (1 a N) `Pregunta` (1 a N alternativas en tabla aparte).  
Consola de la base de datos: `http://localhost:8081/h2-console`

### Microservicio propio 2: `ms-resultados` (puerto 8082)

Asignaciones con codigo temporal, respuestas, intentos y resumen. Base H2 (`resultadosdb`).

| Metodo | Endpoint | Para que se usa en la app |
|---|---|---|
| GET | `/api/asignaciones` | Seguimiento de la asistente de aula |
| GET | `/api/asignaciones/{id}` | Detalle de una asignacion |
| GET | `/api/asignaciones/codigo/{codigo}` | Ingreso del estudiante con su codigo |
| POST | `/api/asignaciones` | Asignar actividad y generar codigo temporal |
| PUT | `/api/asignaciones/{id}/observacion` | Guardar la observacion pedagogica |
| PATCH | `/api/asignaciones/{id}/estado?valor=FINALIZADA` | Cambiar el estado de la sesion |
| DELETE | `/api/asignaciones/{id}` | Eliminar la asignacion |
| POST | `/api/resultados` | Registrar cada respuesta del estudiante |
| GET | `/api/resultados/asignacion/{id}` | Historial de respuestas |
| GET | `/api/resultados/resumen/{id}` | Aciertos, errores e intentos usados |

Entidades: `Asignacion` y `Resultado`.  
Reglas de negocio: no se puede responder una asignacion finalizada (409) ni superar los
intentos permitidos (409); un codigo inexistente devuelve 404.  
Consola de la base de datos: `http://localhost:8082/h2-console`

### API externa: PokeAPI (publica, sin llave)

| Metodo | Endpoint | Para que se usa |
|---|---|---|
| GET | `https://pokeapi.co/api/v2/pokemon/{numero}` | Insignias de motivacion del estudiante |

Se consume con Retrofit desde `InsigniaRepositorio`, se muestra con Coil y la insignia queda
guardada en SQLite. **No toca los datos pedagogicos de los microservicios propios**: si
PokeAPI falla, la actividad sigue funcionando sin interrupciones.

## 5. Pasos para ejecutar

### Requisitos

- Android Studio / IntelliJ IDEA (AGP 9.1.1, compileSdk 37, minSdk 24).
- JDK 17 o superior.
- Emulador Android o dispositivo fisico.

### Paso 1: levantar los microservicios

Desde la carpeta `backend/`, en dos terminales distintas:

```bash
cd backend
gradlew.bat :ms-actividades:bootRun     # Windows  (puerto 8081)
gradlew.bat :ms-resultados:bootRun      # Windows  (puerto 8082)

./gradlew :ms-actividades:bootRun       # Linux / macOS
./gradlew :ms-resultados:bootRun        # Linux / macOS