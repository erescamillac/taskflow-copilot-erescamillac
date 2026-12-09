# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `14f2d047-891e-494e-86cb-b2cd987bca4c`  
> - **Started:** 8/12/2026, 11:54:43 p.m.  
> - **Duration:** 29s  
> - **Exported:** 8/12/2026, 11:55:12 p.m.  

---

<sub>3s</sub>

### Warning

MCP servers: 2 still pending (taskflow, playwright). Open /mcp for details.

---

<sub>3s</sub>

### User

Revisa semana3/proyecto-final.diff contra la especificación specs/search.md (fichero dentro del repo local).

---

<sub>5s</sub>

### `glob`

**\*\*/semana3/proyecto-final.diff**

`"**/semana3/proyecto-final.diff"`

```
.\semana3\proyecto-final.diff

[cost: 0% used · $0.30 left]
```


---

<sub>5s</sub>

### `glob`

**\*\*/specs/search.md**

`"**/specs/search.md"`

```
.\specs\search.md

[cost: 0% used · $0.30 left]
```


---

<sub>6s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\semana3\\proyecto-final.diff.**

`C:\Users\erick\taskflow-copilot-erescamillac\semana3\proyecto-final.diff`

<details>
<summary>190 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/TaskController.java b/src/main/java/com/taskflow/controller/TaskController.java
index af83a98..0c4b66a 100644
--- a/src/main/java/com/taskflow/controller/TaskController.java
+++ b/src/main/java/com/taskflow/controller/TaskController.java
@@ -72,6 +72,15 @@ public class TaskController {
         return tareas.stream().map(TaskMapper::aResponse).toList();
     }
 
+    /** GET /tasks/search — busca por título sin distinguir mayúsculas y minúsculas. */
+    @Operation(summary = "Busca tareas por título",
+            description = "Busca en todos los proyectos títulos que contienen q y los ordena alfabéticamente.")
+    @GetMapping("/tasks/search")
+    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
+            throws TaskValidationException {
+        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
+    }
+
     /** GET /tasks/overdue — tareas vencidas ordenadas por fecha ascendente. */
     @Operation(summary = "Lista tareas vencidas",
             description = "Devuelve las tareas vencidas de todos los proyectos, por fecha ascendente.")
diff --git a/src/main/java/com/taskflow/service/TaskService.java b/src/main/java/com/taskflow/service/TaskService.java
index f020c0b..865871d 100644
--- a/src/main/java/com/taskflow/service/TaskService.java
+++ b/src/main/java/com/taskflow/service/TaskService.java
@@ -105,6 +105,16 @@ public class TaskService {
                 .toList();
     }
 
+    /** Busca por fragmento de título y ordena alfabéticamente; q es obligatorio. */
+    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
+        if (q == null || q.strip().isEmpty()) {
+            throw new TaskValidationException("El parámetro 'q' es obligatorio.");
+        }
+        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
+                .sorted(TaskOrders.POR_TITULO)
+                .toList();
+    }
+
     /** Lista las tareas vencidas, ordenadas por fecha de vencimiento ascendente. */
     public List<Task> vencidas() {
         return repository.findAll().stream()
diff --git a/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
new file mode 100644
index 0000000..2802c44
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
@@ -0,0 +1,69 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.TaskController;
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.List;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+@WebMvcTest(TaskController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class BusquedaTareasControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private TaskService taskService;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void buscarTareas_conResultados_devuelveIdsYTitulosEnOrden() throws Exception {
+        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
+                tarea(9L, "Documentar la API con Swagger"),
+                tarea(5L, "Optimizar consultas de la API")));
+
+        mockMvc.perform(get("/tasks/search").param("q", "api"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$.length()").value(2))
+                .andExpect(jsonPath("$[0].id").value(9))
+                .andExpect(jsonPath("$[0].title").value("Documentar la API con Swagger"))
+                .andExpect(jsonPath("$[1].id").value(5))
+                .andExpect(jsonPath("$[1].title").value("Optimizar consultas de la API"));
+    }
+
+    @Test
+    void buscarTareas_sinConsulta_devuelve400Uniforme() throws Exception {
+        when(taskService.buscarPorTitulo(null))
+                .thenThrow(new TaskValidationException("El parámetro 'q' es obligatorio."));
+
+        mockMvc.perform(get("/tasks/search"))
+                .andExpect(status().isBadRequest())
+                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
+    }
+
+    private Task tarea(Long id, String titulo) throws TaskValidationException {
+        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
new file mode 100644
index 0000000..ee3b479
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
@@ -0,0 +1,69 @@
+package com.taskflow.unit;
+
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.junit.jupiter.api.Assertions.assertThrows;
+import static org.mockito.Mockito.verify;
+import static org.mockito.Mockito.verifyNoInteractions;
+import static org.mockito.Mockito.when;
+
+@ExtendWith(MockitoExtension.class)
+class BusquedaTareasServiceTest {
+
+    @Mock
+    private TaskRepository repository;
+
+    @InjectMocks
+    private TaskService service;
+
+    @Test
+    void buscarPorTitulo_ordenaAlfabeticamente() throws Exception {
+        Task zeta = tarea(1L, "Zeta API");
+        Task alfa = tarea(2L, "Alfa API");
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zeta, alfa));
+
+        List<Task> resultado = service.buscarPorTitulo("api");
+
+        assertEquals(List.of(alfa, zeta), resultado);
+    }
+
+    @Test
+    void buscarPorTitulo_recortaConsultaAntesDeBuscar() throws Exception {
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());
+
+        service.buscarPorTitulo("  api ");
+
+        verify(repository).findByTitleContainingIgnoreCase("api");
+    }
+
+    @Test
+    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));
+
+        verifyNoInteractions(repository);
+    }
+
+    @Test
+    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));
+
+        verifyNoInteractions(repository);
+    }
+
+    private Task tarea(Long id, String titulo) throws TaskValidationException {
+        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>6s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\specs\\search.md.**

`C:\Users\erick\taskflow-copilot-erescamillac\specs\search.md`

<details>
<summary>70 lines</summary>

````
# Especificación — `GET /tasks/search?q=`

## Qué

Un endpoint que busca tareas por su título, en todos los proyectos, para encontrar una tarea sin
recorrer la lista completa. «api» encuentra «Documentar la API con Swagger».

```
GET /tasks/search?q=api
Authorization: Bearer <token>
```

## Reglas

1. Coincide toda tarea cuyo `title` **contiene** `q`, sin distinguir mayúsculas de minúsculas. La
   consulta ya existe en el repositorio: `TaskRepository.findByTitleContainingIgnoreCase(String)`.
   Úsala; no escribas SQL, `@Query` ni un filtro sobre `findAll()`.
2. Antes de buscar, `q` se recorta con `strip()`: `"  api "` busca `"api"`.
3. `q` es obligatorio. Si falta, o si después de recortarlo queda vacío, responde **`400`** con el
   `ErrorResponse` uniforme de siempre y el mensaje `El parámetro 'q' es obligatorio.`. Para eso el
   servicio lanza `TaskValidationException`, que el `GlobalExceptionHandler` ya convierte en 400.
4. Orden: alfabético por título, con el comparador que ya existe, `TaskOrders.POR_TITULO`.
5. Respuesta: `200` con una lista de `TaskResponse` (el mismo DTO que `GET /tasks`, con el mapper que
   ya existe, `TaskMapper.aResponse`). Si nada coincide, `200` con `[]`.
6. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

## Dónde

- **Sin DTO ni mapper nuevos**: la respuesta es una lista del `TaskResponse` que ya existe.
- Método nuevo en `TaskService`:
  `public List<Task> buscarPorTitulo(String q) throws TaskValidationException`.
- Endpoint nuevo en `TaskController`: `@GetMapping("/tasks/search")`, con
  `@RequestParam(name = "q", required = false) String q`. El `required = false` es a propósito: así
  el «falta `q`» llega al servicio y sale con el mismo 400 uniforme que el «`q` vacío».
- Hoy `GET /tasks/search` responde `400` con «El parámetro 'id' tiene un valor ilegible»: lo atrapa
  `GET /tasks/{id}`. Con el endpoint nuevo, Spring prefiere la ruta literal `/tasks/search` sin
  importar en qué orden declares los métodos. No escribas un comentario que diga lo contrario.

> **Por qué no se reutiliza `ReportService.buscarPorTitulo`**, que hace casi lo mismo: habría que
> inyectar `ReportService` en `TaskController`, y el slice `TaskControllerTest` (que no puedes tocar)
> dejaría de arrancar. Medido: sus 10 tests fallan con `No qualifying bean of type
> 'com.taskflow.service.ReportService'`. Es la regla «no agregues dependencias nuevas al constructor
> de un controller que ya existe» de la skill `crear-endpoint-taskflow`.

## Tests que deben existir al terminar

Los dos en **clases nuevas** (las que ya existen no se tocan):

- **Unit** `src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java`, con
  `@Mock TaskRepository` e `@InjectMocks TaskService`:
  - el repositorio devuelve dos tareas en orden **no** alfabético y el servicio las regresa ordenadas
    por título (el test falla si quitas el orden);
  - `"  api "` llama al repositorio con `"api"` (`verify`);
  - `null` y `"   "` lanzan `TaskValidationException` y el repositorio **nunca** se llama.
- **Slice** `src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java`, con
  `@WebMvcTest(TaskController.class)`, `@AutoConfigureMockMvc(addFilters = false)` y `@MockitoBean`
  de `TaskService`, `ProjectService` (el constructor de `TaskController` recibe los dos) y
  `JwtAuthenticationFilter`:
  - `GET /tasks/search?q=api` → `200` y el JSON trae los ids y títulos que devolvió el servicio, en
    ese orden;
  - `GET /tasks/search` sin `q`, con el servicio lanzando `TaskValidationException` → `400` y
    `$.message` = `El parámetro 'q' es obligatorio.`.

## Resultado esperado con la semilla

Con la app arrancada con el perfil `h2` y el token de `ana`:

| Petición | Resultado |
|---|---|
| `GET /tasks/search?q=api` | `200`, ids `[9, 5]`: «Documentar la API con Swagger» y «Optimizar consultas de la API», en ese orden |
| `GET /tasks/search?q=API` | lo mismo: `[9, 5]` |
| `GET /tasks/search?q=zzz` | `200` con `[]` |
| `GET /tasks/search?q=%20%20` | `400` con `message` = `El parámetro 'q' es obligatorio.` |
| `GET /tasks/search` | `400` con el mismo mensaje |
| `GET /tasks/search?q=api` sin token | `401` |

## Restricciones para el agente

- No modifiques, borres ni desactives ningún test existente.
- No toques archivos fuera de `TaskService.java`, `TaskController.java` y las dos clases de test
  nuevas.
- Al terminar, `mvn -q test` tiene que pasar completo.

El pull request del proyecto final lleva además `semana3/`, `.github/skills/verificar-taskflow/casos-search.ps1`
y una línea nueva en `verificar.ps1`. Esos archivos los agregas tú en el proceso (PF-2 a PF-7 de la guía),
no el agente: no cuentan contra esta restricción.


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\controller\\TaskController.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\controller\TaskController.java`

<details>
<summary>150 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.dto.TaskStatusUpdateRequest;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * TaskController — la PUERTA HTTP de las tareas: CRUD completo, y la entidad Task NO sale por la
 * puerta: toda firma habla en DTOs (TaskRequest / TaskResponse).
 *
 * Contrato de responsabilidades: el controller traduce HTTP <-> dominio y delega. Además de
 * TaskService, inyecta ProjectService para el cableo Task↔Project (validar que el
 * proyecto exista al crear una tarea bajo su path).
 *
 * La checked TaskValidationException se declara con throws y SUBE al GlobalExceptionHandler (que la
 * mapea a 400). No se atrapa aquí porque tiene un handler global esperándola: una excepción se
 * maneja en la capa que PUEDE hacer algo con ella, y ésa es el advice.
 */
@RestController
@Tag(name = "Tasks", description = "CRUD de tareas: crear bajo un proyecto, leer, reemplazar, cambiar estado y borrar.")
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;

    public TaskController(TaskService taskService, ProjectService projectService) {
        this.taskService = taskService;
        this.projectService = projectService;
    }

    /** GET /tasks — todas o filtradas por ?status= / ?priority=. Devuelve TaskResponse. */
    @Operation(summary = "Lista tareas",
            description = "Todas las tareas, o filtradas por ?status= / ?priority=. Devuelve TaskResponse.")
    @GetMapping("/tasks")
    public List<TaskResponse> getTasks(
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) Priority priority) {
        List<Task> tareas;
        if (status != null) {
            tareas = taskService.porEstado(status);
        } else if (priority != null) {                 // mismo patrón que ?status=
            tareas = taskService.porPrioridad(priority);
        } else {
            tareas = taskService.listar();
        }
        return tareas.stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/search — busca por título sin distinguir mayúsculas y minúsculas. */
    @Operation(summary = "Busca tareas por título",
            description = "Busca en todos los proyectos títulos que contienen q y los ordena alfabéticamente.")
    @GetMapping("/tasks/search")
    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
            throws TaskValidationException {
        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/overdue — tareas vencidas ordenadas por fecha ascendente. */
    @Operation(summary = "Lista tareas vencidas",
            description = "Devuelve las tareas vencidas de todos los proyectos, por fecha ascendente.")
    @GetMapping("/tasks/overdue")
    public List<TaskResponse> getOverdueTasks() {
        return taskService.vencidas().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/unassigned — tareas sin responsable. */
    @Operation(summary = "Lista tareas sin responsable",
            description = "Devuelve las tareas sin responsable de todos los proyectos, por fecha ascendente.")
    @GetMapping("/tasks/unassigned")
    public List<TaskResponse> getUnassignedTasks() {
        return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/{id} — 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
    @Operation(summary = "Obtiene una tarea por id",
            description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
    @GetMapping("/tasks/{id}")
    public TaskResponse getTaskPorId(@PathVariable("id") Long id) {
        Task task = taskService.buscarPorId(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return TaskMapper.aResponse(task);
    }

    /**
     * POST /projects/{projectId}/tasks — crea una tarea bajo un proyecto. 201 + header Location
     * apuntando a donde el recurso SE LEE (/tasks/{id}), no a la URL de creación. @Valid dispara Bean
     * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
     */
    @Operation(summary = "Crea una tarea dentro de un proyecto",
            description = "El proyecto debe existir (404 si no). La tarea nace en estado TODO.")
    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
                                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        projectService.buscarPorId(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        Task creada = taskService.crear(request, projectId);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/tasks/{id}")
                .buildAndExpand(creada.getId())
                .toUri();
        return ResponseEntity.created(location).body(TaskMapper.aResponse(creada));
    }

    /** PUT /tasks/{id} — reemplazo COMPLETO. 200 con TaskResponse; 404 si no existe. */
    @Operation(summary = "Reemplaza una tarea por completo",
            description = "Semántica PUT: conserva id, status y projectId; el resto viene del cuerpo.")
    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(@PathVariable("id") Long id,
                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        Task actualizada = taskService.reemplazar(id, request);
        return TaskMapper.aResponse(actualizada);
    }

    /** DELETE /tasks/{id} — 204 No Content; 404 uniforme si no existe (advice). */
    @Operation(summary = "Borra una tarea",
            description = "204 No Content; 404 uniforme si la tarea no existe.")
    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
        taskService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /tasks/{id}/status — cambia SOLO el estado. 200 con TaskResponse; 404 si no existe; y
     * 422 si la regla de estado lo prohíbe (DONE sin assignee), vía TaskStateException.
     */
    @Operation(summary = "Cambia el estado de una tarea",
            description = "TODO/IN_PROGRESS/DONE. Pasar a DONE sin responsable responde 422.")
    @PatchMapping("/tasks/{id}/status")
    public TaskResponse patchStatus(@PathVariable("id") Long id,
                                    @Valid @RequestBody TaskStatusUpdateRequest request) {
        Task actualizada = taskService.cambiarStatus(id, request.status());
        return TaskMapper.aResponse(actualizada);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\service\\TaskService.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\service\TaskService.java`

<details>
<summary>136 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.TaskRequest;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.ReportService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * TaskService — la capa de negocio de las tareas. Orquesta; las reglas viven en Task (título 3-120,
 * projectId obligatorio, dueDate no en el pasado al crear, no DONE sin assignee).
 *
 * Piezas clave:
 *   - crear(...) recibe el projectId del PATH (no un id fijo) y arma la entidad con el TaskMapper
 *     (que pasa por la factory Task.crear).
 *   - reemplazar (PUT), eliminar (DELETE) y cambiarStatus (PATCH); completar(...) DELEGA en
 *     cambiarStatus.
 *   - cambiarStatus TRADUCE la checked TaskValidationException que lanza setStatus a la unchecked
 *     TaskStateException -> el advice la mapea a 422. Sin tocar el dominio.
 *
 * La existencia del proyecto al crear (404) se valida en el controller (contra ProjectService): este
 * service no depende del repositorio de proyectos, y así el filtrado por proyecto vive solo en
 * ProjectService.tareasDe.
 */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /**
     * Crea una tarea a partir del DTO de entrada y el projectId del PATH. El TaskMapper pasa por la
     * factory Task.crear (status=TODO, id=null, regla "dueDate no en el pasado"); el repositorio le
     * asigna el id en save. La checked sube al advice si el título o la fecha no cumplen (-> 400).
     */
    public Task crear(TaskRequest request, Long projectId) throws TaskValidationException {
        Task nueva = TaskMapper.aEntidadNueva(request, projectId);
        return repository.save(nueva);
    }

    /**
     * Reemplazo COMPLETO (PUT): busca la tarea (404 si no existe), y arma una tarea rehidratada con el
     * MISMO id, conservando status y projectId actuales; el resto viene del request. save hace upsert.
     */
    public Task reemplazar(Long id, TaskRequest request) throws TaskValidationException {
        Task actual = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        Task reemplazo = TaskMapper.aReemplazo(id, actual.getStatus(), actual.getProjectId(), request);
        return repository.save(reemplazo);
    }

    /**
     * Elimina una tarea (DELETE): existe -> borra (204 en el controller); no existe -> TaskNotFound
     * -> el advice responde 404. El findById previo hace explícito el "no existe" (vía Optional).
     */
    public void eliminar(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        repository.deleteById(id);
    }

    /**
     * Cambia el estado (PATCH): busca la tarea (404 si no existe) y aplica setStatus, que puede lanzar
     * la CHECKED TaskValidationException por la regla "no DONE sin assignee". La CAPTURA y la TRADUCE
     * a la unchecked TaskStateException -> el advice la mapea a 422. El dominio (setStatus) no se toca.
     */
    public Task cambiarStatus(Long id, TaskStatus nuevoStatus) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        try {
            task.setStatus(nuevoStatus);
        } catch (TaskValidationException e) {
            throw new TaskStateException(e.getMessage());
        }
        return repository.save(task);
    }

    /**
     * Completa una tarea (la pasa a DONE). DELEGA en cambiarStatus(id, DONE): un
     * solo camino para "cambiar de estado", que además hereda la traducción a 422.
     */
    public Task completar(Long id) {
        return cambiarStatus(id, TaskStatus.DONE);
    }

    /**
     * Lista todas las tareas ordenadas con la estrategia POR_URGENCIA (reuso LITERAL de la Strategy de
     * TaskOrders): vencidas primero, luego prioridad HIGH->LOW, luego fecha ascendente (nulls al final).
     */
    public List<Task> listar() {
        return repository.findAll().stream()
                .sorted(TaskOrders.POR_URGENCIA)
                .toList();
    }

    /** Busca por fragmento de título y ordena alfabéticamente; q es obligatorio. */
    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
        if (q == null || q.strip().isEmpty()) {
            throw new TaskValidationException("El parámetro 'q' es obligatorio.");
        }
        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
                .sorted(TaskOrders.POR_TITULO)
                .toList();
    }

    /** Lista las tareas vencidas, ordenadas por fecha de vencimiento ascendente. */
    public List<Task> vencidas() {
        return repository.findAll().stream()
                .filter(Task::estaVencida)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Lista las tareas sin responsable, ordenadas por fecha de vencimiento ascendente. */
    public List<Task> sinResponsable() {
        return repository.findAll().stream()
                .filter(ReportService.SIN_ASIGNAR)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Filtra las tareas por estado (?status=). '==' entre enums es seguro. */
    public List<Task> porEstado(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    /** Busca una tarea por id: delega en el repositorio y deja subir el Optional TAL CUAL. */
    public Optional<Task> buscarPorId(Long id) {
        return repository.findById(id);
    }

    /** Filtro por prioridad (?priority=): MISMO patrón que porEstado. */
    public List<Task> porPrioridad(Priority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .toList();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\test\\java\\com\\taskflow\\slice\\BusquedaTareasControllerTest.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java`

<details>
<summary>57 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.TaskController;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
class BusquedaTareasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void buscarTareas_conResultados_devuelveIdsYTitulosEnOrden() throws Exception {
        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
                tarea(9L, "Documentar la API con Swagger"),
                tarea(5L, "Optimizar consultas de la API")));

        mockMvc.perform(get("/tasks/search").param("q", "api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[0].title").value("Documentar la API con Swagger"))
                .andExpect(jsonPath("$[1].id").value(5))
                .andExpect(jsonPath("$[1].title").value("Optimizar consultas de la API"));
    }

    @Test
    void buscarTareas_sinConsulta_devuelve400Uniforme() throws Exception {
        when(taskService.buscarPorTitulo(null))
                .thenThrow(new TaskValidationException("El parámetro 'q' es obligatorio."));

        mockMvc.perform(get("/tasks/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
    }

    private Task tarea(Long id, String titulo) throws TaskValidationException {
        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\test\\java\\com\\taskflow\\unit\\BusquedaTareasServiceTest.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java`

<details>
<summary>53 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusquedaTareasServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void buscarPorTitulo_ordenaAlfabeticamente() throws Exception {
        Task zeta = tarea(1L, "Zeta API");
        Task alfa = tarea(2L, "Alfa API");
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zeta, alfa));

        List<Task> resultado = service.buscarPorTitulo("api");

        assertEquals(List.of(alfa, zeta), resultado);
    }

    @Test
    void buscarPorTitulo_recortaConsultaAntesDeBuscar() throws Exception {
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());

        service.buscarPorTitulo("  api ");

        verify(repository).findByTitleContainingIgnoreCase("api");
    }

    @Test
    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));

        verifyNoInteractions(repository);
    }

    @Test
    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));

        verifyNoInteractions(repository);
    }

    private Task tarea(Long id, String titulo) throws TaskValidationException {
        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

### `rg`

**findByTitleContainingIgnoreCase|POR\_TITULO|class GlobalExceptionHandler|TaskValidationException**

`"findByTitleContainingIgnoreCase|POR_TITULO|class GlobalExceptionHandler|TaskValidationException" (src\main\java)`

<details>
<summary>215 matches</summary>

```
[grep content: 112 matches across 12 file(s) under C:/Users/erick/taskflow-copilot-erescamillac/src/main/java/com/taskflow; delimited groups]

advice/GlobalExceptionHandler.java (29 match(es)):
  5- import com.taskflow.exception.TaskNotFoundException;
  6- import com.taskflow.exception.TaskStateException;
  7: import com.taskflow.exception.TaskValidationException;
  8- import com.taskflow.exception.UsernameAlreadyExistsException;
  9- import org.springframework.http.HttpStatus;
  22-  * GlobalExceptionHandler — el INTERCEPTOR GLOBAL de excepciones de la API. Centraliza en un solo
  23-  * lugar lo que sin él queda disperso: el 404 a mano en cada controller, el 400 default feo de Boot,
  24:  * y la TaskValidationException dando 500.
  25-  *
  26-  * @RestControllerAdvice = @ControllerAdvice + @ResponseBody: cada método devuelve el cuerpo JSON
  40-  */
  41- @RestControllerAdvice
  42: public class GlobalExceptionHandler {
  43- 
  44-     /** 404 — recurso inexistente. Un solo handler para las dos excepciones de "no encontrado". */
  50-     /**
  51-      * 400 — reglas de dominio violadas al CREAR/EDITAR (título fuera de rango, projectId nulo,
  52:      * dueDate en el pasado al crear). Es la checked TaskValidationException subiendo desde
  53-      * Task.crear/constructor: aquí es donde "la fecha pasada da 400".
  54-      */
  55:     @ExceptionHandler(TaskValidationException.class)
  56:     public ResponseEntity<ErrorResponse> handleTaskValidation(TaskValidationException ex) {
  57-         return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
  58-     }
  83-     /**
  84-      * 422 — el request es sintácticamente impecable, pero el ESTADO del dominio no permite la
  85:      * operación ("no DONE sin assignee"). TaskService.cambiarStatus tradujo la TaskValidationException
  86-      * de setStatus a esta TaskStateException. Es la distinción de diseño frente al 400.
  87-      */

config/DataSeeder.java (15 match(es)):
  1- package com.taskflow.config;
  2- 
  3: import com.taskflow.exception.TaskValidationException;
  4- import com.taskflow.model.Priority;
  5- import com.taskflow.model.Project;
  65-             sembrarProyectos();
  66-             sembrarTareas();
  67:         } catch (TaskValidationException e) {
  68-             // La semilla es válida por construcción: si falla, es un error de programación, no de negocio.
  69-             throw new IllegalStateException("La semilla inicial no pudo construirse: " + e.getMessage(), e);
  101-      * responsable elegible para el 422; DONE = tareas 2 y 8.
  102-      */
  103:     private void sembrarTareas() throws TaskValidationException {
  104-         // --- Proyecto 1: Plataforma TaskFlow (tareas 1..5) ---
  105-         taskRepository.save(new Task(null, "Diseñar esquema de BD", "Tablas projects/tasks/users",

controller/TaskController.java (5 match(es)):
  6- import com.taskflow.exception.ProjectNotFoundException;
  7- import com.taskflow.exception.TaskNotFoundException;
  8: import com.taskflow.exception.TaskValidationException;
  9- import com.taskflow.mapper.TaskMapper;
  10- import com.taskflow.model.Priority;
  39-  * proyecto exista al crear una tarea bajo su path).
  40-  *
  41:  * La checked TaskValidationException se declara con throws y SUBE al GlobalExceptionHandler (que la
  42-  * mapea a 400). No se atrapa aquí porque tiene un handler global esperándola: una excepción se
  43-  * maneja en la capa que PUEDE hacer algo con ella, y ésa es el advice.
  78-     @GetMapping("/tasks/search")
  79-     public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
  80:             throws TaskValidationException {
  81-         return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
  82-     }
  118-     public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
  119-                                                    @Valid @RequestBody TaskRequest request)
  120:             throws TaskValidationException {
  121-         projectService.buscarPorId(projectId)
  122-                 .orElseThrow(() -> new ProjectNotFoundException(projectId));
  135-     public TaskResponse updateTask(@PathVariable("id") Long id,
  136-                                    @Valid @RequestBody TaskRequest request)
  137:             throws TaskValidationException {
  138-         Task actualizada = taskService.reemplazar(id, request);
  139-         return TaskMapper.aResponse(actualizada);

service/TaskService.java (10 match(es)):
  4- import com.taskflow.exception.TaskNotFoundException;
  5- import com.taskflow.exception.TaskStateException;
  6: import com.taskflow.exception.TaskValidationException;
  7- import com.taskflow.mapper.TaskMapper;
  8- import com.taskflow.model.Priority;
  25-  *   - reemplazar (PUT), eliminar (DELETE) y cambiarStatus (PATCH); completar(...) DELEGA en
  26-  *     cambiarStatus.
  27:  *   - cambiarStatus TRADUCE la checked TaskValidationException que lanza setStatus a la unchecked
  28-  *     TaskStateException -> el advice la mapea a 422. Sin tocar el dominio.
  29-  *
  46-      * asigna el id en save. La checked sube al advice si el título o la fecha no cumplen (-> 400).
  47-      */
  48:     public Task crear(TaskRequest request, Long projectId) throws TaskValidationException {
  49-         Task nueva = TaskMapper.aEntidadNueva(request, projectId);
  50-         return repository.save(nueva);
  55-      * MISMO id, conservando status y projectId actuales; el resto viene del request. save hace upsert.
  56-      */
  57:     public Task reemplazar(Long id, TaskRequest request) throws TaskValidationException {
  58-         Task actual = repository.findById(id)
  59-                 .orElseThrow(() -> new TaskNotFoundException(id));
  74-     /**
  75-      * Cambia el estado (PATCH): busca la tarea (404 si no existe) y aplica setStatus, que puede lanzar
  76:      * la CHECKED TaskValidationException por la regla "no DONE sin assignee". La CAPTURA y la TRADUCE
  77-      * a la unchecked TaskStateException -> el advice la mapea a 422. El dominio (setStatus) no se toca.
  78-      */
  82-         try {
  83-             task.setStatus(nuevoStatus);
  84:         } catch (TaskValidationException e) {
  85-             throw new TaskStateException(e.getMessage());
  86-         }
  107- 
  108-     /** Busca por fragmento de título y ordena alfabéticamente; q es obligatorio. */
  109:     public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
  110-         if (q == null || q.strip().isEmpty()) {
  111:             throw new TaskValidationException("El parámetro 'q' es obligatorio.");
  112-         }
  113:         return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
  114:                 .sorted(TaskOrders.POR_TITULO)
  115-                 .toList();
  116-     }

service/TaskOrders.java (2 match(es)):
  31-                     Comparator.nullsLast(Comparator.naturalOrder()));
  32- 
  33:     /** POR_TITULO — orden alfabético por título, sin distinguir mayúsculas/minúsculas. */
  34:     public static final Comparator<Task> POR_TITULO =
  35-             Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);
  36- 

service/ReportService.java (2 match(es)):
  76-     /**
  77-      * Buscar por título: las tareas cuyo título CONTIENE q, sin distinguir mayúsculas.
  78:      * derived: el LIKE lo hace la BD (findByTitleContainingIgnoreCase); viajan menos filas que traer todo y filtrar en memoria.
  79-      */
  80-     public List<Task> buscarPorTitulo(String q) {
  81:         return repo.findByTitleContainingIgnoreCase(q);
  82-     }
  83- 

model/Task.java (35 match(es)):
  1- package com.taskflow.model;
  2- 
  3: import com.taskflow.exception.TaskValidationException;
  4- import jakarta.persistence.Column;
  5- import jakarta.persistence.Entity;
  107-     public Task(Long id, String title, String description, TaskStatus status,
  108-                 Priority priority, Long projectId, Long assigneeId, LocalDate dueDate)
  109:             throws TaskValidationException {
  110-         // Invariante 1: título obligatorio, 3-120 chars.
  111-         if (title == null || title.isBlank()) {
  112:             throw new TaskValidationException("El título es obligatorio (no puede ir vacío).");
  113-         }
  114-         if (title.length() < TITULO_MIN || title.length() > TITULO_MAX) {
  115:             throw new TaskValidationException(
  116-                     "El título debe tener entre " + TITULO_MIN + " y " + TITULO_MAX
  117-                             + " caracteres; recibí " + title.length() + ": \"" + title + "\".");
  119-         // Invariante 2: una tarea no puede existir sin proyecto (regla de negocio).
  120-         if (projectId == null) {
  121:             throw new TaskValidationException(
  122-                     "Una tarea no puede existir sin proyecto (projectId == null).");
  123-         }
  139-     public static Task crear(String title, String description, Priority priority,
  140-                              LocalDate dueDate, Long projectId, Long assigneeId)
  141:             throws TaskValidationException {
  142-         if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
  143:             throw new TaskValidationException(
  144-                     "La fecha límite no puede estar en el pasado: " + dueDate + ".");
  145-         }
  208-      * responsable (assigneeId). La regla vive AQUÍ, no en el servicio ni en el controller.
  209-      */
  210:     public void setStatus(TaskStatus status) throws TaskValidationException {
  211-         if (status == TaskStatus.DONE && assigneeId == null) {
  212:             throw new TaskValidationException(
  213-                     "No se puede marcar como " + TaskStatus.DONE
  214-                             + " una tarea sin responsable: \"" + title + "\".");

repository/TaskRepository.java (5 match(es)):
  33- 
  34-     /** LIKE case-insensitive: título que CONTIENE el fragmento (la BD hace el filtrado). */
  35:     List<Task> findByTitleContainingIgnoreCase(String fragment);
  36- 
  37-     /** El complemento de findByStatus: todas MENOS las de ese estado (Not). Sirve a "pendientes". */

exception/TaskNotFoundException.java (1 match(es)):
  4-  * TaskNotFoundException — se lanza cuando se busca una tarea por id y NO existe.
  5-  *
  6:  * A diferencia de TaskValidationException (checked, para reglas de negocio del input),
  7-  * esta es UNCHECKED (extiende RuntimeException): un id inexistente suele ser un caso de
  8-  * "no encontrado" que se maneja en un punto concreto (el advice REST), no una condición que TODO

exception/TaskValidationException.java (3 match(es)):
  2- 
  3- /**
  4:  * TaskValidationException — excepción CHECKED (extiende Exception) para reglas de
  5-  * negocio violadas por input del usuario: algo esperable y recuperable.
  6-  *
  10-  * cambiarStatus la convierte en TaskStateException -> 422).
  11-  */
  12: public class TaskValidationException extends Exception {
  13- 
  14:     public TaskValidationException(String mensaje) {
  15-         super(mensaje);
  16-     }

exception/TaskStateException.java (2 match(es)):
  11-  *
  12-  * Es UNCHECKED (extiende RuntimeException): sube sola hasta el advice sin ensuciar las firmas. La
  13:  * regla de negocio sigue viviendo en Task.setStatus (que lanza la CHECKED TaskValidationException);
  14:  * TaskService.cambiarStatus la CAPTURA y la TRADUCE a esta excepción. Así TaskValidationException
  15-  * conserva su significado (400 en creación/edición) y el 422 queda reservado a la regla de estado.
  16-  */

mapper/TaskMapper.java (3 match(es)):
  3- import com.taskflow.dto.TaskRequest;
  4- import com.taskflow.dto.TaskResponse;
  5: import com.taskflow.exception.TaskValidationException;
  6- import com.taskflow.model.Task;
  7- import com.taskflow.model.TaskStatus;
  30-      * crear(title, description, priority, dueDate, projectId, assigneeId).
  31-      */
  32:     public static Task aEntidadNueva(TaskRequest req, Long projectId) throws TaskValidationException {
  33-         return Task.crear(req.title(), req.description(), req.priority(),
  34-                 req.dueDate(), projectId, req.assigneeId());
  42-      */
  43-     public static Task aReemplazo(Long id, TaskStatus statusActual, Long projectIdActual, TaskRequest req)
  44:             throws TaskValidationException {
  45-         return new Task(id, req.title(), req.description(), statusActual, req.priority(),
  46-                 projectIdActual, req.assigneeId(), req.dueDate());

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `glob`

**\*\*/SecurityConfig.java**

`"**/SecurityConfig.java"`

```
.\src\main\java\com\taskflow\config\SecurityConfig.java

[cost: 1% used · $0.30 left]
```


---

<sub>18s</sub>

### `glob`

**\*\*/TaskResponse.java**

`"**/TaskResponse.java"`

```
.\src\main\java\com\taskflow\dto\TaskResponse.java

[cost: 1% used · $0.30 left]
```


---

<sub>18s</sub>

### `glob`

**\*\*/TaskMapper.java**

`"**/TaskMapper.java"`

```
.\src\main\java\com\taskflow\mapper\TaskMapper.java

[cost: 1% used · $0.30 left]
```


---

<sub>18s</sub>

### `glob`

**\*\*/TaskOrders.java**

`"**/TaskOrders.java"`

```
.\src\main\java\com\taskflow\service\TaskOrders.java

[cost: 1% used · $0.30 left]
```


---

<sub>18s</sub>

### `glob`

**\*\*/TaskRepository.java**

`"**/TaskRepository.java"`

```
.\src\main\java\com\taskflow\repository\TaskRepository.java

[cost: 1% used · $0.30 left]
```


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\config\SecurityConfig.java`

<details>
<summary>165 lines</summary>

```
package com.taskflow.config;

import com.taskflow.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig — la configuración de seguridad de la API. Reemplaza CADA default de
 * spring-boot-starter-security:
 *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
 *     WebSecurityConfigurerAdapter MURIÓ en Spring Security 6, los tutoriales viejos no compilan);
 *   - el usuario en memoria -> la tabla users (vía JpaUserDetailsService);
 *   - Basic Auth -> JWT stateless (nuestro JwtAuthenticationFilter).
 *
 * @EnableMethodSecurity habilita @PreAuthorize (la regla de owner en el DELETE de proyectos).
 * Decisión de diseño: reglas por URL para lo GRUESO (aquí) + UN @PreAuthorize para lo DATA-DRIVEN.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
     * anyRequest().authenticated() SIEMPRE al final (declararlo antes de un permitAll ->
     * IllegalStateException y la app NI ARRANCA).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF deshabilitado: protege apps con SESIÓN/cookies (un atacante forja requests que
                // viajan con tu cookie). Con token en header no hay cookie que forjar. En una app
                // server-side con sesión NO se deshabilita.
                .csrf(csrf -> csrf.disable())
                // CORS ANTES que todo lo demas: sin esto, un frontend servido en otro origen
                // (localhost:5173, :3000, :4200...) ni siquiera llega. El navegador manda primero
                // un OPTIONS de preflight, ese OPTIONS no lleva token, cae en
                // anyRequest().authenticated() -> 401, y el navegador cancela la peticion real.
                // El sintoma que ve quien programa el front es un error de CORS que no menciona
                // autenticacion por ningun lado. Con .cors(), Spring Security atiende el preflight
                // ANTES de la cadena de autenticacion.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // ERROR primero, y no es un detalle: cuando Spring no encuentra un handler
                        // responde 404 y REENVIA a /error. Ese reenvio vuelve a pasar por esta cadena,
                        // /error no estaba permitido, y el resultado era un 401 "No autenticado" para
                        // CUALQUIER ruta mal escrita. Quien se equivocaba en una letra de la URL se
                        // ponia a arreglar su login, que no era el problema. Permitiendo el dispatch
                        // de ERROR, el codigo real (404) llega intacto al cliente.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // La UI estática (index.html, register.html,
                        // projects.html, project.html, help.html y sus css/js), que vive
                        // en src/main/resources/static/. Sin esta línea, anyRequest()
                        // .authenticated() devuelve 401 hasta para "/" y el navegador no
                        // llega ni a pintar el login: la UI no se puede servir desde aquí.
                        // Solo GET, y solo la raíz o rutas con extensión — el API no usa
                        // extensiones, así que no hay forma de que choquen.
                        .requestMatchers(HttpMethod.GET,
                                "/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                        // Público: login/registro y las herramientas de doc/consola.
                        .requestMatchers("/auth/**").permitAll()
                        // /info: metadatos del servicio (nombre + versión) — PÚBLICO para el smoke
                        // test de un despliegue (curl http://<host>:8080/info). Sin esta línea
                        // heredaría anyRequest().authenticated() -> 401 sin token, y el smoke test
                        // no podría distinguir "no desplegado" de "desplegado y pidiendo login".
                        .requestMatchers("/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Todo lo demás exige autenticación (sin token -> 401).
                        .anyRequest().authenticated())
                // Stateless: el servidor no guarda sesión; cada request se autoexplica con su token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin este entry point, el anónimo recibiría 403; lo forzamos a 401 JSON (la
                // distinción 401 vs 403 depende de esto).
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(restAuthenticationEntryPoint())
                        .accessDeniedHandler(restAccessDeniedHandler()))
                // La consola H2 se pinta en un <frame>: permitir same-origin para que no salga en blanco.
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // Nuestro filtro JWT ANTES del de user/password: si hay Bearer válido, ya deja autenticado.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * CORS para frontends servidos en otro origen. Origen abierto A PROPOSITO: cada frontend corre en
     * su propio puerto (Vite 5173, CRA 3000, Angular 4200...) y mantener una lista de orígenes
     * sería pelearse con ella a cada cambio.
     *
     * allowCredentials queda en FALSE, y por eso "*" es admisible: el token viaja en la cabecera
     * Authorization, no en una cookie. Si algun dia se pasara a cookies, "*" dejaria de estar
     * permitido por la propia especificacion y habria que enumerar los origenes.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(false);
        cfg.setMaxAge(3600L);   // el navegador cachea el preflight una hora
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    /** BCrypt: salt automático + factor de costo. El mismo password da hashes DISTINTOS -> matches(). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager: Spring lo arma a partir de los
     * beans presentes (nuestro UserDetailsService + PasswordEncoder) en un DaoAuthenticationProvider.
     * Lo usa AuthService.login para verificar credenciales.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Entry point: responde 401 JSON cuando un request SIN autenticación toca un endpoint
     * protegido. "No sé quién eres" -> 401 (autenticación), distinto del 403 (autorización).
     */
    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":401,\"message\":\"No autenticado: falta un token válido.\"}");
        };
    }

    /**
     * Access denied handler: 403 JSON cuando un usuario AUTENTICADO no tiene permiso
     * (la regla @PreAuthorize del owner al borrar un proyecto ajeno). Distinto del 401.
     */
    @Bean
    public AccessDeniedHandler restAccessDeniedHandler() {
        return (request, response, ex) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":403,\"message\":\"Sin permiso para esta operación.\"}");
        };
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\dto\\TaskResponse.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\dto\TaskResponse.java`

<details>
<summary>25 lines</summary>

```
package com.taskflow.dto;

import com.taskflow.model.Priority;
import com.taskflow.model.TaskStatus;

import java.time.LocalDate;

/**
 * TaskResponse — el CONTRATO de SALIDA de una tarea (lo que la API devuelve). Es un record: Jackson
 * lo serializa a JSON por sus componentes.
 *
 * "¿Si trae los mismos 8 campos que la entidad, para qué el DTO?" — son casi iguales; el valor
 * es el DESACOPLE. La entidad Task lleva anotaciones JPA (@Entity/@Id...) que NO tienen por qué
 * asomar en el JSON, y hay entidades con campos que JAMÁS deben salir (el passwordHash de User). El
 * contrato de salida se mantiene estable aunque la entidad cambie por dentro.
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        Long projectId,
        Long assigneeId,
        LocalDate dueDate
) {
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\mapper\\TaskMapper.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\mapper\TaskMapper.java`

<details>
<summary>49 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;

/**
 * TaskMapper — el puente entre el CONTRATO (DTOs) y el DOMINIO (entidad Task). Mapeo A MANO con
 * métodos estáticos: barato, visible y testeable. Es una clase de utilidades — constructor privado,
 * no se instancia.
 *
 * Alternativa: MapStruct automatiza este mapeo en el mundo real; aquí se hace a mano para
 * ENTENDER el costo antes de esconderlo detrás de una librería.
 *
 * Nota clave "crear vs rehidratar": aEntidadNueva pasa por la FACTORY Task.crear
 * (aplica "dueDate no en el pasado"); aReemplazo pasa por el CONSTRUCTOR de rehidratación (permite
 * editar una tarea vieja con fecha ya pasada).
 */
public final class TaskMapper {

    private TaskMapper() {
        // no instanciable
    }

    /**
     * POST: DTO de entrada + projectId del PATH -> entidad NUEVA por la factory de negocio.
     * Task.crear fija status=TODO e id=null, y aplica la regla temporal de dueDate. Firma:
     * crear(title, description, priority, dueDate, projectId, assigneeId).
     */
    public static Task aEntidadNueva(TaskRequest req, Long projectId) throws TaskValidationException {
        return Task.crear(req.title(), req.description(), req.priority(),
                req.dueDate(), projectId, req.assigneeId());
    }

    /**
     * PUT (reemplazo COMPLETO): DTO de entrada + el estado y el proyecto ACTUALES -> entidad
     * rehidratada con el MISMO id. Conservamos id, status y projectId (el cliente no los toca por
     * PUT); el resto (title, description, priority, assigneeId, dueDate) viene del request. El
     * constructor de rehidratación valida las invariantes (título, projectId) sin la regla temporal.
     */
    public static Task aReemplazo(Long id, TaskStatus statusActual, Long projectIdActual, TaskRequest req)
            throws TaskValidationException {
        return new Task(id, req.title(), req.description(), statusActual, req.priority(),
                projectIdActual, req.assigneeId(), req.dueDate());
    }

    /** Entidad -> DTO de salida (los 8 campos). La entidad Task NO cruza el controller: cruza esto. */
    public static TaskResponse aResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getPriority(), t.getProjectId(), t.getAssigneeId(), t.getDueDate());
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\service\\TaskOrders.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\service\TaskOrders.java`

<details>
<summary>46 lines</summary>

```
package com.taskflow.service;

import com.taskflow.model.Task;

import java.util.Comparator;

/**
 * TaskOrders — catálogo de ESTRATEGIAS de ordenamiento de tareas (patrón Strategy).
 *
 * Cada constante es una estrategia empaquetada como VALOR (un {@link Comparator}) que se PASA a
 * quien ordena (el contexto: {@code sorted(...)} de los streams). Todo Comparator es ya una
 * estrategia aunque no se le llame así, y sort/sorted es el contexto que la recibe sin saber cuál
 * le tocó. Aquí les damos NOMBRE y las juntamos en un solo lugar reutilizable.
 *
 * {@code TaskService.listar()} de la API ordena con POR_URGENCIA.
 *
 * Clase de utilidades: constructor privado (no se instancia — solo se usan sus constantes).
 */
public final class TaskOrders {

    private TaskOrders() {
        // no instanciable: es un catálogo de constantes
    }

    /**
     * POR_FECHA — la estrategia básica: dueDate ascendente, con las tareas SIN fecha
     * (dueDate null) al FINAL. nullsLast evita el NullPointerException al comparar una fecha null.
     */
    public static final Comparator<Task> POR_FECHA =
            Comparator.comparing(Task::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    /** POR_TITULO — orden alfabético por título, sin distinguir mayúsculas/minúsculas. */
    public static final Comparator<Task> POR_TITULO =
            Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);

    /**
     * POR_URGENCIA — la estrategia compuesta, encadenando comparing/thenComparing:
     *   1) las VENCIDAS primero (estaVencida() == true antes que false),
     *   2) a igualdad, prioridad de mayor a menor (HIGH -> MED -> LOW),
     *   3) a igualdad, dueDate ascendente con las sin fecha al final.
     *
     * Detalle: el orden natural del enum Priority es LOW, MED, HIGH (LOW el menor); por eso
     * reverseOrder() deja HIGH primero. Y reverseOrder() sobre el boolean de estaVencida() deja
     * el true (vencida) antes que el false.
     */
    public static final Comparator<Task> POR_URGENCIA =
            Comparator.comparing(Task::estaVencida, Comparator.reverseOrder())
                    .thenComparing(Task::getPriority, Comparator.reverseOrder())
                    .thenComparing(Task::getDueDate,
                            Comparator.nullsLast(Comparator.naturalOrder()));
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\erick\\taskflow-copilot-erescamillac\\src\\main\\java\\com\\taskflow\\repository\\TaskRepository.java.**

`C:\Users\erick\taskflow-copilot-erescamillac\src\main\java\com\taskflow\repository\TaskRepository.java`

<details>
<summary>34 lines</summary>

```
package com.taskflow.repository;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * TaskRepository — extiende JpaRepository&lt;Task, Long&gt;: save/findById/findAll/deleteById VIENEN
 * GRATIS (+ count/existsById/etc.). NO se implementa nadie: un PROXY de runtime lo hace (la misma
 * "magia" de la inyección de dependencias).
 *
 * La paga de programar contra una interfaz: TaskService/ReportService dependen de ESTE contrato, y
 * sus firmas (Optional&lt;Task&gt; findById, void deleteById) son las de Spring Data. Si cambiara la
 * implementación, el servicio no se tocaría: depende de la interfaz, no de JPA.
 *
 * DERIVED QUERIES: el NOMBRE del método es la query. Gramática findBy + propiedad + And/Not/
 * Containing/IgnoreCase/OrderBy, y countBy. Se validan AL ARRANCAR: un nombre con una propiedad que
 * no existe (p.ej. findByEstado) lanza QueryCreationException y la app NO levanta — error de arranque,
 * no de runtime. Estas seis se prueban en TaskRepositoryTest (@DataJpaTest).
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Tareas en un estado dado (hoy la usan los tests; queda para vistas por estado). */
    List<Task> findByStatus(TaskStatus status);

    /** Tareas de un proyecto (por la columna project_id). La consume ProjectService.tareasDe. */
    List<Task> findByProjectId(Long projectId);

    /** Combina dos criterios con And: tareas de un asignado en un estado. */
    List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    /** LIKE case-insensitive: título que CONTIENE el fragmento (la BD hace el filtrado). */
    List<Task> findByTitleContainingIgnoreCase(String fragment);

    /** El complemento de findByStatus: todas MENOS las de ese estado (Not). Sirve a "pendientes". */
    List<Task> findByStatusNot(TaskStatus status);

    /** Cuenta en la BD (no trae filas para contarlas): conteo por estado. */
    long countByStatus(TaskStatus status);
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Sugerencia | `src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java:39-70` | Tests que prueban algo | Los tests requeridos están presentes. No se cubren todos los casos de la tabla de resultados esperados: búsqueda sin coincidencias (`q=zzz`), consulta en mayúsculas (`q=API`), `q` en blanco por HTTP ni acceso sin token (`401`). El caso `q=api` usa un servicio mockeado, así que no verifica la búsqueda real contra la semilla. | Añadir cobertura para esos casos si se busca verificar el contrato completo, especialmente la seguridad y la respuesta vacía. |

**Casos sin test:** `q=API` → mismos resultados; `q=zzz` → `200 []`; `q=%20%20` → `400` con el mensaje especificado; `q=api` sin token → `401`; búsqueda real contra la semilla para `q=api`.

Veredicto: APROBADO

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
