# Proyecto final · Semana 3 · GitHub Copilot

Plantilla del documento del proyecto final. Se copia a `semana3/README.md` de tu repo
 `taskflow-copilot-erescamillac` y se llena **con datos de tu repo**: cada sección dice de dónde
 sale cada valor. Borra las líneas que empiezan con `>` cuando termines.

**Alumno:** `Erick Escamilla Charco` · **Usuario de GitHub:** `erescamillac`

## 1. Qué construí

 Marca **una** fila con `x` y borra las otras dos.

| | Feature | Especificación |
|---|---|---|
| [x] | `GET /tasks/search?q=` — buscar tareas por título | [`specs/search.md`](../specs/search.md) |


## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/erescamillac/taskflow-copilot-erescamillac/pull/5`
- **Commit del merge en `main`:** `5e5ca3f (HEAD -> main, origin/main, origin/HEAD) Merge pull request #5 from erescamillac/feature/search`
- **Comentarios de Copilot code review:** `1`

## 3. Cómo lo hice

 Una fila por paso. La columna «Evidencia» apunta a un archivo de esta carpeta o a un comando que
 cualquiera puede repetir.

| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/search` y copié la spec a `Copy-Item $HOME\academyApx26-clase\copilot\dia-5\proyecto-final\specs\search.md specs\` | `git log --oneline main..feature/search` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully` línea 37) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto: APROBADO` línea 1724) |
| Tests | `mvn test` en verde | `[INFO] Tests run: 90, Failures: 0, Errors: 0, Skipped: 0` |
| Comprobación REST | `verificar.ps1` con `casos-search.ps1` (línea 192 de `verificar.ps1`) | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR (`https://github.com/erescamillac/taskflow-copilot-erescamillac/pull/5/changes`) |

## 4. Qué hizo el agente y qué corregí yo

 Una fila por cada cosa que **no** quedó como la pedía la spec o la checklist: la encontró el
 revisor, Copilot code review, un test, `verificar.ps1` o tú leyendo el diff. Si el agente la
 corrigió con un prompt tuyo, dilo; si la corregiste a mano, también. Los hallazgos **falsos**
 (el revisor o Copilot pidieron algo que no hacía falta) también van: en «Qué hizo mal» escribe lo que
 pidieron y en «Cómo quedó» cómo comprobaste que era falso.

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | `Dejó credenciales de prueba de los usuarios semilla (ana123, luis123 y admin123) dentro del archivo semana3/correccion-revision.md` | `Copilot review` | `copilot -p "Lee semana3/code-review.md (fichero en el repo local) y aplica esos comentarios de code review. Puedes cambiar los tests que agregaste en esta rama (git diff main); no modifiques los tests que ya estaban en main. Al terminar corre mvn -q test." --allow-tool=write --allow-tool='shell(mvn:*)' --max-ai-credits 30 --disable-mcp-server taskflow --disable-mcp-server playwright :: cd54743 (origin/feature/search, feature/search) fix: comentarios de Copilot code review` |

**Lo que el agente hizo bien a la primera** (una o dos líneas): `copilot -p "Lee semana3/revision.md y aplica solo los hallazgos <números> de su tabla. Puedes cambiar los tests que agregaste en esta rama (git diff main); no modifiques los tests que ya estaban en main. Al terminar corre mvn -q test." --allow-tool=write --allow-tool='shell(mvn:*)' --max-ai-credits 30 --share semana3\correccion-revision.md --disable-mcp-server taskflow --disable-mcp-server playwright :: Apliqué el hallazgo **#1** con una prueba de integración que verifica la búsqueda real contra la semilla: resultados para 'api' y 'API', lista vacía, consultas en blanco o ausentes y respuesta '401' sin token. No modifiqué pruebas existentes en 'main' :: 'mvn -q test' pasó. :: Session exported to: C:\Users\erick\taskflow-copilot-erescamillac\semana3\correccion-revision.md.`

## 5. Comprobaciones REST

 Pega completa la salida de
 `pwsh -NoProfile -File .github/skills/verificar-taskflow/verificar.ps1` en la rama `main` después
 del merge (la última línea es `RESULTADO:`).

```text
PS C:\Users\erick\taskflow-copilot-erescamillac> pwsh -NoProfile -File .github/skills/verificar-taskflow/verificar.ps1
Repositorio: C:\Users\erick\taskflow-copilot-erescamillac
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 35000). Esperando a que /info responda...
App lista en 9 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /tasks/search?q=api devuelve 9 y 5, en ese orden
[OK]    GET /tasks/search?q=API devuelve lo mismo (no distingue mayúsculas)
[OK]    GET /tasks/search?q=zzz devuelve 200 con []
[OK]    GET /tasks/search?q=(espacios) responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin q responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin token responde 401
App detenida (PID 35000).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 14/14 OK
```

## 6. Créditos de la semana

 **De dónde sale cada número.** El total del mes: `https://github.com/settings/billing`, en el
 resumen por producto, el de Copilot (con **View details** ves el detalle). Los del proyecto final:
 la línea `AI Credits` que imprime cada `copilot -p` al terminar.

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `46.77` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.92` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `2.3` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `2.12` |
