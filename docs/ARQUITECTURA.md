# Arquitectura de TaskFlow

TaskFlow es una API REST construida con Spring Boot. Su código principal está bajo `com.taskflow` y separa el transporte HTTP, los casos de uso, las reglas del dominio y la persistencia. Los controladores reciben y devuelven DTOs; las entidades del dominio no se exponen directamente en las respuestas.

## Capas y paquetes

- `controller`: adapta HTTP a llamadas de servicio y convierte los resultados a respuestas. Por ejemplo, `TaskController` publica las operaciones de tareas.
- `dto`: contratos de entrada y salida, normalmente `record` con validaciones Bean Validation. `TaskRequest` y `TaskResponse` describen la entrada y salida de tareas.
- `mapper`: conversiones manuales entre DTOs y entidades. `TaskMapper` también dirige la creación de tareas a la fábrica del dominio.
- `service`: casos de uso y coordinación de dependencias. `TaskService` trabaja con tareas y `ProjectService` con proyectos.
- `model`: entidades JPA y comportamiento del dominio, incluidos `Task`, `Project` y `User`.
- `repository`: interfaces Spring Data JPA. `TaskRepository` extiende `JpaRepository<Task, Long>`; Spring proporciona su implementación en tiempo de ejecución.
- `security`: autenticación JWT y decisiones de autorización. `JwtService` crea y valida tokens, `JwtAuthenticationFilter` autentica cada petición y `ProjectSecurity` comprueba permisos sobre proyectos.
- `config`: configuración de Spring y seguridad, además de componentes de inicialización de datos como `DataSeeder`.
- `exception`: excepciones de dominio/API y traducción uniforme de errores mediante `GlobalExceptionHandler`.

Los archivos de referencia de estas capas incluyen `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/model/Task.java`, `src/main/java/com/taskflow/repository/TaskRepository.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java` y `src/main/java/com/taskflow/config/SecurityConfig.java`.

## Creación de una tarea: `POST /projects/{projectId}/tasks`

La ruta completa, desde la petición hasta la persistencia, es:

1. La petición pasa primero por la cadena de Spring Security. `JwtAuthenticationFilter` valida el token Bearer y establece el usuario autenticado; las rutas de tareas requieren autenticación.
2. `TaskController.createTask` recibe `projectId` y el cuerpo como `TaskRequest`. `@Valid` aplica las validaciones del DTO antes de ejecutar el caso de uso.
3. `TaskController.createTask` comprueba que el proyecto existe mediante `ProjectService.buscarPorId(projectId)`. Si no existe, lanza `ProjectNotFoundException`, que `GlobalExceptionHandler` convierte en 404.
4. `TaskController.createTask` llama a `TaskService.crear(request, projectId)`. `TaskService.crear` convierte la petición con `TaskMapper.aEntidadNueva`, que crea la entidad mediante `Task.crear(...)`; después la guarda con `TaskRepository.save(...)` y devuelve la tarea persistida.
5. `TaskController.createTask` responde `201 Created` y el cuerpo resultante de `TaskMapper.aResponse`. La cabecera `Location` apunta a `/tasks/{id}`, la ruta desde la que se consulta la tarea.

Los archivos involucrados son `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/service/ProjectService.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java`, `src/main/java/com/taskflow/model/Task.java` y `src/main/java/com/taskflow/repository/TaskRepository.java`.

## Reglas de negocio

Las reglas propias de una tarea viven en `Task`, no en el controlador ni duplicadas en el servicio. `Task.crear(...)` exige un `projectId`, limita el título a entre 3 y 120 caracteres, rechaza fechas de vencimiento pasadas y construye una tarea nueva en `TODO`; el constructor público también permite rehidratar una entidad existente con una fecha pasada. La tarea no puede pasar a `DONE` sin responsable. `Task.estaVencida()` considera vencida una tarea cuya fecha ya pasó y que no está en `DONE`.

`TaskService` coordina repositorios y convierte errores del dominio cuando hace falta: por ejemplo, traduce la validación del cambio de estado a `TaskStateException`, que el manejador global expone como 422. Las validaciones del cuerpo HTTP, como campos obligatorios y longitudes, se declaran en los DTOs y se activan con `@Valid`.

## Seguridad con JWT

`SecurityConfig` configura la API como stateless: el servidor no conserva una sesión entre peticiones. `/auth/**`, `/info`, Swagger, la consola H2 y los recursos estáticos de la interfaz son públicos; el resto exige autenticación.

El inicio de sesión público comienza en `AuthController` y `AuthService`. `AuthService` delega la comprobación de credenciales en `AuthenticationManager`; las contraseñas se comparan con BCrypt. Si son válidas, `JwtService` emite un token firmado que identifica al usuario mediante su nombre de usuario y tiene fecha de expiración. El rol incluido en el token es informativo: las autoridades para autorizar se cargan del usuario al autenticar la petición.

En cada petición protegida, `JwtAuthenticationFilter` busca `Authorization: Bearer ...`, verifica firma y expiración mediante `JwtService`, carga los datos del usuario y establece su autenticación en `SecurityContext`. Sin token, la cadena responde 401 para una ruta protegida; un token inválido o expirado también produce 401. Una identidad autenticada sin permiso recibe 403.

La mayoría de las reglas se expresan por ruta en `SecurityConfig`. La eliminación de proyectos necesita conocer datos de la base, así que `ProjectController` usa `@PreAuthorize` con el bean `ProjectSecurity`: puede borrar el dueño del proyecto o un usuario `ADMIN`.

Archivos de seguridad y autenticación: `src/main/java/com/taskflow/config/SecurityConfig.java`, `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`, `src/main/java/com/taskflow/security/JwtService.java`, `src/main/java/com/taskflow/security/ProjectSecurity.java`, `src/main/java/com/taskflow/controller/AuthController.java` y `src/main/java/com/taskflow/service/AuthService.java`.

## Organización de los tests

Los tests están separados por alcance bajo `src/test/java/com/taskflow`:

- `unit`: pruebas rápidas sin contexto de Spring. `TaskValidationTest` verifica reglas del modelo y `TaskServiceTest` prueba la orquestación del servicio con Mockito.
- `slice`: carga solo una parte de Spring. `TaskControllerTest` usa `@WebMvcTest` para el controlador; `TaskRepositoryTest` usa `@DataJpaTest` para consultas y persistencia del repositorio.
- `integration`: pruebas con el contexto completo, normalmente `@SpringBootTest`. `FlujoCompletoE2ETest` cubre un recorrido de API, `AuthControllerTest` prueba autenticación y `SecurityRulesTest` verifica las reglas usando tokens reales.
- `TaskRepositoryPostgresIT` es la prueba de integración del repositorio contra PostgreSQL con Testcontainers; las pruebas `*IT.java` requieren habilitar la ejecución Docker.

Ejemplos de archivos: `src/test/java/com/taskflow/unit/TaskValidationTest.java`, `src/test/java/com/taskflow/unit/TaskServiceTest.java`, `src/test/java/com/taskflow/slice/TaskControllerTest.java`, `src/test/java/com/taskflow/slice/TaskRepositoryTest.java`, `src/test/java/com/taskflow/integration/FlujoCompletoE2ETest.java`, `src/test/java/com/taskflow/integration/AuthControllerTest.java`, `src/test/java/com/taskflow/integration/SecurityRulesTest.java` y `src/test/java/com/taskflow/integration/TaskRepositoryPostgresIT.java`.
