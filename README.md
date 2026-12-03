# Bancox-poo

Sistema bancario Bancox: una aplicación de consola en Java para practicar Programación Orientada a Objetos.

Permite administrar los clientes, las cuentas, las transacciones y los empleados de un banco desde un menú de texto. La información se guarda solo en memoria, por lo que se pierde al cerrar el programa.

## Integrantes

| Nombre | Matrícula | Usuario de GitHub |
|---|---|---|
| Andy Corro Quezada| S25018136 | AndyCQ6 |
| Jorge Emiliano Hernandez Martinez | S25018133 | An1he |
| Evelyn Pérez Uscanga | S24016727 | EveAz-c |

## Video

Demostración del funcionamiento: [(link)](https://drive.google.com/file/d/1QfSyKr-J3QcgufeGWiYgjgZceOhc38Tl/view?usp=sharing)

## Requisitos

Java 17 o superior.

## Cómo ejecutarlo

Desde la carpeta raíz del proyecto:

    javac -d out $(find src -name "*.java")
    java -cp out app.Main

En Windows (PowerShell):

    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out app.Main

También se puede abrir la carpeta en IntelliJ IDEA y ejecutar la clase `app.Main`.

La opción 14 del menú ejecuta un escenario de demostración con datos de ejemplo. Para abrir una cuenta (opción 4) primero hay que registrar un ejecutivo bancario (opción 9), porque es quien autoriza la apertura.

## Funciones

Clientes: registrar, listar, consultar, actualizar sus datos de contacto y dar de baja. Solo se registran mayores de 18 años con una CURP que no esté repetida.

Cuentas: abrir cuentas de ahorro, corriente o inversión con la autorización de un ejecutivo, consultarlas, cambiar su estado (activa, bloqueada o cerrada) y eliminar las cuentas cerradas.

Transacciones: depósitos, retiros y transferencias, con su comprobante.

Empleados: registrar cajeros y ejecutivos bancarios, asignarlos a la sucursal y quitarlos.

Consultas: intereses, historial por cliente, historial por cuenta (completo, por día o por rango de fechas) y total de comisiones de la sesión.

## Reglas principales

La cuenta de ahorro no admite saldo negativo y permite hasta 5 retiros; las transferencias que salen de ella también cuentan. Su interés mensual es saldo por tasa entre 12.

La cuenta corriente permite sobregiro hasta su límite, no genera interés y tiene una comisión de manejo de $100 que se cobra desde el menú.

La cuenta de inversión no permite retiros antes de su vencimiento. Su interés es saldo por tasa anual por días del plazo, entre 365.

Las comisiones dependen del canal: cajero propio 0 %, cajero externo 5 % y transferencia 1 %. En un depósito se descuentan del monto; en un retiro o una transferencia se cobran aparte.

## Estructura

El código está en la carpeta src:

    app                    Punto de entrada y menú de consola
    servicio               Aplicación de operaciones y total de comisiones
    excepciones            Excepción propia para las reglas de negocio
    modelo.banco           Banco y sucursales
    modelo.cuentas         Tipos de cuenta, estados e historial
    modelo.personas        Clientes y empleados
    modelo.transacciones   Depósitos, retiros, transferencias y comprobantes

Los atributos de instancia son `protected`, como pide el enunciado. Los contadores y constantes `static` (`totalCuentas`, `contador`, `totalEmitidos`, `LIMITE_RETIROS`, etc.) se dejan `private` para que ninguna clase hija pueda alterar el conteo ni las reglas fijas.

## Documentación

- [Requisitos funcionales](docs/RequisitosFuncionales.md)
- [Investigación del dominio](docs/Investigacion.md)
- [Casos de prueba](docs/CasosDePrueba.md)
- [Diagrama de clases (draw.io)](docs/diagramas/diagrama-clases-banco.drawio)

## Evidencias de funcionamiento

Capturas de la consola al ejecutar `app.Main`. Cada caso de prueba corresponde a la tabla de [casos de prueba](docs/CasosDePrueba.md). Los datos previos de cada caso (clientes, ejecutivo y cuentas) se registran antes de la captura, y entre un paso y otro se omite el menú, que aparece completo en la primera captura.

### Menú principal

![Menú principal](docs/capturas/menu.png)

### Escenario de demostración (opción 14)

![Escenario de demostración](docs/capturas/demostracion.png)

### Casos de prueba

#### CP-01 · RF-01 · Registrar un cliente mayor de edad

![CP-01](docs/capturas/CP-01.png)

#### CP-02 · RF-01 · Rechazar a un menor de edad

![CP-02](docs/capturas/CP-02.png)

#### CP-03 · RF-01 · Rechazar una CURP repetida

![CP-03](docs/capturas/CP-03.png)

#### CP-04 · RF-02 · Listar todos los clientes

![CP-04](docs/capturas/CP-04.png)

#### CP-05 · RF-03 · Actualizar el teléfono de un cliente

![CP-05](docs/capturas/CP-05.png)

#### CP-06 · RF-05 · Abrir una cuenta autorizada por un ejecutivo

![CP-06](docs/capturas/CP-06.png)

#### CP-07 · RF-05 · Un cajero no autoriza aperturas

![CP-07](docs/capturas/CP-07.png)

#### CP-08 · RF-05 · Saldo inicial mayor al límite del ejecutivo

![CP-08](docs/capturas/CP-08.png)

#### CP-09 · RF-07, RF-14 · Depositar por cajero propio

![CP-09](docs/capturas/CP-09.png)

#### CP-10 · RF-08 · Retirar más del saldo en ahorro

![CP-10](docs/capturas/CP-10.png)

#### CP-11 · RF-08 · Retirar de una inversión antes de su vencimiento

![CP-11](docs/capturas/CP-11.png)

#### CP-12 · RF-09 · Transferir a la misma cuenta

![CP-12](docs/capturas/CP-12.png)

#### CP-13 · RF-06 · Cerrar una cuenta con saldo

![CP-13](docs/capturas/CP-13.png)

#### CP-14 · RF-06 · Eliminar una cuenta que no está cerrada

![CP-14](docs/capturas/CP-14.png)

#### CP-15 · RF-06 · Cerrar y eliminar una cuenta sin saldo

![CP-15](docs/capturas/CP-15.png)

#### CP-16 · RF-04 · Dar de baja a un cliente con saldo

![CP-16](docs/capturas/CP-16.png)

#### CP-17 · RF-04 · Dar de baja a un cliente con cuenta activa en cero

![CP-17](docs/capturas/CP-17.png)

#### CP-18 · RF-10 · Total de comisiones de la sesión

![CP-18](docs/capturas/CP-18.png)

#### CP-19 · RF-13 · Historial por cliente y por rango de fechas

![CP-19](docs/capturas/CP-19.png)

#### CP-20 · RF-11 · Quitar un empleado de la sucursal

![CP-20](docs/capturas/CP-20.png)

#### CP-21 · RF-12 · Calcular intereses de un cliente

![CP-21](docs/capturas/CP-21.png)
