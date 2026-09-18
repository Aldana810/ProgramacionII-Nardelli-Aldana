public class CuentaBancaria {
    private String titular;
    private int numeroCuenta;
    private double saldo;

    // Constructor completo (3 parámetros)
    public CuentaBancaria(String titular, int numeroCuenta, double saldo) {
        setTitular(titular);
        this.numeroCuenta = numeroCuenta;
        setSaldo(saldo);
    }

    // Segundo constructor: Sobrecargado (2 parámetros)
    // Delega la inicialización al constructor principal asignando saldo = 0.0 por defecto
    public CuentaBancaria(String titular, int numeroCuenta) {
        this(titular, numeroCuenta, 0.0);
    }

    // Getters y Setters
    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        if (titular == null || titular.trim().isEmpty()) {
            throw new IllegalArgumentException("El titular no puede estar vacío ni ser nulo.");
        }
        this.titular = titular.trim();
    }

    public int getNumeroCuenta() {
        return numeroCuenta;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        if (saldo < 0) {
            throw new IllegalArgumentException("El saldo no puede ser un valor negativo.");
        }
        this.saldo = saldo;
    }

    // Métodos de negocio
    public void depositar(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto a depositar debe ser mayor a cero.");
        }
        this.saldo += monto;
    }

    public void extraer(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto a extraer debe ser mayor a cero.");
        }
        if (monto > this.saldo) {
            throw new IllegalStateException("Saldo insuficiente. Saldo disponible: $" + this.saldo);
        }
        this.saldo -= monto;
    }

    @Override
    public String toString() {
        return "Cuenta N° " + numeroCuenta + " | Titular: " + titular + " | Saldo: $" + saldo;
    }
}