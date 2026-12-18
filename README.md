# Desafío Técnico – API de Tipo de Cambio

## Descripción

Microservicio en Java para consumir un servicio externo de tipo de cambio y exponer una API REST que permita convertir montos entre distintas monedas.

---

## Stack Tecnológico

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.0.6 |
| Spring Cloud OpenFeign | 2025.1.1 |
| H2 (base de datos en memoria) | Runtime |
| Spring Data JPA | Incluido |
| Lombok | Incluido |
| Maven | Wrapper incluido |
| JUnit 5 | Pruebas unitarias |
| Mockito | Simulación de dependencias |

---

## Lo que ya está configurado

### Cliente HTTP externo (OpenFeign)

El cliente Feign ya está implementado y apuntando a la API pública de tipo de cambio:

- **Interfaz:** `infrastructure/external/ExchangeRateApiClient.java`
- **DTO de respuesta:** `infrastructure/external/dto/ExchangeRateApiResponse.java`
- **API usada:** `https://v6.exchangerate-api.com/v6`
- **Endpoint:** `GET /{apiKey}/latest/{baseCurrency}`

La clase principal ya tiene habilitado `@EnableFeignClients`.

### Base de datos H2

Datasource, JPA y consola H2 listos en `application.yaml`:

| Parámetro | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:testdb` |
| Usuario | `sa` |
| Password | `password` |
| Consola | `http://localhost:8080/h2-console` |
| DDL | `update` (auto-creación de tablas) |

### Estructura de paquetes sugerida

```
pe.test.exchange
├── domain
│   ├── model           ← Entidades JPA y Value Objects
│   ├── repository      ← Interfaces de repositorio
│   ├── service         ← Contratos y reglas de negocio
│   └── exception       ← Excepciones de dominio
├── application
│   ├── controller      ← Endpoints REST y manejo de errores
│   ├── service         ← Lógica de aplicación
│   └── dto             ← Request / Response
│   └── mapper          ← Transformación de objetos
└── infrastructure
    ├── config          ← Configuración de componentes
    ├── external        ← Cliente Feign (YA IMPLEMENTADO)
    └── persistence     ← Implementaciones de repositorio
```

---

## Lo que debes implementar

### 1. Endpoint de conversión

Exponer `POST /api/conversion` con el siguiente contrato:

**Request:**
```json
{
  "monto": 100,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN"
}
```

**Response:**
```json
{
  "monto": 100,
  "montoConvertido": 370.00,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN",
  "tipoCambio": 3.70
}
```

### 2. Integración con el cliente Feign existente

Usar `ExchangeRateApiClient` para obtener el tipo de cambio real desde:

```
https://v6.exchangerate-api.com/v6/{apiKey}/latest/{baseCurrency}
```

La API Key se configura mediante la variable de entorno `EXCHANGE_RATE_API_KEY`, la cual se obtiene desde `application.yaml` bajo `exchange-rate.api key`. De esta manera, no se expone la clave en el repositorio.

### 3. Persistencia

Almacenar cada conversión en H2 con los siguientes datos:

- Monto original
- Moneda origen / destino
- Tipo de cambio aplicado
- Monto convertido
- Fecha de la operación

---

## Consideraciones de Diseño

- Aplicar **Domain-Driven Design (DDD)** con separación clara de capas
- Manejo adecuado de errores (moneda inválida, servicio externo no disponible)
- Código limpio y mantenible

---

## Cómo ejecutar

### Windows (PowerShell)

Configurar la API Key:

```powershell
$env:EXCHANGE_RATE_API_KEY = Read-Host "Ingresa la API Key"
```

Ingresar la clave proporcionada para el desafío.

Desde la misma terminal y en la raíz del proyecto, ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación levanta en `http://localhost:8080`.

### Linux / macOS (Bash)

```bash
read -rs EXCHANGE_RATE_API_KEY
export EXCHANGE_RATE_API_KEY
./mvnw spring-boot:run
```

### Ejemplo de solicitud desde PowerShell

```powershell
Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/conversion" `
    -ContentType "application/json" `
    -Body '{"monto":100,"monedaOrigen":"USD","monedaDestino":"PEN"}'
```

### Consulta de conversiones en H2

Ingresar a `http://localhost:8080/h2-console` con las credenciales indicadas anteriormente.

```sql
SELECT * FROM CONVERSIONS;
```

Los registros se eliminan al detener la aplicación debido a que H2 está configurado en memoria.


### Manejo de errores

Conversión exitosa: 200
Datos de entrada inválidos: 400
Error interno: 500
Error del servicio externo: 502
Tiempo de espera agotado: 504

## Pruebas realizadas

Se implementaron pruebas con JUnit y Mockito para validar las reglas de negocio, el servicio de aplicación y el comportamiento del proveedor externo mediante dependencias simuladas.

Dentro de la carpeta `src/test/java` se encuentran las siguientes clases de pruebas:

| Clase | Cantidad de pruebas |
|---|---:|
| ConversionDomainServiceTest | 7 |
| CurrencyCodeTest | 5 |
| ConversionServiceTest | 4 |
| FeignExchangeRateProviderTest | 4 |
| ExchangeServiceApplicationTests | 1 |
| **Total** | **21** |

Se obtuvieron 20 pruebas unitarias y una prueba de inicialización del contexto de Spring Boot.

### Ejecución de pruebas

Windows (PowerShell):

```powershell
.\mvnw.cmd clean test
```

Linux / macOS:

```bash
./mvnw clean test
```

### Resultado obtenido

```text
Tests run: 21, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Finalmente, también se realizaron pruebas funcionales del endpoint REST y se verificó el almacenamiento de las conversiones exitosas en H2.

La aplicación levanta en `http://localhost:8080`.
