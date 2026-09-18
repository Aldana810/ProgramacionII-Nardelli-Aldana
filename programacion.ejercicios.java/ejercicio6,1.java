// Clase Base
public class Figura {
    protected String nombre;

    public Figura(String nombre) {
        this.nombre = nombre;
    }

    public double calcularArea() {
        return 0.0; // Método base a sobreescribir por las subclases
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre + " (Área: " + String.format("%.2f", calcularArea()) + ")";
    }
}
