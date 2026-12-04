# 🚀 Guía de Ejecución - Microservicios Backend

Este documento detalla los pasos necesarios para levantar localmente los microservicios del proyecto (puertos `8082` y `8083`).

## 📋 Requisitos Previos

* **Java JDK 21** instalado y configurado en las variables de entorno.
* **Servidor MySQL / MariaDB** activo localmente (ej. XAMPP, Laragon, Docker o MySQL Workbench).
* **Nota:** Cada microservicio debe ejecutarse en una terminal independiente. No cierres las terminales mientras los servicios estén en uso.

---

## ⚙️ Pasos para levantar los servicios

### 1. Microservicio de Usuarios (Puerto `8082`)
Abre una terminal (PowerShell o terminal integrada de VS Code), ubícate en la carpeta del servicio y ejecuta:

```bash
cd ruta/de/la/carpeta/backend_mockafeteria
./mvnw spring-boot:run
```

> **Verificación:** El servicio estará listo cuando aparezca en consola el mensaje:  
> `Tomcat started on port 8082`

---

### 2. Segundo Microservicio (Puerto `8083`)
Abre una **segunda terminal** (sin cerrar la anterior), navega hasta el directorio del segundo proyecto y ejecuta:

```bash
cd ruta/de/la/carpeta/segundo_microservicio
./mvnw spring-boot:run
```

> **Tip:** Si la nueva terminal se abre dentro de la carpeta del primer microservicio, puedes volver atrás con `cd ..` antes de ingresar a la segunda carpeta.  
> **Verificación:** El servicio estará listo cuando aparezca:  
> `Tomcat started on port 8083`

---

## 🔍 Comprobar estado de los puertos (Windows)

Para confirmar que ambos microservicios están escuchando peticiones correctamente, abre una terminal adicional y ejecuta:

```powershell
netstat -ano | findstr "8082 8083"
```

Si ambos servicios están activos, verás dos registros en estado `LISTENING`.

---

## 🛠️ Solución de problemas frecuentes

* **Error `Unknown database` (Código 1049):**  
  Ocurre si la base de datos aún no existe en tu gestor local. Puedes crearla manualmente ejecutando `CREATE DATABASE nombre_base_datos;` en tu cliente SQL, o asegurarte de que la propiedad `spring.datasource.url` en `application.properties` incluya el parámetro `?createDatabaseIfNotExist=true`.
* **Detener un servicio:**  
  Posiciónate en la terminal correspondiente y presiona `Ctrl + C`.
