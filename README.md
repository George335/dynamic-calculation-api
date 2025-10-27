# DynamicCalc API

Este proyecto es una API de cálculo dinámico construida con Spring Boot, PostgreSQL, Redis y Docker. Permite realizar operaciones con porcentajes dinámicos, almacenar historial de llamadas y exponer endpoints REST.

## Requisitos Previos

- Tener Docker y Docker Desktop instalados.
- Maven (`mvn`) instalado.
- Java 21.

## Pasos para levantar la solución

### 1. Clonar el repositorio

```bash
git clone <tu-repo-url>
cd dynamic-calculation-api

```

### 2. Construir el JAR

```
mvn clean package -DskipTests
```

### 3. Levantar los contenedores con Docker Compose

```
docker-compose up --build
```

Esto construirá la imagen de la API y levantará los servicios: API, Redis y PostgreSQL (si lo usas).

## Visualizar claves en Redis

### Terminal dentro del contenedor

1. Abrir Docker Desktop
2. Buscar el contenedor llamado `redis-1`
3. Clic en los 3 puntos → `Open in terminal`
4. Ejecutar:
   ```sh
   redis-cli
   keys *
   get [KEY]
   ```

---

## Notas

- Puerto por defecto de la API: `8081`
- Puerto de Redis: `6379`
- Puedes modificar estos valores en el archivo `docker-compose.yml` o `application.yml`


---

© 2025 Jorge Montalvo - Seguro Vehicular