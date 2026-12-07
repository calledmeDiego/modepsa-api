# MODEPSA · Backend (Spring Boot)

API REST del **Sistema de Gestión de Ventas y Logística de MODEPSA**. Se encarga de la autenticación de los usuarios, de los permisos según su rol y de las operaciones del negocio: clientes, artículos, inventario por sucursal, ventas y despachos. La aplicación web que la utiliza se encuentra en el repositorio [`modepsa-frontend`](https://github.com/modepsa/modepsa-frontend).

## Aplicación publicada

| Componente | Dirección |
|---|---|
| API (Render) | <https://modepsa-api-visx.onrender.com> |
| Documentación de la API (Swagger) | <https://modepsa-api-visx.onrender.com/swagger-ui/index.html> |
| Aplicación web (Netlify) | <https://modepsa.netlify.app/login> |

El backend funciona en el plan gratuito de Render, que detiene el servicio tras 15 minutos sin uso; por eso, la primera petición después de una pausa puede tardar alrededor de un minuto. La base de datos se mantiene en memoria: en cada reinicio se vuelven a crear el administrador y los datos de prueba, y se pierde la información registrada desde la aplicación (usuarios, ventas y despachos).

### Acceso de prueba

La versión publicada crea automáticamente una cuenta de administrador para el inicio de sesión inicial:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `administrador@modepsa.pe` | `Admin123!` |

Con esta cuenta se puede ingresar a la aplicación web o probar la API en Swagger. Los usuarios vendedor y almacenero se crean desde el módulo **Usuarios**.

## Funciones principales

- Autenticación con JWT y control de acceso por rol.
- Gestión de usuarios, sucursales y clientes.
- Administración de productos terminados, insumos y materias primas.
- Control de inventario por sucursal, con movimientos de stock y alertas de stock mínimo.
- Registro de ventas con reserva de stock y seguimiento de despachos.

## Roles y permisos

Cada usuario tiene un rol, y la API solo le permite las operaciones correspondientes a ese rol. Cualquier otra petición recibe el error 403 (acceso denegado).

| Rol | Permisos |
|---|---|
| Administrador | Gestiona usuarios, sucursales y clientes. Consulta las ventas, el inventario de todas las sucursales y su historial de movimientos. |
| Vendedor | Registra ventas y gestiona clientes. Consulta los productos terminados disponibles y su stock. |
| Almacenero | Gestiona productos, insumos, materias primas y transportes. Controla el inventario de su sucursal (entradas, salidas, stock mínimo y alertas) y despacha las ventas pendientes. |

## Tecnologías

- Java 21 y Spring Boot 4.
- Spring Data JPA con base de datos H2.
- Spring Security con autenticación JWT.
- Swagger (OpenAPI) para la documentación de la API.

## Estructura del proyecto

El código sigue una arquitectura por capas:

```
src/main/
├── java/com/modepsa/modepsa_api/
│   ├── models/          entidades que se guardan en la base de datos
│   ├── repository/      acceso a datos con Spring Data JPA, incluida la búsqueda dinámica de inventario
│   ├── services/        reglas del negocio: validaciones, stock, ventas y despachos
│   ├── controllers/     endpoints de la API y manejo centralizado de errores
│   ├── dto/             datos de entrada y salida de la API, con sus validaciones
│   ├── config/          seguridad: JWT, permisos y CORS
│   └── console/         tareas de arranque: administrador inicial y datos de prueba
└── resources/
    ├── application.properties         configuración local
    └── application-prod.properties    configuración del despliegue (perfil prod)
Dockerfile               imagen para el despliegue
iniciar-backend.ps1      arranque local con la configuración del archivo .env
```

## Requisitos

- **Java 21**. No es necesario instalar Maven, ya que el proyecto incluye el wrapper `mvnw`.
- **Docker** (opcional), solo para probar la imagen de despliegue en local.

## Ejecución en local

### Con el script iniciar-backend.ps1 (recomendado)

La configuración local (base de datos, clave JWT y administrador inicial) se guarda en un archivo `.env`, que no se sube al repositorio. La primera vez se crea a partir del ejemplo y se completan sus valores:

```powershell
Copy-Item .env.example .env       # solo la primera vez
.\iniciar-backend.ps1             # compila si es necesario y arranca en http://localhost:8080
.\iniciar-backend.ps1 -Compilar   # vuelve a compilar después de cambiar el código
```

Si PowerShell bloquea el script, puede ejecutarse con `powershell -ExecutionPolicy Bypass -File .\iniciar-backend.ps1`.

Los valores que quedan vacíos en el `.env` toman los de `application.properties`. El administrador inicial y la sucursal principal se crean solo en el primer arranque; después de ingresar, se recomienda cambiar la contraseña desde **Usuarios → Editar**.

### Con Maven

```powershell
.\mvnw.cmd spring-boot:run
```

En este caso se usan directamente los valores de `application.properties`, con el administrador inicial `admin@modepsa.local`.

En ambos casos, la documentación de la API queda disponible en <http://localhost:8080/swagger-ui/index.html>.

## Configuración

La configuración se controla con variables de entorno:

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `PORT` | Puerto del backend | `8080` |
| `CORS_ORIGENES` | Direcciones del frontend autorizadas a llamar a la API, separadas por coma | `http://localhost:4200` |
| `SPRING_DATASOURCE_URL` | Ubicación de la base de datos | `jdbc:h2:file:./data/modepsa-dev` |
| `MODEPSA_JWT_SECRET` | Clave para firmar los tokens (mínimo 32 caracteres) | Clave de desarrollo; **obligatoria en producción** |
| `MODEPSA_BOOTSTRAP_ADMIN_EMAIL` | Correo del administrador inicial | `admin@modepsa.local` |
| `MODEPSA_BOOTSTRAP_ADMIN_PASSWORD` | Contraseña del administrador inicial | `ChangeMe123!`; **obligatoria en producción** |
| `MODEPSA_DATOS_PRUEBA` | Carga productos, inventario, clientes y transportes de prueba | `false` (en producción, `true`) |

## Despliegue

Render construye la imagen con el `Dockerfile` de la rama `main` y publica una nueva versión cada vez que esa rama cambia. La imagen arranca con el perfil `prod`, que usa la base de datos en memoria, carga los datos de prueba y desactiva la consola de H2.

En Render se definen las variables `MODEPSA_JWT_SECRET`, `MODEPSA_BOOTSTRAP_ADMIN_EMAIL`, `MODEPSA_BOOTSTRAP_ADMIN_PASSWORD` y `CORS_ORIGENES`, esta última con la dirección del frontend publicado.

### Prueba de la imagen en local

Antes de publicar un cambio, la imagen puede probarse en el propio equipo:

```powershell
docker build -t modepsa-api .
docker run --name modepsa-api -p 8080:8080 -e MODEPSA_JWT_SECRET=<clave de 32 caracteres o más> -e MODEPSA_BOOTSTRAP_ADMIN_PASSWORD=<contraseña> modepsa-api
```

El backend queda disponible en `http://localhost:8080`. Para detener y eliminar el contenedor se usa `docker rm -f modepsa-api`.

## Pruebas

```powershell
.\mvnw.cmd test
```

## Uso

### Probar la API en Swagger

1. En `POST /api/auth/login`, ingresar el correo y la contraseña del administrador y ejecutar la petición.
2. Copiar el valor de `accessToken` de la respuesta.
3. Pulsar **Authorize**, pegar el token (sin la palabra `Bearer`) y confirmar.

A partir de ese momento, Swagger envía el token en todas las peticiones.

### Búsqueda de inventario

`GET /api/inventarios` acepta filtros opcionales que pueden combinarse:

- `sucursalId`: inventario de una sucursal.
- `articuloId`: inventario de un artículo.
- `tipo`: tipo de artículo (`PRODUCTO_TERMINADO`, `INSUMO` o `MATERIA_PRIMA`).
- `q`: texto que se busca en el código o el nombre del artículo.

Por ejemplo, la siguiente petición devuelve los productos terminados que contienen "perno":

```
GET /api/inventarios?tipo=PRODUCTO_TERMINADO&q=perno
```

## Proyecto académico

Proyecto desarrollado por el Grupo 3 para el curso Soluciones Web y Aplicaciones Distribuidas.
