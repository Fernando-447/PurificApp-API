# Purificapp-api

API RESTful desarrollada con Ktor para la gestión de la aplicación de purificadoras de agua "PurificApp". Este backend maneja la lógica de negocio, autenticación de usuarios, gestión de pedidos y comunicación con la base de datos MySQL.

## 🚀 Características Principales

*   **Autenticación Segura:** Gestión de usuarios (clientes, repartidores, administradores) con JWT.
*   **Gestión de Pedidos:** Creación, actualización y seguimiento de pedidos de agua.
*   **Geolocalización:** Almacenamiento y recuperación de direcciones de entrega.
*   **Catálogo de Productos:** Administración de productos y precios.
*   **Estadísticas:** Endpoints para reportes de ventas y actividad.

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje:** Kotlin
*   **Framework:** Ktor (Server)
*   **Base de Datos:** MySQL
*   **ORM:** Exposed
*   **Serialización:** Kotlinx Serialization (JSON)
*   **Build Tool:** Gradle (Kotlin DSL)

## 📋 Requisitos Previos

*   JDK 11 o superior
*   MySQL Server corriendo localmente o en remoto
*   IntelliJ IDEA (Recomendado)

## 🔧 Instalación y Ejecución

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/tu-usuario/purificapp-api.git
    cd purificapp-api
    ```

2.  **Configurar Base de Datos:**
    Asegúrate de tener una base de datos MySQL creada y actualiza las credenciales en el archivo de configuración (si aplica) o variables de entorno.

3.  **Ejecutar el servidor:**
    ```bash
    ./gradlew run
    ```
    El servidor iniciará en `http://0.0.0.0:8080`.

4.  **Exponer con Ngrok (Opcional/Remoto):**
    Si necesitas acceder a la API desde un dispositivo físico o internet:
    ```bash
    ngrok http 8080
    ```
    Copia la URL generada (ej. `https://xxxx-xx-xx.ngrok-free.app`) y actualízala en la configuración de la App Móvil.

## 📂 Estructura del Proyecto

*   `src/main/kotlin/models`: Clases de datos y tablas de la base de datos.
*   `src/main/kotlin/routes`: Definición de endpoints de la API.
*   `src/main/kotlin/services`: Lógica de negocio y acceso a datos.
*   `src/main/kotlin/plugins`: Configuración de Ktor (Routing, Serialization, Security).

## 📄 Licencia

© 2026 Vega Negrete Fernando. Todos los derechos reservados.

Este proyecto fue desarrollado como parte del curso de Desarrollo de Aplicaciones Móviles en la UTNG.
El código fuente es privado y no se permite su uso, distribución o modificación sin autorización del autor.
