public class Empleado {
    // Atributos privados
    private String nombre;
    private int legajo;

    // Constructor parametrizado
    public Empleado(String nombre, int legajo) {
        this.nombre = nombre;
        this.legajo = legajo;
    }

    // Método que por ahora retorna 0
    public double calcularSueldo() {
        return 0.0;
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public int getLegajo() {
        return legajo;
    }

    @Override
    public String toString() {
        return "Empleado: " + nombre + " | Legajo: " + legajo;
    }
}