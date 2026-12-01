# Bancox-poo

Sistema bancario Bancox: una aplicación de consola en Java para practicar Programación Orientada a Objetos.

Permite administrar los clientes, las cuentas, las transacciones y los empleados de un banco desde un menú de texto. La información se guarda solo en memoria, por lo que se pierde al cerrar el programa.

## Requisitos

Java 17 o superior.

## Funciones

Clientes: registrar, consultar, actualizar sus datos de contacto y dar de baja. Solo se registran mayores de 18 años con una CURP que no esté repetida.

Cuentas: abrir cuentas de ahorro, corriente o inversión, consultarlas y cambiar su estado (activa, bloqueada o cerrada).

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
    modelo.banco           Banco y sucursales
    modelo.cuentas         Tipos de cuenta, estados e historial
    modelo.personas        Clientes y empleados
    modelo.transacciones   Depósitos, retiros, transferencias y comprobantes

## Evidencias de funcionamiento

[Inserte placeholder de imagen]
