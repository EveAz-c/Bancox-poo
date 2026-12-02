package app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import excepciones.ReglaNegocioException;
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
import modelo.personas.Persona;
import modelo.transacciones.Canal;
import modelo.transacciones.Deposito;
import modelo.transacciones.Retiro;
import modelo.transacciones.Transaccion;
import modelo.transacciones.Transferencia;
import servicio.ServicioOperaciones;

/**
 * Punto de entrada de Bancox. Menu de consola que se repite hasta elegir salir.
 * Solo pide datos y muestra resultados: las reglas de negocio viven en el modelo.
 */
public class Main {

    private static final Scanner ENTRADA = new Scanner(System.in);

    private static Banco banco;
    private static Sucursal sucursal;
    private static final ServicioOperaciones OPERACIONES = new ServicioOperaciones();

    private static int consecutivoCuenta = 0;
    private static int consecutivoEmpleado = 0;

    /**
     * Crea el banco con su sucursal y repite el menu hasta elegir salir.
     *
     * @param args argumentos de la linea de comandos; no se usan
     */
    public static void main(String[] args) {
        banco = new Banco("Bancox", "BXO010101AB1");
        sucursal = banco.crearSucursal("S-001", "Matriz", "Av. Principal 100");

        int opcion = -1;
        while (opcion != 0) {
            mostrarMenu();
            try {
                opcion = leerEntero("Opcion");
                ejecutarOpcion(opcion);
            } catch (IllegalArgumentException | ReglaNegocioException | DateTimeParseException e) {
                System.out.println("Rechazado: " + e.getMessage());
            }
        }
        System.out.println("Hasta luego.");
    }

    /** Muestra las opciones del menu. */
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
        System.out.println("17. Listar clientes");
        System.out.println(" 0. Salir");
    }

    /**
     * Ejecuta la opcion elegida en el menu.
     *
     * @param opcion numero de la opcion
     */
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
            case 17 -> listarClientes();
            case 0 -> { }
            default -> System.out.println("Esa opcion no esta en el menu.");
        }
    }

    // ---------- Clientes ----------

    /** Pide los datos de un cliente y lo registra. */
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

    /** Muestra un cliente y permite cambiar sus datos de contacto. */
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
        System.out.println("Datos actualizados: telefono " + cliente.getTelefono()
                + ", correo " + cliente.getCorreo() + ", direccion " + cliente.getDireccion());
    }

    /** Lista todos los clientes registrados con su rol. */
    private static void listarClientes() {
        List<Cliente> clientes = banco.listarClientes();
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        for (Persona persona : clientes) {
            System.out.println(" - " + persona.obtenerRol() + ": " + persona);
        }
    }

    /** Pide confirmacion y da de baja a un cliente. */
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

    /**
     * Abre una cuenta del tipo elegido y la vincula con su titular, si un empleado de la
     * sucursal autoriza la apertura.
     */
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
        String numeroAutoriza = leerTexto("Numero del ejecutivo que autoriza").toUpperCase();
        Empleado autoriza = sucursal.buscarEmpleado(numeroAutoriza);
        if (autoriza == null) {
            System.out.println("No existe un empleado con ese numero en la sucursal.");
            return;
        }
        // POLIMORFISMO: un cajero nunca autoriza; un ejecutivo revisa al cliente y su limite.
        if (!autoriza.autorizarApertura(titular, saldoInicial)) {
            System.out.println("Apertura no autorizada por " + autoriza.getNombreCompleto()
                    + " (" + autoriza.obtenerRol() + ").");
            return;
        }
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
        System.out.println("Cuentas abiertas en el banco: " + Cuenta.getTotalCuentas());
    }

    /** Muestra una cuenta y permite cambiar su estado o eliminarla si esta cerrada. */
    private static void consultarCuenta() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        System.out.println(cuenta);
        System.out.println("Numero: " + cuenta.getNumeroCuenta());
        System.out.println("Titular: " + cuenta.getTitular().getNombreCompleto());
        System.out.println("Saldo: $" + cuenta.consultarSaldo());
        System.out.println("Cambiar estado: 1. ACTIVA  2. BLOQUEADA  3. CERRADA  4. Eliminar (solo cerrada)  0. Ninguno");
        switch (leerEntero("Opcion")) {
            case 1 -> cuenta.cambiarEstado(EstadoCuenta.ACTIVA);
            case 2 -> cuenta.cambiarEstado(EstadoCuenta.BLOQUEADA);
            case 3 -> cuenta.cambiarEstado(EstadoCuenta.CERRADA);
            case 4 -> {
                banco.eliminarCuenta(cuenta.getNumeroCuenta());
                System.out.println("Cuenta eliminada junto con su historial.");
                return;
            }
            default -> {
                return;
            }
        }
        System.out.println("Estado actualizado.");
    }

    /** Cobra la comision de manejo a una cuenta corriente. */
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

    /** Pide los datos de un deposito y lo aplica. */
    private static void depositar() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a depositar");
        aplicar(new Deposito(monto, cuenta, pedirCanal()));
    }

    /** Pide los datos de un retiro y lo aplica. */
    private static void retirar() {
        Cuenta cuenta = pedirCuenta("Cuenta");
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a retirar");
        aplicar(new Retiro(monto, cuenta, pedirCanal()));
    }

    /** Pide los datos de una transferencia y la aplica. */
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

    /**
     * Aplica un deposito, retiro o transferencia con el servicio de operaciones y
     * muestra el resultado.
     *
     * @param operacion transaccion por aplicar; toda Transaccion es Comisionable
     */
    private static void aplicar(Transaccion operacion) {
        if (!OPERACIONES.aplicar(operacion)) {
            System.out.println("Operacion rechazada: " + operacion);
            return;
        }
        System.out.println(operacion.getComprobante().generarTexto());
        System.out.println("Comision: $" + operacion.calcularComision());
    }

    // ---------- Empleados ----------

    /** Registra un cajero o ejecutivo y lo asigna a la sucursal. */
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

    /** Quita un empleado de la sucursal. */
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

    /** Lista los empleados de la sucursal. */
    private static void mostrarPlantilla() {
        System.out.println("Plantilla de la sucursal " + sucursal.getClave() + ":");
        for (Empleado empleado : sucursal.listarEmpleados()) {
            System.out.println(" - " + empleado.getNumeroEmpleado() + "  "
                    + empleado.getNombreCompleto() + "  (" + empleado.obtenerRol() + ")"
                    + "  ingreso: " + empleado.getFechaIngreso());
        }
    }

    // ---------- Consultas ----------

    /**
     * Muestra el interes de cada cuenta del cliente y el total.
     *
     * @param cliente cliente por consultar
     */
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

    /**
     * Muestra los movimientos de todas las cuentas del cliente.
     *
     * @param cliente cliente por consultar
     */
    private static void mostrarHistorial(Cliente cliente) {
        if (banco.buscarCuenta(cliente).isEmpty()) {
            System.out.println("El cliente no tiene cuentas.");
            return;
        }
        mostrarMovimientos(banco.historialPorCliente(cliente));
    }

    /** Consulta los movimientos de una cuenta: todos, de un dia o de un rango. */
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

    /**
     * Imprime una lista de movimientos.
     *
     * @param movimientos movimientos por mostrar
     */
    private static void mostrarMovimientos(List<Transaccion> movimientos) {
        if (movimientos.isEmpty()) {
            System.out.println(" Sin movimientos registrados.");
            return;
        }
        for (Transaccion movimiento : movimientos) {
            String cuentas = movimiento.getCuentaOrigen().getNumeroCuenta();
            if (movimiento.getCuentaDestino() != null) {
                cuentas += " -> " + movimiento.getCuentaDestino().getNumeroCuenta();
            }
            System.out.println(" - " + movimiento.getFechaHora().toLocalDate() + "  " + cuentas + "  "
                    + movimiento + "  monto: $" + movimiento.getMonto());
        }
    }

    /** Suma las comisiones de las operaciones aplicadas en la sesion. */
    private static void mostrarTotalComisiones() {
        System.out.println("Operaciones aplicadas en la sesion: " + OPERACIONES.totalOperaciones());
        System.out.println("Total de comisiones: $" + OPERACIONES.totalComisiones());
    }

    // ---------- Demostracion ----------

    /** Ejecuta un escenario de ejemplo que recorre las funciones principales. */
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
        System.out.println("Apertura autorizada por el cajero para Ana: " + cajero.autorizarApertura(ana, 15000));
        System.out.println("Apertura autorizada por el ejecutivo para Ana: " + ejecutivo.autorizarApertura(ana, 15000));
        System.out.println("Apertura autorizada por el ejecutivo para Luis: " + ejecutivo.autorizarApertura(luis, 20000));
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

    /**
     * Genera el siguiente numero de cuenta.
     *
     * @return numero de cuenta
     */
    private static String siguienteNumeroCuenta() {
        consecutivoCuenta++;
        return "BX-" + consecutivoCuenta;
    }

    /**
     * Genera el siguiente numero de empleado.
     *
     * @return numero de empleado
     */
    private static String siguienteNumeroEmpleado() {
        consecutivoEmpleado++;
        return "E-" + consecutivoEmpleado;
    }

    /**
     * Pide el canal de la operacion.
     *
     * @return cajero externo si se elige 2; en otro caso, cajero propio
     */
    private static Canal pedirCanal() {
        System.out.println("Canal: 1. Cajero propio  2. Cajero externo");
        if (leerEntero("Canal") == 2) {
            return Canal.CAJERO_EXTERNO;
        }
        return Canal.CAJERO_PROPIO;
    }

    /**
     * Pide una CURP y busca al cliente.
     *
     * @return el cliente, o {@code null} si no existe
     */
    private static Cliente pedirCliente() {
        String curp = leerTexto("CURP del cliente").toUpperCase();
        Cliente cliente = banco.buscarCliente(curp);
        if (cliente == null) {
            System.out.println("No existe un cliente con esa CURP.");
        }
        return cliente;
    }

    /**
     * Pide un numero de cuenta y la busca en el banco.
     *
     * @param etiqueta texto que indica que cuenta se pide
     * @return la cuenta, o {@code null} si no se encuentra
     */
    private static Cuenta pedirCuenta(String etiqueta) {
        String numero = leerTexto(etiqueta + " (numero, ejemplo BX-1)").toUpperCase();
        Cuenta cuenta = banco.buscarCuenta(numero);
        if (cuenta == null) {
            System.out.println("No existe la cuenta " + numero + ".");
        }
        return cuenta;
    }

    /**
     * Lee un texto y repite la pregunta mientras este vacio.
     *
     * @param etiqueta texto de la pregunta
     * @return texto sin espacios en los extremos
     */
    private static String leerTexto(String etiqueta) {
        String texto = "";
        while (texto.isEmpty()) {
            System.out.print(etiqueta + ": ");
            texto = ENTRADA.nextLine().trim();
        }
        return texto;
    }

    /**
     * Lee un numero entero.
     *
     * @param etiqueta texto de la pregunta
     * @return numero leido
     * @throws NumberFormatException si no es un entero
     */
    private static int leerEntero(String etiqueta) {
        return Integer.parseInt(leerTexto(etiqueta));
    }

    /**
     * Lee un numero decimal.
     *
     * @param etiqueta texto de la pregunta
     * @return numero leido
     * @throws NumberFormatException si no es un numero
     */
    private static double leerDecimal(String etiqueta) {
        return Double.parseDouble(leerTexto(etiqueta));
    }

    /**
     * Lee una fecha con formato AAAA-MM-DD.
     *
     * @param etiqueta texto de la pregunta
     * @return fecha leida
     * @throws java.time.format.DateTimeParseException si el formato no es valido
     */
    private static LocalDate leerFecha(String etiqueta) {
        return LocalDate.parse(leerTexto(etiqueta));
    }

    /**
     * Redondea a dos decimales.
     *
     * @param monto cantidad por redondear
     * @return cantidad redondeada
     */
    private static double redondear(double monto) {
        return Math.round(monto * 100) / 100.0;
    }
}
