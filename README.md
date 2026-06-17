# Supplier Management System - Frontend

Este proyecto es una aplicación web desarrollada con **Angular** para la gestión de proveedores (registro manual y carga masiva mediante archivos).

## 🚀 Características
* **Listado de Proveedores:** Visualización en tiempo real de los proveedores registrados.
* **Registro Manual:** Formulario con validación para crear nuevos proveedores.
* **Carga Masiva:** Funcionalidad para subir archivos y procesar múltiples registros.
* **Interfaz Responsiva:** Diseño construido con Bootstrap para una experiencia fluida en cualquier dispositivo.
* **Feedback de Usuario:** Notificaciones de estado (éxito/error) y estados de carga (spinners).

## 🛠 Tecnologías Utilizadas
* **Framework:** Angular 18+ (Standalone Components).
* **Estilos:** Bootstrap 5.
* **HTTP Client:** Angular HttpClient (con `provideHttpClient` y `withFetch`).
* **Estado:** RxJS para manejo de flujos asíncronos.

## ⚙️ Configuración y Ejecución

### Requisitos previos
* Node.js (v18 o superior recomendado)
* Angular CLI (`npm install -g @angular/cli`)

### Instalación
1. Clona el repositorio:
   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd suppliermanagement-frontend
## ⚙️ Configuración del Backend (API REST)
Esta aplicación consume una API desarrollada en Java con **Spring Boot**.

### Requisitos previos
* **JDK 17 o superior**
* **Maven 3.x**
* **Base de Datos:** (Ej: MySQL, PostgreSQL o H2 para desarrollo)

### Ejecución
1. Navega a la carpeta del backend:
   ```bash
   cd backend

2. Configura tu conexión a base de datos en `src/main/resources/application.properties`.
3. Inicia el servidor:
   ```bash
   mvn spring-boot:run

*La API estará escuchando en `http://localhost:8080`.*

---

## 🔌 API Endpoints
El sistema expone los siguientes puntos de acceso para la gestión de proveedores:

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/suppliers` | Obtiene la lista completa de proveedores. |
| `POST` | `/api/suppliers/manual` | Registra un nuevo proveedor manualmente. |
| `POST` | `/api/suppliers/upload-archivo` | Procesa un archivo para carga masiva. |

---

## 🏗 Arquitectura y Flujo de Datos


El sistema sigue un modelo de integración donde el frontend (Angular) consume servicios REST del backend (Spring Boot). Los datos se transfieren principalmente en formato JSON, excepto en la carga de archivos, donde se utiliza `FormData` para el manejo de archivos binarios.

## 🔐 Configuración CORS
El backend incluye una configuración de **CORS** para permitir las peticiones desde el cliente Angular. Asegúrate de tener habilitado el origen correspondiente en tu controlador:

```java
@CrossOrigin(origins = "http://localhost:4200")