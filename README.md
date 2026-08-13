# Sistema de Gestion de Transporte

Proyecto academico: sistema web CRUD en **JSF 2.3 (Mojarra) + PrimeFaces 11 + MySQL**,
con arquitectura MVC, login funcional, menu de navegacion, controles PrimeFaces
variados (DataTable, Dialog, Calendar, Chart) y AJAX (`process`/`update`).

## Requisitos solicitados a la IA

El usuario pidio construir, con ayuda de un asistente de IA (Claude Code) actuando
como "desarrollador certificado", un sistema de gestion de transporte que cumpliera:

- Control de vehiculos, conductores, rutas, mantenimiento, combustible y
  seguimiento GPS.
- CRUD completo (crear, actualizar, eliminar/inactivar, consultar) en cada pantalla.
- Una pantalla con un `datatable` que muestre registros de la base de datos.
- Menu de navegacion entre las opciones.
- Login funcional contra la base de datos.
- Controles variados de PrimeFaces: DataTable, Charts, Dialogs, Calendar, etc.
- Uso de AJAX (`process` y/o `update`).
- Arquitectura MVC para la conexion a base de datos.
- Base de datos administrada con phpMyAdmin (XAMPP).
- Este README documentando los requisitos pedidos a la IA y el plan de trabajo.

## Plan de trabajo realizado

1. **Entorno**: se detecto que XAMPP (Apache/PHP) no puede ejecutar aplicaciones
   Java. Se decidio usar XAMPP unicamente para MySQL + phpMyAdmin, y ejecutar la
   aplicacion JSF con un **Tomcat 9 embebido gestionado por Maven** (plugin
   Cargo), evitando instalar y configurar un servidor de aplicaciones aparte.
   Se instalo Apache Maven 3.9.9 de forma local (JDK 21 ya estaba disponible).
2. **Base de datos**: se diseno el esquema `transporte_db` (`db/transporte_db.sql`)
   con las tablas `usuario`, `vehiculo`, `conductor`, `ruta`, `mantenimiento`,
   `combustible` y `posicion_gps`, con relaciones por llave foranea y borrado
   logico (`activo`) excepto en `posicion_gps` (historico, borrado fisico).
3. **Arquitectura MVC**:
   - `model/`: POJOs de cada entidad.
   - `dao/`: acceso a datos JDBC puro contra MySQL (`util/ConexionMySQL`).
   - `controller/`: managed beans (`@Named @ViewScoped`) que exponen datos y
     acciones a las vistas.
   - `webapp/`: vistas Facelets (`.xhtml`) que usan un `template.xhtml` comun
     con menu de navegacion (`p:menubar`).
4. **Login**: `login.xhtml` + `LoginBean`, valida contra la tabla `usuario` y
   guarda la sesion; `AuthFilter` protege el resto de paginas.
5. **Pantallas CRUD**: una por modulo (vehiculos, conductores, rutas,
   mantenimiento, combustible, gps), cada una con `p:dataTable` (consulta),
   `p:dialog` + `p:commandButton` (crear/editar via AJAX con `process`/`update`),
   `p:confirmDialog` (eliminar/inactivar), `p:selectOneMenu` (relaciones) y
   `p:calendar` (fechas).
6. **Dashboard**: pantalla con `p:lineChart` (gasto de combustible por mes) y
   un `p:dataTable` resumen (ultimas posiciones GPS).
7. **Verificacion end-to-end**: se compilo el proyecto, se levanto con Tomcat
   embebido, se importo la base de datos en phpMyAdmin y se probo el flujo
   completo (login -> dashboard -> cada modulo) contra datos reales de MySQL.

## Estructura del proyecto

```
transporte-jsf/
+-- pom.xml
+-- db/
¦   +-- transporte_db.sql        Script de creacion + datos de ejemplo
+-- src/main/java/com/transporte/
¦   +-- model/                   Entidades (POJOs)
¦   +-- dao/                     Acceso a datos JDBC (MySQL)
¦   +-- util/ConexionMySQL.java  Conexion JDBC
¦   +-- controller/              Managed beans (JSF)
¦   +-- filter/AuthFilter.java   Filtro de sesion
+-- src/main/webapp/
    +-- login.xhtml
    +-- dashboard.xhtml
    +-- vehiculos.xhtml / conductores.xhtml / rutas.xhtml
    +-- mantenimiento.xhtml / combustible.xhtml / gps.xhtml
    +-- WEB-INF/template.xhtml   Layout comun + menu
    +-- WEB-INF/web.xml, faces-config.xml, beans.xml
```

## Como ejecutarlo

### 1. Base de datos (XAMPP / phpMyAdmin)

1. Iniciar el modulo **MySQL** en el panel de control de XAMPP (Apache no es
   necesario para este proyecto).
2. Abrir `http://localhost/phpmyadmin`.
3. Pestana **Importar** -> seleccionar `db/transporte_db.sql` -> Continuar.
   Esto crea la base `transporte_db` con todas las tablas y datos de ejemplo.

Si tu MySQL tiene contrasena para `root`, edita
`src/main/java/com/transporte/util/ConexionMySQL.java` y ajusta `USER`/`PASSWORD`.

### 2. Compilar y ejecutar la aplicacion

Requiere JDK 17+ (se probo con JDK 21) y Maven (incluido/instalado localmente
en este entorno).

```bash
cd transporte-jsf
mvn clean package
mvn cargo:run
```

La primera ejecucion de `cargo:run` descarga automaticamente un Tomcat 9 (no
requiere instalacion manual). Cuando el log muestre
`Tomcat 9.0.83 started on port [8080]`, abrir:

```
http://localhost:8080/transporte/login.xhtml
```

### 3. Credenciales de prueba

- Usuario: `admin`
- Contrasena: `admin123`

## Notas tecnicas

- El "eliminar" de cada modulo es un borrado logico (columna `activo`), excepto
  en Seguimiento GPS, cuyos registros son historicos y se eliminan fisicamente.
- El dashboard calcula el gasto de combustible por mes agrupando en SQL
  (`GROUP BY DATE_FORMAT(fecha, '%Y-%m')`) y lo grafica con `p:lineChart`
  (API Chart.js de PrimeFaces).
- Todas las operaciones de guardar/eliminar en las pantallas CRUD usan AJAX
  (`process="@form"` / `update="..."`) sin recargar la pagina completa.
