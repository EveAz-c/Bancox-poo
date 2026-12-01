package app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import modelo.banco.Banco;
import modelo.banco.Sucursal;
import modelo.cuentas.Cuenta;
import modelo.cuentas.CuentaAhorro;
import modelo.cuentas.CuentaCorriente;
import modelo.cuentas.CuentaInversion;
import modelo.cuentas.EstadoCuenta;
import modelo.cuentas.HistorialMovimientos;
import modelo.personas.Cajero;
import modelo.personas.Cliente;
import modelo.personas.EjecutivoBancario;
import modelo.personas.Empleado;
import modelo.transacciones.Canal;
import modelo.transacciones.Comisionable;
import modelo.transacciones.Deposito;
import modelo.transacciones.EstadoTransaccion;
import modelo.transacciones.Retiro;
import modelo.transacciones.Transaccion;
import modelo.transacciones.Transferencia;

/**
 * Punto de entrada de Bancox. Menu de consola que se repite hasta elegir salir.
 * Solo pide datos y muestra resultados: las reglas de negocio viven en el modelo.
 */
public class Main {

    private static final Scanner ENTRADA = new Scanner(System.in);

    private static Banco banco;
    private static Sucursal sucursal;
    private static List<Comisionable> operacionesAplicadas = new ArrayList<>();

    private static int consecutivoCuenta = 0;
    private static int consecutivoEmpleado = 0;

    public static void main(String[] args) {
        banco = new Banco("Bancox", "BXO010101AB1");
        sucursal = banco.crearSucursal("S-001", "Matriz", "Av. Principal 100");

        int opcion = -1;
        while (opcion != 0) {
            mostrarMenu();
            try {
                opcion = leerEntero("Opcion");
                ejecutarOpcion(opcion);
            } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException e) {
                System.out.println("Rechazado: " + e.getMessage());
            }
        }
        System.out.println("Hasta luego.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("========== BANCOX ==========");
        System.out.println(" 1. Registrar cliente");
        System.out.println(" 2. Consultar y actualizar un cliente");
        System.out.println(" 3. Dar de baja a un cliente");
        System.out.println(" 4. Abrir cuenta (ahorro, corriente o inversion)");
        System.out.println(" 5. Consultar una cuenta y cambiar su estado");
        System.out.println(" 6. Depositar");
        System.out.println(" 7. Retirar");
        System.out.println(" 8. Transferir entre cuentas");
        System.out.println(" 9. Registrar empleado y asignarlo a la sucursal");
        System.out.println("10. Quitar empleado de la sucursal");
        System.out.println("11. Calcular intereses de las cuentas de un cliente");
        System.out.println("12. Consultar historial de movimientos de un cliente");
        System.out.println("13. Total de comisiones de la sesion");
        System.out.println("14. Ejecutar escenario de demostracion");
        System.out.println("15. Consultar historial de una cuenta (todo, por dia o por rango)");
        System.out.println("16. Cobrar comision de manejo (cuenta corriente)");
        System.out.println(" 0. Salir");
    }

    private static void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrarCliente();
            case 2 -> consultarYActualizarCliente();
            case 3 -> darDeBajaCliente();
            case 4 -> abrirCuenta();
            case 5 -> consultarCuenta();
            case 6 -> depositar();
            case 7 -> retirar();
            case 8 -> transferir();
            case 9 -> registrarEmpleado();
            case 10 -> quitarEmpleado();
            case 11 -> {
                Cliente cliente = pedirCliente();
                if (cliente != null) {
                    mostrarIntereses(cliente);
                }
            }
            case 12 -> {
                Cliente cliente = pedirCliente();
                if (cliente != null) {
                    mostrarHistorial(cliente);
                }
            }
            case 13 -> mostrarTotalComisiones();
            case 14 -> ejecutarDemostracion();
            case 15 -> consultarHistorialCuenta();
            case 16 -> cobrarComisionManejo();
            case 0 -> { }
            default -> System.out.println("Esa opcion no esta en el menu.");
        }
    }

    // ---------- Clientes ----------

    private static void registrarCliente() {
        String nombre = leerTexto("Nombre");
        String apellido = leerTexto("Apellido");
        String telefono = leerTexto("Telefono");
        String correo = leerTexto("Correo");
        String direccion = leerTexto("Direccion");
        String curp = leerTexto("CURP").toUpperCase();
        LocalDate nacimiento = leerFecha("Fecha de nacimiento (AAAA-MM-DD)");

        Cliente cliente = new Cliente(nombre, apellido, telefono, correo, direccion, curp, nacimiento);
        banco.registrarCliente(cliente);
        System.out.println("Cliente registrado: " + cliente.getNombreCompleto());
    }

    private static void consultarYActualizarCliente() {
        Cliente cliente = pedirCliente();
        if (cliente == null) {
            return;
        }
        System.out.println(cliente.getNombreCompleto() + " - " + cliente);
        System.out.println("1. Cambiar telefono  2. Cambiar correo  3. Cambiar direccion  0. Volver");
        switch (leerEntero("Opcion")) {
            case 1 -> cliente.setTelefono(leerTexto("Nuevo telefono"));
            case 2 -> cliente.setCorreo(leerTexto("Nuevo correo"));
            case 3 -> cliente.setDireccion(leerTexto("Nueva direccion"));
            default -> {
                return;
            }
        }
        System.out.println("Datos actualizados.");
    }

    private static void darDeBajaCliente() {
        String curp = leerTexto("CURP del cliente").toUpperCase();
        if (!leerTexto("Confirmar la baja (S/N)").equalsIgnoreCase("S")) {
            System.out.println("Operacion cancelada.");
            return;
        }
        if (banco.eliminarCliente(curp)) {
            System.out.println("Cliente dado de baja.");
        } else {
            System.out.println("No existe un cliente con esa CURP.");
        }
    }

    // ---------- Cuentas ----------

    private static void abrirCuenta() {
        Cliente titular = pedirCliente();
        if (titular == null) {
            return;
        }
        System.out.println("Tipo de cuenta: 1. Ahorro  2. Corriente  3. Inversion");
        int tipo = leerEntero("Tipo");
        if (tipo < 1 || tipo > 3) {
            System.out.println("Tipo de cuenta no valido.");
            return;
        }
        double saldoInicial = leerDecimal("Saldo inicial");
        String numero = siguienteNumeroCuenta();

        Cuenta cuenta;
        if (tipo == 1) {
            double tasa = leerDecimal("Tasa de interes anual (ejemplo 0.04)");
            cuenta = new CuentaAhorro(numero, titular, saldoInicial, tasa);
        } else if (tipo == 2) {
            double sobregiro = leerDecimal("Limite de sobregiro");
            cuenta = new CuentaCorriente(numero, titular, saldoInicial, sobregiro);
        } else {
            int plazo = leerEntero("Plazo en dias");
            double tasa = leerDecimal("Tasa anual (ejemplo 0.08)");
            cuenta = new CuentaInversion(numero, titular, saldoInicial, plazo, tasa);
        }
        titular.agregarCuenta(cuenta);
        System.out.println("Cuenta creada: " + numero);
        System.out.println(cuenta);
    }

    private static void consultarCuenta() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        System.out.println(cuenta);
        System.out.println("Numero: " + cuenta.getNumeroCuenta());
        System.out.println("Titular: " + cuenta.getTitular().getNombreCompleto());
        System.out.println("Saldo: $" + cuenta.consultarSaldo());
        System.out.println("Cambiar estado: 1. ACTIVA  2. BLOQUEADA  3. CERRADA  0. Ninguno");
        switch (leerEntero("Opcion")) {
            case 1 -> cuenta.cambiarEstado(EstadoCuenta.ACTIVA);
            case 2 -> cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
            case 3 -> cuenta.cambiarEstado(EstadoCuenta.CERRADA);
            default -> {
                return;
            }
        }
        System.out.println("Estado actualizado.");
    }

    private static void cobrarComisionManejo() {
        Cuenta cuenta = pedirCuenta("Cuenta corriente");
        if (cuenta == null) {
            return;
        }
        if (cuenta instanceof CuentaCorriente corriente) {
            System.out.println("Comision de manejo cobrada: $" + corriente.cobrarComisionManejo());
        } else {
            System.out.println("La cuenta no es corriente.");
        }
    }

    // ---------- Transacciones ----------

    private static void depositar() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a depositar");
        aplicar(new Deposito(monto, cuenta, pedirCanal()));
    }

    private static void retirar() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a retirar");
        aplicar(new Retiro(monto, cuenta, pedirCanal()));
    }

    private static void transferir() {
        Cuenta origen = pedirCuenta("Cuenta de origen");
        if (origen == null) {
            return;
        }
        Cuenta destino = pedirCuenta("Cuenta de destino");
        if (destino == null) {
            return;
        }
        double monto = leerDecimal("Monto a transferir");
        aplicar(new Transferencia(monto, origen, destino, Canal.TRANSFERENCIA));
    }

    /** Ejecuta un deposito, retiro o transferencia y muestra el resultado. */
    private static void aplicar(Transaccion operacion) {
        operacion.ejecutar();
        if (operacion.getEstado() != EstadoTransaccion.APLICADA) {
            System.out.println("Operacion rechazada: " + operacion);
            return;
        }
        // El modelo aun no registra los movimientos, asi que se guardan aqui.
        operacion.getCuentaOrigen().getHistorial().registrar(operacion);
        if (operacion.getCuentaDestino() != null) {
            operacion.getCuentaDestino().getHistorial().registrar(operacion);
        }
        // Deposito, Retiro y Transferencia implementan Comisionable.
        Comisionable comisionable = (Comisionable) operacion;
        operacionesAplicadas.add(comisionable);
        System.out.println(operacion.getComprobante().generarTexto());
        System.out.println("Comision: $" + comisionable.calcularComision());
    }

    // ---------- Empleados ----------

    private static void registrarEmpleado() {
        System.out.println("Tipo de empleado: 1. Cajero  2. Ejecutivo bancario");
        int tipo = leerEntero("Tipo");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo de empleado no valido.");
            return;
        }
        String nombre = leerTexto("Nombre");
        String apellido = leerTexto("Apellido");
        String telefono = leerTexto("Telefono");
        String correo = leerTexto("Correo");
        String numero = siguienteNumeroEmpleado();

        Empleado empleado;
        if (tipo == 1) {
            String turno = leerTexto("Turno (MATUTINO, VESPERTINO)").toUpperCase();
            empleado = new Cajero(nombre, apellido, telefono, correo, numero, turno);
        } else {
            String area = leerTexto("Area");
            double limite = leerDecimal("Limite de autorizacion");
            empleado = new EjecutivoBancario(nombre, apellido, telefono, correo, numero, area, limite);
        }
        sucursal.asignarEmpleado(empleado);
        mostrarPlantilla();
    }

    private static void quitarEmpleado() {
        mostrarPlantilla();
        String numero = leerTexto("Numero de empleado").toUpperCase();
        if (sucursal.removerEmpleado(numero)) {
            System.out.println("Empleado removido.");
            mostrarPlantilla();
        } else {
            System.out.println("No existe un empleado con ese numero.");
        }
    }

    private static void mostrarPlantilla() {
        System.out.println("Plantilla de la sucursal " + sucursal.getClave() + ":");
        for (Empleado empleado : sucursal.listarEmpleados()) {
            System.out.println(" - " + empleado.getNumeroEmpleado() + "  "
                    + empleado.getNombreCompleto() + "  (" + empleado.obtenerRol() + ")");
        }
    }

    // ---------- Consultas ----------

    private static void mostrarIntereses(Cliente cliente) {
        List<Cuenta> cuentas = banco.buscarCuenta(cliente);
        double total = 0;
        for (Cuenta cuenta : cuentas) {
            double interes = cuenta.calcularInteres();
            total += interes;
            System.out.println(" - " + cuenta.getNumeroCuenta() + " ("
                    + cuenta.getClass().getSimpleName() + ")  interes: $" + redondear(interes));
        }
        System.out.println("Interes total: $" + redondear(total));
    }

    /** Muestra los movimientos de todas las cuentas del cliente. */
    private static void mostrarHistorial(Cliente cliente) {
        List<Cuenta> cuentas = banco.buscarCuenta(cliente);
        if (cuentas.isEmpty()) {
            System.out.println("El cliente no tiene cuentas.");
            return;
        }
        for (Cuenta cuenta : cuentas) {
            System.out.println("Cuenta " + cuenta.getNumeroCuenta() + ":");
            mostrarMovimientos(cuenta.getHistorial().obtenerMovimientos());
        }
    }

    private static void consultarHistorialCuenta() {
        Cuenta cuenta = pedirCuenta("Cuenta a consultar");
        if (cuenta == null) {
            return;
        }
        HistorialMovimientos historial = cuenta.getHistorial();
        System.out.println("1. Todo  2. Un dia  3. Rango de fechas");
        switch (leerEntero("Opcion")) {
            case 1 -> mostrarMovimientos(historial.obtenerMovimientos());
            case 2 -> {
                LocalDate fecha = leerFecha("Fecha (AAAA-MM-DD)");
                mostrarMovimientos(historial.consultarPorFecha(fecha));
            }
            case 3 -> {
                LocalDate desde = leerFecha("Desde (AAAA-MM-DD)");
                LocalDate hasta = leerFecha("Hasta (AAAA-MM-DD)");
                mostrarMovimientos(historial.consultarPorFecha(desde, hasta));
            }
            default -> System.out.println("Opcion no valida.");
        }
    }

    private static void mostrarMovimientos(List<Transaccion> movimientos) {
        if (movimientos.isEmpty()) {
            System.out.println(" Sin movimientos registrados.");
            return;
        }
        for (Transaccion movimiento : movimientos) {
            System.out.println(" - " + movimiento.getFechaHora().toLocalDate() + "  "
                    + movimiento + "  monto: $" + movimiento.getMonto());
        }
    }

    private static void mostrarTotalComisiones() {
        double total = 0;
        for (Comisionable operacion : operacionesAplicadas) {
            total += operacion.calcularComision();
        }
        System.out.println("Operaciones aplicadas en la sesion: " + operacionesAplicadas.size());
        System.out.println("Total de comisiones: $" + total);
    }

    // ---------- Demostracion ----------

    private static void ejecutarDemostracion() {
        System.out.println("\n--- 1. Registrar dos clientes ---");
        Cliente ana = new Cliente("Ana", "Perez", "2281234567", "ana@correo.com",
                "Calle 1 #10", "PEGA900101MVZRRN01", LocalDate.of(1990, 1, 1));
        Cliente luis = new Cliente("Luis", "Gomez", "2287654321", "luis@correo.com",
                "Calle 2 #20", "GOLU850505HVZMSS02", LocalDate.of(1985, 5, 5));
        banco.registrarCliente(ana);
        banco.registrarCliente(luis);
        System.out.println(ana.getNombreCompleto() + " y " + luis.getNombreCompleto() + " registrados.");

        System.out.println("\n--- 2. Asignar un cajero y un ejecutivo a la sucursal ---");
        Cajero cajero = new Cajero("Marta", "Ruiz", "2281112233", "marta@bancox.com",
                siguienteNumeroEmpleado(), "MATUTINO");
        EjecutivoBancario ejecutivo = new EjecutivoBancario("Jorge", "Diaz", "2284445566",
                "jorge@bancox.com", siguienteNumeroEmpleado(), "Credito", 50000);
        sucursal.asignarEmpleado(cajero);
        sucursal.asignarEmpleado(ejecutivo);
        mostrarPlantilla();

        System.out.println("\n--- 3. Abrir una cuenta de cada tipo ---");
        System.out.println("Apertura autorizada para Ana: " + ejecutivo.autorizarApertura(ana));
        System.out.println("Apertura autorizada para Luis: " + ejecutivo.autorizarApertura(luis));
        Cuenta ahorro = new CuentaAhorro(siguienteNumeroCuenta(), ana, 10000, 0.04);
        CuentaCorriente corriente = new CuentaCorriente(siguienteNumeroCuenta(), ana, 5000, 2000);
        Cuenta inversion = new CuentaInversion(siguienteNumeroCuenta(), luis, 20000, 90, 0.08);
        ana.agregarCuenta(ahorro);
        ana.agregarCuenta(corriente);
        luis.agregarCuenta(inversion);
        System.out.println(ahorro);
        System.out.println(corriente);
        System.out.println(inversion);

        System.out.println("\n--- 4. Deposito, retiro y transferencia ---");
        aplicar(new Deposito(2500, ahorro, Canal.CAJERO_PROPIO));
        aplicar(new Retiro(1000, ahorro, Canal.CAJERO_EXTERNO));
        aplicar(new Transferencia(1500, ahorro, inversion, Canal.TRANSFERENCIA));

        System.out.println("\n--- 5. Retiro de inversion antes del vencimiento (debe rechazarse) ---");
        aplicar(new Retiro(500, inversion, Canal.CAJERO_PROPIO));

        System.out.println("\n--- 6. Intereses por cuenta (polimorfismo) ---");
        mostrarIntereses(ana);
        mostrarIntereses(luis);

        System.out.println("\n--- 7. Total de comisiones (interfaz Comisionable) ---");
        mostrarTotalComisiones();

        System.out.println("\n--- 8. Comision de manejo de la cuenta corriente ---");
        System.out.println("Comision de manejo cobrada: $" + corriente.cobrarComisionManejo());

        System.out.println("\n--- 9. Historial de movimientos de Ana ---");
        mostrarHistorial(ana);
    }

    // ---------- Apoyo ----------

    private static String siguienteNumeroCuenta() {
        consecutivoCuenta++;
        return "BX-" + consecutivoCuenta;
    }

    private static String siguienteNumeroEmpleado() {
        consecutivoEmpleado++;
        return "E-" + consecutivoEmpleado;
    }

    private static Canal pedirCanal() {
        System.out.println("Canal: 1. Cajero propio  2. Cajero externo");
        if (leerEntero("Canal") == 2) {
            return Canal.CAJERO_EXTERNO;
        }
        return Canal.CAJERO_PROPIO;
    }

    private static Cliente pedirCliente() {
        String curp = leerTexto("CURP del cliente").toUpperCase();
        Cliente cliente = banco.buscarCliente(curp);
        if (cliente == null) {
            System.out.println("No existe un cliente con esa CURP.");
        }
        return cliente;
    }

    /**
     * Busca la cuenta entre las del titular, porque Banco.buscarCuenta(String)
     * todavia no esta implementado.
     */
    private static Cuenta pedirCuenta(String etiqueta) {
        System.out.println(etiqueta + ":");
        Cliente titular = pedirCliente();
        if (titular == null) {
            return null;
        }
        String numero = leerTexto("Numero de cuenta").toUpperCase();
        for (Cuenta cuenta : banco.buscarCuenta(titular)) {
            if (cuenta.getNumeroCuenta().equals(numero)) {
                return cuenta;
            }
        }
        System.out.println("El cliente no tiene la cuenta " + numero + ".");
        return null;
    }

    private static String leerTexto(String etiqueta) {
        String texto = "";
        while (texto.isEmpty()) {
            System.out.print(etiqueta + ": ");
            texto = ENTRADA.nextLine().trim();
        }
        return texto;
    }

    private static int leerEntero(String etiqueta) {
        return Integer.parseInt(leerTexto(etiqueta));
    }

    private static double leerDecimal(String etiqueta) {
        return Double.parseDouble(leerTexto(etiqueta));
    }

    private static LocalDate leerFecha(String etiqueta) {
        return LocalDate.parse(leerTexto(etiqueta));
    }

    /** Redondea a dos decimales. */
    private static double redondear(double monto) {
        return Math.round(monto * 100) / 100.0;
    }
}
