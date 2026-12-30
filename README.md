# RentaCar

Aplicación de escritorio educativa para administrar un negocio de alquiler de vehículos. Está desarrollada en Java con una interfaz gráfica Swing y organizada en capas de modelo, vista y controlador (MVC).

## Funcionalidades

- Administración de clientes, empleados, vehículos y temporadas.
- Registro y consulta de reservas con sus vehículos asociados.
- Búsqueda y filtrado de registros desde las ventanas de gestión.
- Cálculo de importes y descuentos de reserva según los datos seleccionados.
- Acceso a MySQL mediante JDBC y procedimientos almacenados.

## Tecnologías

- Java 23 (configuración del proyecto).
- Java Swing para la interfaz de escritorio.
- MySQL y JDBC.
- Apache Ant y Apache NetBeans.
- MySQL Connector/J 9.5.0.
- LGoodDatePicker 11.2.1.

## Requisitos

1. JDK 23 instalado y configurado.
2. MySQL Server en ejecución.
3. La base de datos `rentacar`, con las tablas y procedimientos almacenados que utilizan los modelos. El script está en [`database/rentacar.sql`](database/rentacar.sql).
4. Los archivos `mysql-connector-j-9.5.0.jar` y `LGoodDatePicker-11.2.1.jar` disponibles en la raíz del proyecto (ya referenciados por la configuración de NetBeans).

El script crea las tablas y procedimientos almacenados que invocan los modelos, además de una temporada inicial llamada `General`.

## Configuración de la base de datos

La conexión está centralizada en `src/com/rentacar/model/DataBase.java` y actualmente usa estos valores:

```text
URL:      jdbc:mysql://localhost:3306/rentacar
Usuario:  root
Clave:    (vacía)
```

Ajusta `URL`, `USUARIO` y `CLAVE` allí para que coincidan con tu instalación de MySQL. Importa el script desde una terminal:

```bash
mysql -u root -p < database/rentacar.sql
```

Omite `-p` si tu usuario de MySQL no tiene contraseña. El script selecciona/crea la base `rentacar` y configura su esquema y procedimientos almacenados.

## Ejecución

### Con NetBeans

1. Abre la carpeta del proyecto en NetBeans como proyecto Java con Ant.
2. Verifica que las dos bibliotecas `.jar` estén disponibles y que la configuración de Java use JDK 23.
3. Configura MySQL y la base de datos como se describe arriba.
4. Ejecuta el proyecto. La clase principal configurada es `com.rentacar.main.PrivateClinic`.

### Con Apache Ant

Desde la raíz del proyecto, compila y ejecuta:

```bash
ant clean
ant run
```

La configuración de Ant usa las dependencias locales indicadas en `nbproject/project.properties`.

## Estructura del proyecto

```text
src/com/rentacar/
├── controller/   Controladores de clientes, empleados, reservas, temporadas y vehículos
├── img/          Recursos gráficos de la interfaz
├── main/         Punto de entrada de la aplicación
├── model/        Acceso a datos y lógica de gestión
├── pojo/         Entidades del dominio
└── view/         Ventanas y diálogos Swing
```
