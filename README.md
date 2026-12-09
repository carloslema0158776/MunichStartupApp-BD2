# MunichStartupApp — Base de Datos II

Proyecto académico de **Base de Datos II** orientado al análisis de inversiones en startups mediante un **Data Warehouse** y una aplicación de escritorio.

## ¿De qué trata?

MunichStartupApp integra información sobre startups, inversores, instituciones, financiación e inversiones. A partir de un modelo operacional (**OLTP**), se diseña un **almacén de datos dimensional** para consultar indicadores, generar reportes y explorar tendencias de inversión.

## Tecnologías utilizadas

- **PostgreSQL / SQL** — esquemas OLTP y Data Warehouse.
- **Pentaho Data Integration (Spoon)** — transformaciones ETL para cargar y relacionar dimensiones y hechos.
- **Java Swing + JDBC** — interfaz gráfica y consultas a PostgreSQL.
- **Apache PDFBox** — exportación de reportes a PDF.
- **Maven** — compilación y gestión de dependencias de la aplicación de escritorio.

## Arquitectura

El Data Warehouse utiliza un **esquema estrella** con la tabla de hechos `dw.fact_inversion`, que almacena el monto invertido y las claves de sus dimensiones:

- `dw.dim_startup`: características de las empresas emergentes.
- `dw.dim_inversor`: información del inversor y sus roles.
- `dw.dim_institucion`: entidades participantes.
- `dw.dim_financiacion`: características y periodos de financiación.
- `dw.dim_tiempo`: fechas y atributos temporales para análisis.

Las transformaciones ETL emplean, entre otras técnicas, `STRING_AGG` para consolidar roles, `COALESCE` para valores faltantes, `ROW_NUMBER` para identificadores y búsquedas a dimensiones para asociar las inversiones.

## Funcionalidades de MunichStartupApp

- Panel ejecutivo con total invertido, número de inversiones y entidades destacadas.
- Gráficos de inversión por startup, institución, tipo de inversor y periodo.
- Reportes por startup, institución, inversor y tiempo.
- Filtros por ubicación, estado de startup, tipo de institución, inversor, año y mes.
- Exportación de reportes en PDF.

## Estructura

```text
├── src/munichstartupapp/  # Código fuente Java Swing
├── pom.xml                # Compilación Maven
├── sql/
│   ├── startup_oltp.sql   # Modelo operacional
│   ├── startup_dw.sql     # Esquema dimensional
│   └── startup_dw_consultas.sql
└── etl/
    ├── proyecto_final_spoon.ktr
    └── hecho_inversion_proyecto_final.ktr
```

## Ejecución local

1. Instalar PostgreSQL, JDK 17 o posterior y Maven. Las transformaciones requieren Pentaho Data Integration (Spoon).
2. Ejecutar [`sql/startup_oltp.sql`](sql/startup_oltp.sql) en la base operacional y [`sql/startup_dw.sql`](sql/startup_dw.sql) en la base del almacén de datos.
3. Cargar datos de prueba en OLTP. En Spoon, configurar las variables `MUNICH_OLTP_DB_HOST`, `MUNICH_OLTP_DB_PORT`, `MUNICH_OLTP_DB_NAME`, `MUNICH_OLTP_DB_USER` y `MUNICH_OLTP_DB_PASSWORD` para el origen y sus equivalentes `MUNICH_DW_DB_*` para el destino. Ejecutar primero `proyecto_final_spoon.ktr` para cargar dimensiones y después `hecho_inversion_proyecto_final.ktr` para cargar las inversiones.
4. Definir `MUNICH_DB_PASSWORD` para Java. Si corresponde, definir `MUNICH_DB_URL` y `MUNICH_DB_USER`. Por defecto la app usa `jdbc:postgresql://localhost:5432/Startup_DW` y el usuario `postgres`.
5. Desde la raíz del repositorio, ejecutar `mvn compile exec:java`.

> **Nota:** Los scripts de creación y las transformaciones forman parte de una entrega académica. Su ejecución integral depende de disponer de datos de prueba compatibles y configurar las conexiones locales. No se ha realizado una prueba de ejecución de extremo a extremo aquí.

## Seguridad y publicación

Las conexiones Java y Pentaho se configuran mediante variables de entorno. El script con los registros originales de población se conserva en la entrega local por contener nombres y datos de contacto.


## Captura de ejecución

Dashboard Swing ejecutado desde una copia local del proyecto. Para la demostración, se cargaron directamente en un almacén PostgreSQL temporal cinco inversiones sintéticas por un total de 245.000. La prueba cubrió el dashboard y su conexión a PostgreSQL. La ejecución de las transformaciones de Pentaho queda pendiente.

![Dashboard de Munich Startup con inversiones sintéticas](screenshots/dashboard-inversiones.jpg)


### Vistas adicionales

- [Reporte por startup](screenshots/reporte-startup.png)
- [Reporte por institución](screenshots/reporte-institucion.png)
- [Reporte por inversor](screenshots/reporte-inversor.png)
- [Reporte por tiempo](screenshots/reporte-tiempo.png)
