# Andes Outdoor

Aplicación de escritorio para gestionar el arriendo de equipos de camping y montaña. Permite registrar clientes y administrar reservas de carpas, sacos de dormir y cocinillas.

**Integrantes** · Oscar Castillo y Santiago Leal

## Funciones

- Registro y búsqueda de clientes y arriendos.
- Cálculo del costo según el tipo de equipo, sus características y los días de arriendo.
- Seguimiento del arriendo desde Reservado hasta Retirado y Devuelto.
- Persistencia en una base de datos relacional mediante JDBC.

## Cómo ejecutar

Requiere JDK 21, Maven y MySQL.

1. Inicia MySQL. En XAMPP, inicia también Apache si vas a usar phpMyAdmin.
2. Importa [el script MySQL](scripts/andesoutdoor_mysql.sql).
3. Configura las variables de entorno `ANDES_DB_USER` y `ANDES_DB_PASSWORD` antes de iniciar Maven o NetBeans. La conexión predeterminada apunta a `localhost:3306/andes_outdoor`.
4. Abre la carpeta del proyecto en NetBeans como proyecto Maven o ejecuta `mvn javafx:run` desde la carpeta que contiene el `pom.xml`.

## Estructura

Los modelos, controladores, servicios y DAO están en `src/main/java`. Las vistas JavaFX están en `src/main/resources`. Los scripts y el modelo entidad-relación están en `scripts`.

[Modelo entidad-relación](scripts/mer_andes_outdoor.svg)
