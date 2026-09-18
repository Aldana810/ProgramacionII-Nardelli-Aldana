public class Main {
    public static void main(String[] args) {
        // Arreglo polimórfico de tipo base Empleado
        Empleado[] empleados = new Empleado[4];

        // Se mezclan instancias de las subclases en el mismo arreglo
        empleados[0] = new EmpleadoPorHoras("Facundo Morales", 3001, 160.0, 2000.0);
        empleados[1] = new EmpleadoAsalariado("Beatriz Solís", 3002, 600000.0, 80000.0);
        empleados[2] = new EmpleadoPorHoras("Daniela Vega", 3003, 120.0, 2200.0);
        empleados[3] = new EmpleadoAsalariado("Gonzalo Roldán", 3004, 550000.0, 50000.0);

        System.out.println("=== LIQUIDACIÓN DE SUELDOS (RECORRIDO POLIMÓRFICO) ===");

        // Recorrido usando EXCLUSIVAMENTE la referencia de tipo Empleado
        for (Empleado emp : empleados) {
            System.out.println("Empleado: " + emp.getNombre() + 
                               " | Legajo: " + emp.getLegajo() + 
                               " | Sueldo: $" + emp.calcularSueldo());
        }
    }
}
