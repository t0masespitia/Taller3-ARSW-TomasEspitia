# Taller3-ARSW-TomasEspitia

Taller 3 de Arquitecturas de Software (ARSW). El objetivo fue construir un productor de eventos usando el patrón EDA (Event-Driven Architecture) con Redis Streams en Java 21, sin usar Spring ni ningún framework extra, solo la librería Jedis para conectarse a Redis.

---

## ¿Qué hace este taller?

La aplicación simula un sistema bancario muy básico donde se generan eventos de transferencias entre cuentas. Cada vez que se ejecuta, publica N eventos en un Redis Stream llamado `banco.transferencias`. Esos eventos quedan disponibles para que otros servicios (consumidores) los lean desde tres grupos: `fraude-group`, `notif-group` y `auditoria-group`.

Cada evento tiene estos campos:

| Campo | Descripción |
|---|---|
| `eventType` | Siempre `TransferenciaCreada` |
| `eventId` | UUID aleatorio |
| `transferId` | Identificador secuencial (ej: `tr-1`) |
| `from` | Cuenta origen |
| `to` | Cuenta destino |
| `amount` | Monto en pesos |
| `currency` | Siempre `COP` |
| `createdAt` | Timestamp del momento en que se creó |

---


## Tecnologías usadas

- Java 21
- Maven
- [Jedis 5.1.0](https://github.com/redis/jedis) — cliente Redis para Java
- Redis 7 (corriendo en Docker)

---

## Requisitos previos

- Java 21 instalado
- Maven instalado
- Docker instalado y corriendo

---

## Cómo ejecutar

### 1. Levantar Redis con Docker

```bash
docker run -d --name redis-local -p 6379:6379 redis:7
```

> Si ya tienes un contenedor Redis corriendo en el puerto 6379, puedes saltarte este paso.

### 2. Compilar y empaquetar

```bash
mvn package -DskipTests
```

Esto genera el jar con todas las dependencias incluidas en `target/transferencia-dummy-1.0-SNAPSHOT.jar`.

### 3. Ejecutar el productor

Con valores por defecto (5 eventos, 1 segundo de delay entre cada uno):

```bash
java -jar target/transferencia-dummy-1.0-SNAPSHOT.jar
```

Con argumentos personalizados (cantidad de eventos y delay en ms):

```bash
java -jar target/transferencia-dummy-1.0-SNAPSHOT.jar 10 500
```

### 4. Salida 
![alt text](imagenes/a.png)


---

## Verificar los eventos en Redis

Entrar al redis-cli del contenedor:

```bash
docker exec -it redis-local redis-cli
```

Ver todos los eventos publicados en el stream:

```
XRANGE banco.transferencias - +
```

Ver cuántos mensajes están pendientes por consumir en cada grupo:

```
XPENDING banco.transferencias fraude-group - + 10
XPENDING banco.transferencias notif-group - + 10
XPENDING banco.transferencias auditoria-group - + 10
```
![alt text](imagenes/b.png)

