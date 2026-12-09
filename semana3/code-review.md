The change still exposes seed-user passwords in a versioned transcript, violating the repository’s rule against storing passwords in tracked files.

Redact seeded-user passwords from the versioned transcript

semana3/correccion-revision.md
Comment on lines +1422 to +1425

 *   ana   / ana123   / USER  (id 1) — owner del proyecto 1
 *   luis  / luis123  / USER  (id 2) — owner del proyecto 2 (App Movil), NO del 1 -> por eso es el
 *                                    protagonista del 403: borrar el proyecto 1, que es de ana
 *   admin / admin123 / ADMIN (id 3) — puede borrar cualquier proyecto

Redact seeded-user passwords from the versioned transcript
Este transcript nuevo vuelve a versionar las contraseñas de los usuarios semilla (ana123, luis123 y admin123). Aunque sean credenciales de prueba, quedan expuestas en un artefacto permanente del repositorio y contradicen la regla de no escribir contraseñas en archivos versionados; redacta los valores y conserva solo los nombres/roles o referencias a la configuración de pruebas.