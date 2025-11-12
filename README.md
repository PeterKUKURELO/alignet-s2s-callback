
<p align="center">
  <img src="https://pay-me.com/wp-content/uploads/2021/08/cropped-cropped-logo-payme.png" alt="Pay-me by Alignet" width="320"/>
</p>

# 💳 Ejemplo de Integración — Notificación Server to Server (S2S)

Este proyecto proporciona un **ejemplo práctico de implementación del callback Server-to-Server (S2S)** del ecosistema **Pay-me by Alignet**, desarrollado en **Java Spring Boot**.  
Su propósito es guiar a los comercios en la correcta **recepción, validación y procesamiento** de las notificaciones S2S enviadas por Alignet tras el flujo de autorización de pago.

---

## 🧭 Descripción general

Cuando una transacción es procesada, **Alignet notifica al comercio** mediante un request **HTTP POST** con una **trama JSON** que contiene el resultado final de la operación.  
Esta notificación incluye una **firma digital (`signature`)** en el header, la cual debe ser validada por el comercio para garantizar la **autenticidad e integridad** de los datos.

El comercio debe:

1. **Exponer un endpoint HTTPS** que reciba la notificación.  
2. **Verificar la firma digital RSA-SHA512** enviada en el header `signature`.  
3. **Procesar y registrar** la información de la transacción.  
4. **Responder con código HTTP `200 OK`** para confirmar la recepción exitosa.

---

## ⚙️ Requisitos del entorno

| Componente | Versión recomendada |
|-------------|---------------------|
| Java | 17 o superior |
| Maven | 3.8+ |
| Spring Boot | 3.x |
| Base de datos | H2, MySQL o PostgreSQL |

---

## 🧩 Estructura del proyecto

```
src/
 └── main/
     ├── java/com/pruebas/alignets2scallback/
     │   ├── controller/ → Controlador REST que recibe la notificación
     │   ├── service/ → Lógica de verificación de firma digital RSA
     │   ├── model/ → Entidad que representa la notificación recibida
     │   └── repository/ → Acceso a la base de datos (JPA)
     └── resources/
         └── application.properties → Configuración de la aplicación
```

---

## 🚀 Ejecución del ejemplo

1. **Clonar el proyecto**

   ```bash
   git clone https://github.com/alignet/example-s2s-callback.git
   cd example-s2s-callback
   ```

2. **Ejecutar el servidor**

   ```bash
   mvn spring-boot:run
   ```

3. **Verificar el inicio**

   El servidor se iniciará en `http://localhost:8080`

   ```
   Servidor Alignet S2S iniciado en http://localhost:8080
   ```

---

## 🔐 Validación de firma digital

Cada notificación enviada por **Alignet** incluye una cabecera llamada **`signature`**, que contiene una firma digital RSA-SHA512 generada con la clave privada de Alignet.

El comercio debe validar esta firma con la **clave pública oficial de Alignet**, asegurando que el contenido JSON no fue modificado.

Ejemplo de verificación en Java:

```java
boolean firmaValida = signatureService.verify(body, signature);
```

- Si la firma **no es válida**, responder con **HTTP 400 Bad Request**.  
- Si la firma **es válida**, continuar con el procesamiento y guardar la información.

---

## 📨 Endpoint de ejemplo

### `POST /api/alignet/callback`

#### Headers

| Campo | Descripción | Tipo |
|--------|--------------|------|
| `signature` | Firma digital RSA-SHA512 enviada por Alignet | String |

#### Body (ejemplo)

```json
{
  "success": "true",
  "merchant_code": "b0deb6f3-e51a-48a7-9268-f1441d46f7bd",
  "merchant_operation_number": "2391645",
  "transaction": {
    "transaction_id": "5hk8rwa3h3cq9oyfs3a28v1ms",
    "state": "AUTORIZADO",
    "amount": "15000",
    "currency": "604"
  },
  "meta": {
    "status": {
      "code": "00",
      "message_ilgn": [
        {
          "locale": "es_PE",
          "value": "Procesado correctamente"
        }
      ]
    }
  }
}
```

#### Respuestas esperadas

| Código | Mensaje | Descripción |
|--------|----------|-------------|
| `200 OK` | `"OK"` | Notificación procesada correctamente |
| `200 OK` | `"Already processed"` | Notificación duplicada |
| `400 Bad Request` | `"Invalid signature"` | Firma no válida |
| `500 Internal Server Error` | `"Internal error"` | Error interno en el servidor del comercio |

---

## 💾 Persistencia (opcional)

El ejemplo incluye una tabla `transaction_notifications` para almacenar los registros recibidos:

| Campo | Descripción |
|--------|-------------|
| `merchantCode` | Código del comercio |
| `merchantOperationNumber` | Número de operación |
| `transactionId` | ID de transacción |
| `state` | Estado (AUTORIZADO, DENEGADO, INVÁLIDO) |
| `amount` | Monto |
| `currency` | Moneda |
| `code` | Código de estado |
| `message` | Mensaje del flujo |
| `receivedAt` | Fecha y hora de recepción |

---

## 🧪 Prueba de integración (Postman)

```bash
curl -X POST http://localhost:8080/api/alignet/callback   -H "Content-Type: application/json"   -H "signature: TU_FIRMA_BASE64"   -d '{
    "merchant_code": "b0deb6f3-e51a-48a7-9268-f1441d46f7bd",
    "merchant_operation_number": "2391645",
    "transaction": {
      "transaction_id": "5hk8rwa3h3cq9oyfs3a28v1ms",
      "state": "AUTORIZADO",
      "amount": "15000",
      "currency": "604"
    },
    "meta": {
      "status": {
        "code": "00",
        "message_ilgn": [{"locale": "es_PE", "value": "Procesado correctamente"}]
      }
    }
  }'
```

---

## 🧠 Flujo de comunicación S2S

1. El **cliente (comercio)** inicia el proceso de pago.  
2. **Alignet** procesa la transacción y obtiene un resultado.  
3. **Alignet** envía una **notificación S2S** al endpoint del comercio.  
4. El **comercio valida la firma digital** (`signature`).  
5. Si la validación es exitosa, guarda la información y responde `HTTP 200 OK`.  
6. Si no se recibe respuesta 200, **Alignet reintentará la notificación** más adelante.

---

## 🔎 Buenas prácticas recomendadas

✅ Implementar el endpoint en HTTPS.  
✅ Validar siempre la firma antes de procesar el JSON.  
✅ Registrar logs de todas las notificaciones recibidas.  
✅ Evitar duplicados mediante el `merchant_operation_number`.  
✅ Responder `HTTP 200 OK` solo cuando el procesamiento haya sido exitoso.  
✅ No incluir información sensible en la respuesta HTTP.

---

## 📘 Recursos y soporte
 
- 📄 [Documentación técnica S2S](https://docs.pay-me.com/pay-me-api-orquestador/v2/notificacion-servertoserver)  
- 📄 [Documentación signature](https://docs.pay-me.com/pay-me-api-orquestador/v2/validacion-del-signature)
- ✉️ **Soporte técnico:** soporte@alignet.com  

---

<p align="center">
  <sub>© 2025 Alignet S.A.C. — Todos los derechos reservados.</sub><br/>
  <sub>Este proyecto se distribuye con fines educativos para facilitar la integración del flujo Server-to-Server (S2S) de Pay-me by Alignet.</sub>
</p>
