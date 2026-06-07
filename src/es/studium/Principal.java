package es.studium;

/**
 * Clase Principal que actúa como el punto de inicio del programa.
 * Sigue de forma estricta la inicialización del patrón MVC de Studium.
 * * @author juanjo
 * @version 1.0
 */
public class Principal {

    public static void main(String[] args) {
        
        Vista vista = new Vista();
        
        Modelo modelo = new Modelo();
        
        new Controlador(vista, modelo);
        
    }
}
