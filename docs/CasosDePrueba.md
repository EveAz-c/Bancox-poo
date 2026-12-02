# Casos de prueba

Pruebas manuales hechas desde el menú de consola (`app.Main`). Cada caso empieza con el programa recién abierto.

## Datos de apoyo

| Dato | Valor |
|---|---|
| Cliente Ana | Ana Perez, tel. 2281234567, ana@correo.com, Calle 1, CURP `PEGA900101MVZRRN01`, nacida el 1990-01-01 |
| Cliente Luis | Luis Gomez, tel. 2287654321, luis@correo.com, Calle 2, CURP `GOLU850505HVZMSS02`, nacido el 1985-05-05 |
| Ejecutivo | Jorge Diaz, área Credito, límite de autorización $50000 (queda como `E-1`) |
| Cajero | Marta Ruiz, turno MATUTINO |
| Cuenta de ahorro | Abierta con opción 4, tipo 1, tasa 0.04, autorizada por `E-1` (queda como `BX-1`) |

## Casos

| ID | RF | Descripción | Pasos y datos de entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-01 | RF-01 | Registrar un cliente mayor de edad | Opción 1 con los datos de Ana | `Cliente registrado: Ana Perez` | Igual al esperado | Aprobado |
| CP-02 | RF-01 | Rechazar a un menor de edad | Opción 1 con fecha de nacimiento 2015-01-01 | `Rechazado: El cliente debe ser mayor de 18 años` | Igual al esperado | Aprobado |
| CP-03 | RF-01 | Rechazar una CURP repetida | Registrar a Ana dos veces | `Rechazado: Ya existe un cliente con la misma CURP` | Igual al esperado | Aprobado |
| CP-04 | RF-02 | Listar todos los clientes | Registrar a Ana y a Luis; opción 17 | Se muestran los dos clientes con su rol y sus datos | Igual al esperado | Aprobado |
| CP-05 | RF-03 | Actualizar el teléfono | Opción 2, CURP de Ana, 1, teléfono 2289990000 | `Datos actualizados: telefono 2289990000, ...` | Igual al esperado | Aprobado |
| CP-06 | RF-05 | Abrir una cuenta autorizada por un ejecutivo | Registrar a Ana y al ejecutivo; opción 4, tipo 1, saldo 1000, `E-1`, tasa 0.04 | `Cuenta creada: BX-1` y el total de cuentas abiertas | Igual al esperado | Aprobado |
| CP-07 | RF-05 | Un cajero no autoriza aperturas | Registrar a Ana, al ejecutivo y al cajero (`E-2`); opción 4 con `E-2` | `Apertura no autorizada por Marta Ruiz (Cajero, turno MATUTINO).` | Igual al esperado | Aprobado |
| CP-08 | RF-05 | Saldo inicial mayor al límite del ejecutivo | Opción 4 con saldo 60000 y `E-1` | `Apertura no autorizada por Jorge Diaz (...)` | Igual al esperado | Aprobado |
| CP-09 | RF-07, RF-14 | Depositar por cajero propio | Cuenta `BX-1` con 1000; opción 6, `BX-1`, 500, canal 1 | Comprobante con estado APLICADA y comisión $0.0 | Igual al esperado | Aprobado |
| CP-10 | RF-08 | Retirar más del saldo en ahorro | Cuenta `BX-1` con 1000; opción 7, `BX-1`, 2000, canal 1 | `Operacion rechazada: Retiro{...}` | Igual al esperado | Aprobado |
| CP-11 | RF-08 | Retirar de una inversión antes de su vencimiento | Cuenta de inversión de Luis (90 días, tasa 0.08); opción 7, 100, canal 1 | `Operacion rechazada: Retiro{...}` | Igual al esperado | Aprobado |
| CP-12 | RF-09 | Transferir a la misma cuenta | Opción 8, origen `BX-1`, destino `BX-1`, 100 | `Operacion rechazada: Transferencia{...}` | Igual al esperado | Aprobado |
| CP-13 | RF-06 | Cerrar una cuenta con saldo | Cuenta `BX-1` con 1000; opción 5, `BX-1`, 3 | `Rechazado: No se puede cerrar una cuenta con saldo distinto de cero` | Igual al esperado | Aprobado |
| CP-14 | RF-06 | Eliminar una cuenta que no está cerrada | Cuenta `BX-1` activa; opción 5, `BX-1`, 4 | `Rechazado: Solo se puede eliminar una cuenta cerrada` | Igual al esperado | Aprobado |
| CP-15 | RF-06 | Cerrar y eliminar una cuenta sin saldo | Cuenta `BX-1` con saldo 0; opción 5, 3; opción 5, 4; opción 5 otra vez | `Estado actualizado.`, `Cuenta eliminada junto con su historial.` y luego `No existe la cuenta BX-1.` | Igual al esperado | Aprobado |
| CP-16 | RF-04 | Dar de baja a un cliente con saldo | Cuenta `BX-1` con 1000; opción 3, CURP de Ana, S | `Rechazado: No se puede dar de baja: el cliente tiene cuentas con saldo` | Igual al esperado | Aprobado |
| CP-17 | RF-04 | Dar de baja a un cliente con cuenta activa en cero | Cuenta `BX-1` con saldo 0; opción 3, CURP de Ana, S; opción 17 | `Cliente dado de baja.` y `No hay clientes registrados.` | Igual al esperado | Aprobado |
| CP-18 | RF-10 | Total de comisiones de la sesión | Ahorro de Ana con 5000 e inversión de Luis; retiro de 1000 por cajero externo y transferencia de 1000; opción 13 | 2 operaciones y total de comisiones $60.0 (50 + 10) | Igual al esperado | Aprobado |
| CP-19 | RF-13 | Historial por cliente y por rango de fechas | Depósito de 100 en `BX-1`; opción 12 con la CURP de Ana; opción 15, `BX-1`, 3, del 2026-01-01 al 2026-12-31 | En ambos casos aparece el depósito de $100.0 | Igual al esperado | Aprobado |
| CP-20 | RF-11 | Quitar un empleado de la sucursal | Registrar al ejecutivo; opción 10, `E-1` | `Empleado removido.` y la plantilla queda vacía | Igual al esperado | Aprobado |
| CP-21 | RF-12 | Calcular intereses de un cliente | Ahorro `BX-1` con 1000 y tasa 0.04; opción 11 con la CURP de Ana | Interés de $3.33 (1000 × 0.04 / 12) | Igual al esperado | Aprobado |

Pruebas ejecutadas el 2 de diciembre de 2026. En CP-19 el rango de fechas debe incluir el día en que se hace la prueba.
