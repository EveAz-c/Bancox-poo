package modelo.banco;

import java.util.ArrayList;
import java.util.List;
import modelo.cuentas.Cuenta;
import modelo.cuentas.EstadoCuenta;
import modelo.personas.Cliente;
import modelo.transacciones.Transaccion;

/** Raíz del sistema: crea las sucursales, registra a los clientes y permite consultarlos. */
public class Banco {
    private String nombre;
    private String rfc;
    // COMPOSICIÓN: el banco crea y posee sus sucursales.
    private List<Sucursal> sucursales = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();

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
     * @throws IllegalArgumentException si algún dato es nulo o la clave ya existe
     */
    public Sucursal crearSucursal(String clave, String nombre, String direccion) {
        if (clave == null || nombre == null || direccion == null) {
            // EXCEPCIONES: se rechazan los datos inválidos.
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        if (sucursales.stream().anyMatch(s -> s.getClave().equals(clave))) {
            throw new IllegalArgumentException("Ya existe una sucursal con la misma clave");
        }
        Sucursal sucursal = new Sucursal(clave, nombre, direccion);
        sucursales.add(sucursal);
        return sucursal;
    }

    /**
     * Registra a un cliente nuevo.
     *
     * @param cliente cliente por registrar
     * @throws IllegalArgumentException si es nulo, no tiene CURP, es menor de edad o su CURP ya está registrada
     */
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        if (cliente.getCurp() == null || cliente.getCurp().isBlank()) {
            throw new IllegalArgumentException("El cliente debe tener CURP");
        }
        if (!cliente.esMayorDeEdad()) {
            throw new IllegalArgumentException("El cliente debe ser mayor de 18 años");
        }
        if (buscarCliente(cliente.getCurp()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con la misma CURP");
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
     * @throws IllegalStateException si el cliente tiene cuentas pendientes
     */
    public boolean eliminarCliente(String curp) {
        Cliente cliente = buscarCliente(curp);
        if (cliente == null) {
            return false;
        }
        boolean sinCuentasPendientes = cliente.getCuentas().stream()
                .allMatch(c -> c.getEstado() == EstadoCuenta.CERRADA || c.consultarSaldo() == 0);
        if (!sinCuentasPendientes) {
            throw new IllegalStateException("No se puede dar de baja: el cliente tiene cuentas activas o con saldo");
        }
        return clientes.remove(cliente);
    }

    // SOBRECARGA: buscarCuenta recibe un número de cuenta o un cliente.
    /**
     * Busca una cuenta por su número. Pendiente de implementar.
     *
     * @param numeroCuenta número de la cuenta
     * @return por ahora siempre {@code null}
     * @throws IllegalArgumentException si el número es nulo
     */
    public Cuenta buscarCuenta(String numeroCuenta) {
        if (numeroCuenta == null) {
            throw new IllegalArgumentException("El número de cuenta no puede ser nulo");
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
     * Obtiene los movimientos de un cliente. Pendiente de implementar.
     *
     * @param cliente cliente por consultar
     * @return por ahora siempre una lista vacía
     * @throws IllegalArgumentException si el cliente es nulo
     */
    public List<Transaccion> historialPorCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        return new ArrayList<>();
    }
}