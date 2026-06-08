package es.studium;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Capa de Configuración - Sistema de Gestión de Kiosko.
 * Se encarga de centralizar las credenciales y establecer la conexión física 
 * con el servidor de bases de datos MySQL utilizando el conector JDBC.
 * * @author juanjo
 * @version 1.0
 */
public class config {

   
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/proyectoED?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String LOGIN = "root";
    private static final String PASSWORD = "studium2025;"; 

    /**
     * Abre y devuelve un canal activo de conexión con la base de datos MySQL.
     * Carga de forma dinámica los controladores del Driver especificado.
     * * @return Connection Objeto de conexión física activa
     * @throws SQLException Si las credenciales o los parámetros de red fallan
     */
    public static Connection getConexion() throws SQLException {
        Connection connection = null;
        try {
            Class.forName(DRIVER);
            connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
        } 
        catch (ClassNotFoundException cnfe) {
            System.err.println("Error crítico al cargar el Driver de MySQL: " + cnfe.getMessage());
        } 
        catch (SQLException sqle) {
            System.err.println("Se produjo un error al conectar a la Base de Datos: " + sqle.getMessage());
            throw sqle; 
        }
        return connection;
    }

    /**
     * Libera de forma segura el objeto de conexión recibido, cerrando los flujos 
     * abiertos en el servidor para evitar fugas de memoria (Memory Leaks).
     * * @param connection Objeto de conexión a cerrar
     */
    public static void cerrarConexion(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
            }
        } 
        catch (SQLException sqle) {
            System.err.println("Error al cerrar los flujos de la conexión: " + sqle.getMessage());
        }
    }
}
