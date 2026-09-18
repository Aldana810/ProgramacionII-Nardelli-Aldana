public class Figura {
    protected String nombre;

    public Figura(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la figura no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getNombre() {
        return nombre;
    }

    /*
     * DECISIÓN DE DISEÑO SOBRE LA INSTANCIACIÓN DE FIGURA:
     * --------------------------------------------------
     * En esta etapa del curso (sin utilizar la palabra reservada 'abstract'), NO ES POSIBLE 
     * evitar de forma limpia e idónea que alguien haga 'new Figura("Generica")' desde fuera.
     * 
     * Intentar bloquear la instanciación mediante trucos (como hacer el constructor 'protected' 
     * o lanzar una excepción dentro del constructor si 'getClass() == Figura.class') son 
     * antipatrones o hacks innecesarios para esta etapa.
     * 
     * La forma nativa y orientada a objetos para prohibir la instanciación directa de una 
     * clase base conceptual es declararla como 'abstract' (herramienta de la Clase 7). 
     * Por lo tanto, por ahora la clase 'Figura' se mantiene como una clase concreta ordinaria.
     */

    @Override
    public String toString() {
        return "Figura: " + nombre;
    }
}