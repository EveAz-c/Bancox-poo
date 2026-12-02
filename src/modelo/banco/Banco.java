package modelo.banco;

import java.util.ArrayList;
import java.util.List;
import excepciones.ReglaNegocioException;
import modelo.cuentas.Cuenta;
import modelo.cuentas.EstadoCuenta;
import modelo.personas.Cliente;
import modelo.transacciones.Transaccion;

/** Raíz del sistema: crea las sucursales, registra a los clientes y permite consultarlos. */
public class Banco {
    protected String nombre;
    protected String rfc;
    // COMPOSICIÓN: el banco crea y posee sus sucursales.
    protected List<Sucursal> sucursales = new ArrayList<>();
    protected List<Cliente> clientes = new ArrayList<>();

    /**
     * Crea un banco sin sucursales ni clientes.
     *
     * @param nombre nombre del banco
     * @param rfc RFC del banco
     */
    public Banco(String nombre, String rfc) {
        this.nombre = nombre;
        this.rfc = rfc;
    }

    /**
     * Crea una sucursal y la agrega al banco.
     *
     * @param clave clave única de la sucursal
     * @param nombre nombre de la sucursal
     * @param direccion dirección de la sucursal
     * @return la sucursal creada
     * @throws IllegalArgumentException si algún dato es nulo
     * @throws ReglaNegocioException si la clave ya existe
     */
    public Sucursal crearSucursal(String clave, String nombre, String direccion) {
        if (clave == null || nombre == null || direccion == null) {
            // EXCEPCIONES: se rechazan los datos inválidos.
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        if (sucursales.stream().anyMatch(s -> s.getClave().equals(clave))) {
            throw new ReglaNegocioException("Ya existe una sucursal con la misma clave");
        }
        Sucursal sucursal = new Sucursal(clave, nombre, direccion);
        sucursales.add(sucursal);
        return sucursal;
    }

    /**
     * Registra a un cliente nuevo.
     *
     * @param cliente cliente por registrar
     * @throws IllegalArgumentException si es nulo o no tiene CURP
     * @throws ReglaNegocioException si es menor de edad o su CURP ya está registrada
     */
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        if (cliente.getCurp() == null || cliente.getCurp().isBlank()) {
            throw new IllegalArgumentException("El cliente debe tener CURP");
        }
        if (!cliente.esMayorDeEdad()) {
            throw new ReglaNegocioException("El cliente debe ser mayor de 18 años");
        }
        if (buscarCliente(cliente.getCurp()) != null) {
            throw new ReglaNegocioException("Ya existe un cliente con la misma CURP");
        }
        clientes.add(cliente);
    }

    /**
     * Busca a un cliente por su CURP.
     *
     * @param curp CURP del cliente
     * @return el cliente encontrado, o {@code null} si no existe
     * @throws IllegalArgumentException si la CURP es nula
     */
    public Cliente buscarCliente(String curp) {
        if (curp == null) {
            throw new IllegalArgumentException("La CURP no puede ser nula");
        }
        String buscada = curp.trim().toUpperCase();
        return clientes.stream()
                .filter(c -> buscada.equals(c.getCurp()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Da de baja a un cliente cuyas cuentas estén cerradas o tengan saldo cero.
     * Una cuenta bloqueada con saldo impide la baja.
     *
     * @param curp CURP del cliente
     * @return {@code true} si se dio de baja; {@code false} si no existe
     * @throws IllegalArgumentException si la CURP es nula
     * @throws ReglaNegocioException si el cliente tiene cuentas con saldo
     */
    public boolean eliminarCliente(String curp) {
        Cliente cliente = buscarCliente(curp);
        if (cliente == null) {
            return false;
        }
        boolean sinCuentasPendientes = cliente.getCuentas().stream()
                .allMatch(c -> c.getEstado() == EstadoCuenta.CERRADA || c.consultarSaldo() == 0);
        if (!sinCuentasPendientes) {
            throw new ReglaNegocioException("No se puede dar de baja: el cliente tiene cuentas con saldo");
        }
        return clientes.remove(cliente);
    }

    /**
     * Lista todos los clientes registrados.
     *
     * @return copia de la lista de clientes
     */
    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    // SOBRECARGA: buscarCuenta recibe un número de cuenta o un cliente.
    /**
     * Busca una cuenta por su número entre las cuentas de todos los clientes.
     *
     * @param numeroCuenta número de la cuenta
     * @return la cuenta encontrada, o {@code null} si no existe
     * @throws IllegalArgumentException si el número es nulo
     */
    public Cuenta buscarCuenta(String numeroCuenta) {
        if (numeroCuenta == null) {
            throw new IllegalArgumentException("El número de cuenta no puede ser nulo");
        }
        String buscado = numeroCuenta.trim().toUpperCase();
        for (Cliente cliente : clientes) {
            for (Cuenta cuenta : cliente.getCuentas()) {
                if (buscado.equals(cuenta.getNumeroCuenta())) {
                    return cuenta;
                }
            }
        }
        return null;
    }

    /**
     * Obtiene las cuentas de un cliente.
     *
     * @param titular cliente dueño de las cuentas
     * @return copia de la lista de cuentas del cliente
     * @throws IllegalArgumentException si el titular es nulo
     */
    public List<Cuenta> buscarCuenta(Cliente titular) {
        if (titular == null) {
            throw new IllegalArgumentException("El titular no puede ser nulo");
        }
        return titular.getCuentas();
    }

    /**
     * Elimina una cuenta cerrada. Al quitarla del titular se pierde también su historial,
     * porque la cuenta lo crea y lo posee (composición).
     *
     * @param numeroCuenta número de la cuenta
     * @return {@code true} si se eliminó; {@code false} si no existe
     * @throws IllegalArgumentException si el número es nulo
     * @throws ReglaNegocioException si la cuenta no está cerrada
     */
    public boolean eliminarCuenta(String numeroCuenta) {
        Cuenta cuenta = buscarCuenta(numeroCuenta);
        if (cuenta == null) {
            return false;
        }
        if (cuenta.getEstado() != EstadoCuenta.CERRADA) {
            throw new ReglaNegocioException("Solo se puede eliminar una cuenta cerrada");
        }
        return cuenta.getTitular().removerCuenta(cuenta);
    }

    /**
     * Obtiene los movimientos de todas las cuentas de un cliente, sin repetir las
     * transferencias entre dos cuentas suyas.
     *
     * @param cliente cliente por consultar
     * @return movimientos del cliente
     * @throws IllegalArgumentException si el cliente es nulo
     */
    public List<Transaccion> historialPorCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        List<Transaccion> movimientos = new ArrayList<>();
        for (Cuenta cuenta : cliente.getCuentas()) {
            for (Transaccion movimiento : cuenta.getHistorial().obtenerMovimientos()) {
                if (!movimientos.contains(movimiento)) {
                    movimientos.add(movimiento);
                }
            }
        }
        return movimientos;
    }
}