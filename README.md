# MODEPSA API

API REST para apoyar la gestión de ventas de MODEPSA.

## Funciones principales

- Gestión de usuarios, roles, sucursales y clientes.
- Administración de productos, insumos y materias primas.
- Control de inventario y movimientos de stock.
- Registro de ventas y seguimiento de despachos.

## Tecnologías

Java 21, Spring Boot, Spring Data JPA, Spring Security, JWT, H2 y Swagger/OpenAPI.

## Ejecución

### Con iniciar-backend.ps1 (recomendado)

La configuración local (base de datos, clave JWT y administrador inicial) va en un archivo `.env`, que no se sube al repositorio.

```powershell
Copy-Item .env.example .env       # solo la primera vez; luego complete sus valores
.\iniciar-backend.ps1             # compila si hace falta y arranca en http://localhost:8080
.\iniciar-backend.ps1 -Compilar   # vuelve a compilar después de cambiar el código
```

Si PowerShell bloquea el script: `powershell -ExecutionPolicy Bypass -File .\iniciar-backend.ps1`.

Los valores vacíos del `.env` usan los de `application.properties`. El administrador inicial y la sucursal principal se crean solo la primera vez; después de ingresar, cambie la contraseña desde **Usuarios → Editar**.

### Con Maven

```powershell
.\mvnw.cmd spring-boot:run
```

Usa los valores de `application.properties` (administrador inicial `admin@modepsa.local`).

La documentación interactiva de la API está disponible en:

<http://localhost:8080/swagger-ui/index.html>
