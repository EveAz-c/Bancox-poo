# Casos de Prueba

**Proyecto:** Sistema de consola para un banco (Java, POO)
**Ejecución:** casos corridos desde el menú de `app.Main` (Java 17), con datos de prueba en una sola sesión.

---

## Datos de prueba

| Dato | Valor |
|---|---|
| Cliente Ana Martinez | CURP `ANAM900101MDFPPN01`, nacida el 1990-01-01 |
| Cliente Luis Guzman | CURP `LUIS850505HDFRPS02`, nacido el 1985-05-05 |
| Cuenta BX-1 | Ahorro de Ana, saldo inicial $1000, tasa 0.4 |
| Cuenta BX-2 | Corriente de Luis, saldo inicial $500, sobregiro $1000 |
| Cuenta BX-3 | Inversión de Luis, saldo inicial $5000, plazo 90 días, tasa 0.08 |

Estado: **Pasó** si el resultado obtenido coincide con el esperado; **Pendiente** si el resultado esperado depende de una validación que falta implementar.

---

## Clientes (RF-01 a RF-04)

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado | Evidencia | 
|---|---|---|---|---|---|---|---|
| CP-01 | RF-01 | Alta de cliente válido | Opción 1 con los datos de Ana | Cliente registrado | `Cliente registrado: Ana Lopez` | Pasó | ![Evidencia registro cliente](evidencias/casos-prueba/CP-01.png) |
| CP-02 | RF-01, RN-03 | CURP repetida | Opción 1 con la CURP de Ana | Rechazo | `Ya existe un cliente con la misma CURP` | Pasó | ![Evidencia de validacion curp](evidencias/casos-prueba/CP-02.png) |
| CP-03 | RF-01, RN-03 | Cliente menor de 18 años | Opción 1 con nacimiento 2015-01-01 | Rechazo | `El cliente debe ser mayor de 18 años` | Pasó | ![Evidencia validacion edad](evidencias/casos-prueba/CP-03.png) |
| CP-04 | RF-02 | Consulta de cliente existente | Opción 2 con la CURP de Ana | Muestra sus datos | Nombre, dirección, CURP y fecha de nacimiento | Pasó | ![Evidencia consulta con la CURP](evidencias/casos-prueba/CP-04.png) |
| CP-05 | RF-02 | Consulta de CURP inexistente | Opción 2 con `NOEXISTE` | Aviso de que no existe | `No existe un cliente con esa CURP.` | Pasó | ![Evidencia consulta de curp inexistente](evidencias/casos-prueba/CP-05.png) |
| CP-06 | RF-03 | Actualizar teléfono | Opción 2, cambiar teléfono a 5559999999 | Dato actualizado | `Datos actualizados.` | Pasó | ![Evidencia datos actualizados](evidencias/casos-prueba/CP-06.png) |
| CP-07 | RF-04 | Baja de cliente sin cuentas | Opción 3 con un cliente sin cuentas, confirmar S | Cliente dado de baja | `Cliente dado de baja.` | Pasó | ![Evidencia de baja de clientes sin cuentas](evidencias/casos-prueba/CP-07.png) |
| CP-08 | RF-04, RN-10 | Baja de cliente con cuentas activas o con saldo | Opción 3 con Ana | Rechazo | `No se puede dar de baja: el cliente tiene cuentas activas o con saldo` | Pasó | ![Evidencia cliente con cuenta activa](evidencias/casos-prueba/CP-08.png) |

## Cuentas (RF-05, RF-06)

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| CP-10 | RF-05 | Abrir cuenta de ahorro | Opción 4 con Ana, tipo 1, saldo 1000, tasa 0.4 | Cuenta BX-1 creada | `Cuenta creada: BX-1` | Pasó | ![Evidencia cuenta de ahorro](evidencias/casos-prueba/CP-10.png)|
| CP-11 | RF-05 | Abrir cuenta corriente | Opción 4 con Luis, tipo 2, saldo 500, sobregiro 1000 | Cuenta BX-2 creada | `Cuenta creada: BX-2` | Pasó | ![Evidencia cuenta corriente](evidencias/casos-prueba/CP-11.png) |
| CP-12 | RF-05 | Abrir cuenta de inversión | Opción 4 con Luis, tipo 3, saldo 5000, plazo 90, tasa 0.08 | Cuenta BX-3 creada | `Cuenta creada: BX-3` | Pasó | ![Evidencia cuenta inversión](evidencias/casos-prueba/CP-12.png) |
| CP-13 | RF-05, RN-01 | Saldo inicial negativo | Opción 4, tipo 1, saldo -5 | Rechazo | Se creó la cuenta con saldo negativo | Pendiente | ![Evidencia saldo inicial negativo](evidencias/casos-prueba/CP-13.png) |
| CP-14 | RF-06 | Bloquear una cuenta | Opción 5 sobre BX-1, elegir BLOQUEADA | Estado actualizado | `Estado actualizado.` | Pasó | ![Evidencia cambio de estado a bloqueado cuenta](evidencias/casos-prueba/CP-14.png) |
| CP-15 | RF-06 | Reactivar una cuenta bloqueada | Bloquear BX-1 y luego elegir ACTIVA | Estado actualizado | `Estado actualizado.` | Pasó | ![Evidencia cuenta reativada](evidencias/casos-prueba/CP-15.png) |

## Transacciones (RF-07 a RF-10, RF-14)

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| CP-16 | RF-07, RF-10 | Depósito por cajero externo | BX-1, $200, canal 2 | Aplicado, comisión 5 % = $10 | Comprobante #1, `Comision: $10.0` | Pasó | ![Evidencia deposito externo](evidencias/casos-prueba/CP-16.png) |
| CP-17 | RF-07, RN-01 | Depósito con monto cero | BX-1, $0 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia rechazo monto cero](evidencias/casos-prueba/CP-17.png) |
| CP-18 | RF-07, RN-01 | Depósito con monto negativo | BX-1, $-50 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia rechazo saldo negativo](evidencias/casos-prueba/CP-18.png) |
| CP-19 | RF-07, RN-07 | Depósito en cuenta bloqueada | BX-1 bloqueada, $50 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia rechazo cuenta bloqueada](evidencias/casos-prueba/CP-19.png) |
| CP-20 | RF-08, RF-10 | Retiro por cajero propio | BX-1, $100, canal 1 | Aplicado, comisión $0 | Comprobante #3, `Comision: $0.0` | Pasó | ![Evidencia retiro cajero propio](evidencias/casos-prueba/CP-20.png) |
| CP-21 | RF-08, RN-04 | Retiro mayor al saldo en ahorro | BX-1, $1,000,000 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia retiro mayor al saldo rechazado](evidencias/casos-prueba/CP-21.png) |
| CP-22 | RF-08, RN-04 | Sexto retiro del mes en ahorro | Retiro de $10 en BX-1 con cinco retiros ya aplicados | El sexto se rechaza | `Operacion rechazada` | Pasó | ![Evidencia operacion rechaza más retiros de los permitidos](evidencias/casos-prueba/CP-22.png) |
| CP-23 | RF-08, RN-06 | Retiro de inversión antes del vencimiento | BX-3, $100 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia retiro inversion antes fecha](evidencias/casos-prueba/CP-23.png) |
| CP-24 | RF-08, RN-05 | Retiro con sobregiro dentro del límite | BX-2 (saldo $500), $1200 | Aplicado, saldo -$700 | Comprobante #8 aplicado | Pasó | ![Evidencia retiro exitoso sobregiro](evidencias/casos-prueba/CP-24.png) |
| CP-25 | RF-08, RN-05 | Retiro que excede el sobregiro | BX-2, $600 más | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia excede sobregiro](evidencias/casos-prueba/CP-25.png) |
| CP-26 | RF-08, RN-07 | Retiro en cuenta bloqueada | BX-1 bloqueada, $10 | Rechazo | `Operacion rechazada` | Pasó | ![Evidencia rechazo cuenta bloqueada](evidencias/casos-prueba/CP-26.png) |
| CP-27 | RF-09, RF-10 | Transferencia válida | BX-5 a BX-6, $900 | Aplicada, comisión 1 % = $9 | Comprobante #9, `Comision: $9.0` | Pasó | ![Evidencia transferencia valida](evidencias/casos-prueba/CP-27.png) |
| CP-28 | RF-09, RN-08 | Transferencia a la misma cuenta | BX-6 a BX-6, $100 | Rechazo | Se aplicó | Pendiente | ![Evidencia transferencia misma cuenta](evidencias/casos-prueba/CP-28.png) |
| CP-29 | RF-09 | Transferencia a una cuenta inexistente | Destino BX-9 | Aviso de que no existe | `El cliente no tiene la cuenta BX-9.` | Pasó | ![Evidencia cuenta inexistente](evidencias/casos-prueba/CP-29.png) |
| CP-30 | RF-10 | Comisión de manejo de cuenta corriente | Opción 16 sobre BX-2 | Cobro de $100 | `Comision de manejo cobrada: $100.0` | Pasó | ![Evidencia comision manejo](evidencias/casos-prueba/CP-30.png)|
| CP-31 | RF-10 | Comisión de manejo en cuenta que no es corriente | Opción 16 sobre BX-1 | Aviso | `La cuenta no es corriente.` | Pasó | ![Evidencia comision rechazada cuenta no corriente](evidencias/casos-prueba/CP-31.png) |
| CP-32 | RF-10 | Total de comisiones de la sesión | Opción 13 | Suma de las comisiones aplicadas | `Operaciones aplicadas en la sesion: 10`, `Total de comisiones: $20.0` | Pasó | ![Evidencia todas las comisiones](evidencias/casos-prueba/CP-32.png)|

## Intereses e historial (RF-12, RF-13)

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| CP-33 | RF-12 | Interés de ahorro | Opción 11 con Ana, BX-1 con saldo $2050 y tasa 0.4 | 2050 × 0.4 / 12 = $68.33 | `interes: $68.33` | Pasó | ![Evidencia interes ahorro](evidencias/casos-prueba/CP-33.png) |
| CP-34 | RF-12 | Interés de inversión | Opción 11 con Luis, BX-3 | 5000 × 0.08 × 90 / 365 = $98.63 | `interes: $98.63` | Pasó | ![Evidencia interes inversion](evidencias/casos-prueba/CP-34.png)|
| CP-35 | RF-13 | Historial de una cuenta | Opción 15 sobre BX-1, ver todo | Lista los movimientos aplicados | Muestra los 7 movimientos | Pasó | ![Evidencia historial todo](evidencias/casos-prueba/CP-35.png) |
| CP-36 | RF-13 | Historial por cliente | Opción 12 con Ana | Movimientos por cada cuenta | BX-1 con 7 movimientos; BX-4 sin movimientos; BX-5 con 1 transferencia | Pasó | ![Evidencia historial cliente](evidencias/casos-prueba/CP-36.png)|

## Empleados (RF-11)

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| CP-37 | RF-11 | Registrar un cajero | Opción 9, tipo 1, turno MATUTINO | Aparece en la plantilla | `E-1  Carlos Ruiz   (Cajero)` | Pasó | ![Evidencia cajero registrado](evidencias/casos-prueba/CP-37.png)|
| CP-38 | RF-11 | Registrar un ejecutivo bancario | Opción 9, tipo 2, área Cuentas, límite 10000 | Aparece en la plantilla | `E-2  Rosa Diaz   (Ejecutivo bancario)` | Pasó | ![Evidencia ejecutivo bancario](evidencias/casos-prueba/CP-38.png) |
| CP-39 | RF-11 | Quitar un empleado | Opción 10 con `E-1` | Sale de la plantilla | `Empleado removido.` | Pasó | ![Evidencia empleado removido](evidencias/casos-prueba/CP-39.png) |
| CP-40 | RF-11 | Quitar un empleado inexistente | Opción 10 con `E-9` | Aviso | `No existe un empleado con ese numero.` | Pasó | ![Evidencia rechazo empleado inexistente](evidencias/casos-prueba/CP-40.png)|

## Entradas del menú

| ID | Requisito | Caso | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-41 | General | Texto en lugar de número | `abc` en el menú | Rechazo sin cerrar el programa | `Rechazado: For input string: "abc"` | Pasó | ![Evidencia texto en main](evidencias/casos-prueba/CP-41.png)|
| CP-42 | General | Opción fuera del menú | `99` | Aviso | `Esa opcion no esta en el menu.` | Pasó | ![Evidencia fuera del menú](evidencias/casos-prueba/CP-42.png)|

---

## Resumen

| Estado | Casos |
|---|---|
| Pasó | 39 |
| Pendiente | 2 (CP-13, CP-28) |

Los casos pendientes esperan validaciones que todavía no están en el modelo.
