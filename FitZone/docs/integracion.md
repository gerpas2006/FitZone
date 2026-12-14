# Integración · FitZone

Puerto **8082**.

## Lo que expongo

Contrato B · `GET /api/v1/integracion/socios/{dni}/estado`
Lo consume **CoffeeStation**, al crear un pedido con DNI de socio.

Devuelve (200 OK):

```json
{
  "dni": "12345678Z",
  "socioActivo": true,
  "cuotaAlCorriente": true,
  "plan": "PREMIUM"
}
```

Reglas (las decide FitZone):
- `socioActivo` = el socio está en estado `ACTIVO`.
- `cuotaAlCorriente` = no tiene ninguna cuota `PENDIENTE` de un mes ya vencido
  (la del mes en curso no cuenta). Se calcula con una consulta al repositorio.
- Solo viaja el `plan`: ni nombre, ni teléfono, ni importes (minimización RGPD).

Códigos: `200` existe · `400` DNI mal formado · `401` falta/no vale la clave · `404` no es socio.

## Lo que consumo

Contrato C · `POST /api/v1/integracion/bonificaciones`
De **ParkControl** · URL en la prueba: `http://________:8084`

Tras una entrada `PERMITIDO` de un socio con matrícula, FitZone pide la hora
gratis de gimnasio. Los 60 minutos los decide ParkControl, no FitZone.
La respuesta del torno lleva un bloque `integracion` con uno de los cuatro
estados (OK · NO_APLICA · RECHAZADO · NO_DISPONIBLE). **El acceso se registra
siempre**, aunque ParkControl esté caído.

## Pruebas en solitario (perfil `mock`)

Arranque: `./mvnw spring-boot:run -Dspring-boot.run.profiles=mock`
(con `SAFAREYES_PARKCONTROL_URL=http://localhost:8082` apuntando a mi propio simulador).

Disparadores por matrícula del socio:

| Matrícula | Desenlace |
|-----------|-----------|
| `1234BCD` | OK · 60 minutos |
| `0123ABC` | RECHAZADO · el acceso se registra igual |
| `5555ZZZ` | NO_DISPONIBLE (500) |
| `9999ZZZ` | NO_DISPONIBLE en 3 s (timeout) |
| socio sin matrícula | NO_APLICA |

## Prueba conjunta del __/__/____

### 1. Todo bien
(pega aquí la petición y el JSON real de respuesta)

### 2. Rechazado
Matrícula sin ticket activo · ParkControl devuelve 404 · mi respuesta trae
`estado: RECHAZADO` y el acceso se registró igualmente.

### 3. No disponible
El compañero apagó su aplicación · el acceso se registró en ~3 s con
`estado: NO_DISPONIBLE` y sin bonificación.

## Capturas
(consola propia con la línea de Feign y consola del compañero)
