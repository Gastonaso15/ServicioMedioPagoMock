# ServicioMedioPagoMock

API REST mock de un sistema externo de medio de pago para pruebas de integracion, implementada con Jakarta EE para despliegue en WildFly.

## Objetivo

Simular autorizaciones de pago con los siguientes comportamientos:

- Retornar solamente si el pago fue aprobado o rechazado.
- Permitir resultados aleatorios.
- Priorizar pagos aceptados sobre rechazados en una relacion 5:1.
- Definir reglas fijas por numero de tarjeta para facilitar escenarios de testing.

## Endpoints

### 1) Autorizar pago

- **Metodo:** `POST`
- **URL:** `/api/pagos/autorizar`
- **Body:**

```json
{
  "idCliente": "cli-1",
  "numeroTarjeta": "4111111111111111",
  "monto": 100.50
}
```

- **Respuesta aprobada (HTTP 200):**

```json
{
  "estado": "APROBADO"
}
```

- **Respuesta rechazada (HTTP 402):**

```json
{
  "estado": "RECHAZADO"
}
```

- **Respuesta si tiene deuda pendiente (HTTP 402):**

```json
{
  "estado": "RECHAZADO"
}
```

### 2) Pagar deuda pendiente

- **Metodo:** `POST`
- **URL:** `/api/pagos/deuda/pagar`
- **Body:**

```json
{
  "numeroTarjeta": "4000000000000002"
}
```

- **Respuesta (HTTP 200):**

```json
{
  "estado": "APROBADO"
}
```

## Reglas de simulacion implementadas

- Tarjeta `4111111111111111`: siempre aprobada.
- Tarjeta `4000000000000002`: siempre rechazada.
- Cualquier otra tarjeta: resultado aleatorio con sesgo configurable.
- Configuracion por defecto:
    - `mock.payment.accepted-ratio=5`
    - `mock.payment.rejected-ratio=1`

## Proceso de implementacion

1. **Base del proyecto**
    - Se reemplazo el arquetipo Maven inicial por una aplicacion Jakarta EE.
    - Se definio empaquetado `war`, Java 17 y dependencia `jakarta.jakartaee-api`.

2. **Diseno del contrato REST**
    - Se expuso la API con JAX-RS (`/api/pagos`) para WildFly.
    - Se crearon DTOs para solicitudes y respuestas con Bean Validation.

3. **Reglas de negocio**
    - Se implementaron reglas fijas por tarjeta para escenarios repetibles.
    - Se agrego algoritmo random con prioridad de aprobados 5:1.
    - Se simplifico la respuesta para retornar unicamente `estado`.

4. **Nuevo requerimiento funcional (deuda pendiente)**
    - Se incorporo almacenamiento en memoria de tarjetas bloqueadas por rechazo.
    - Se agrego endpoint explicito para saldar deuda y habilitar nuevas cargas.
    - Se responde `RECHAZADO` cuando existe deuda activa.

5. **Calidad**
    - Se agregaron pruebas de integracion para:
        - aprobacion fija;
        - bloqueo por deuda tras rechazo;
        - rehabilitacion posterior al pago de deuda.

## Punto 5 - Analisis de complicaciones y propuesta de resolucion

### Que complicaciones trae este requerimiento

1. **Statefulness del servicio**
    - El backend deja de ser totalmente stateless porque debe recordar que clientes/tarjetas quedaron bloqueados.

2. **Consistencia en ambientes distribuidos**
    - Si hay varias instancias (escalado horizontal), un bloqueo guardado solo en memoria no se replica automaticamente.

3. **Concurrencia e idempotencia**
    - Puede haber operaciones concurrentes sobre la misma tarjeta (autorizar y pagar deuda al mismo tiempo).
    - Reintentos de red pueden duplicar solicitudes si no se diseña idempotencia.

4. **Definicion del sujeto de deuda**
    - Debe definirse claramente si la deuda se asocia a tarjeta, cliente, cuenta o combinacion de estos.
    - Esa decision impacta reglas, modelo de datos y trazabilidad.

5. **Auditoria y trazabilidad**
    - Al bloquear operaciones, es importante registrar cuando y por que se bloqueo/desbloqueo.

### Como resolveria el problema

1. **Persistencia centralizada**
    - Llevar estado de deuda a una base transaccional o cache distribuida (por ejemplo Postgres o Redis), en lugar de memoria local.

2. **Modelo explicito de estado**
    - Crear entidad de deuda con estados (`ACTIVA`, `SALDADA`) y metadatos (fecha, motivo, operacion origen).

3. **Operaciones atomicas**
    - Envolver autorizacion y cambio de estado en transacciones, o usar locks optimistas/pesimistas segun la tecnologia.

4. **Idempotencia**
    - Agregar `idempotency-key` por solicitud para evitar dobles cargos o dobles desbloqueos.

5. **Eventos y monitoreo**
    - Emitir eventos de `pago_rechazado` y `deuda_saldada` para auditoria, soporte y reconciliacion.

6. **En este mock**
    - Se implemento la version simplificada en memoria para pruebas locales.
    - En una evolucion productiva, migrar este estado a almacenamiento compartido seria obligatorio.

## Build y despliegue en WildFly

```bash
mvn clean package
```

El artefacto generado para desplegar es:

- `target/ServicioMedioPagoMock-1.0.0.war`

Ejemplo de despliegue local (si tenes `jboss-cli.sh`):

```bash
$WILDFLY_HOME/bin/jboss-cli.sh --connect --command="deploy target/ServicioMedioPagoMock-1.0.0.war --force"
```

## Testing

```bash
mvn test
```
