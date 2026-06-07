package es.studium;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Capa de Modelo - Sistema de Venta de Tickets.
 * Encapsula de forma exclusiva la lógica del negocio, el procesamiento de
 * datos y la ejecución de sentencias DML/DQL contra la base de datos MySQL.
 * Adaptado a la estructura de tablas: Eventos, TipoEntrada y Entrada.
 * 
 * @author TuNombre y TuPareja
 * @version 1.1
 */
public class Modelo {

    /**
     * Consulta y extrae el catálogo completo de eventos junto con los precios 
     * de sus tipos de entrada correspondientes combinando ambas tablas.
     * Mapeado con las tablas 'Eventos' y 'TipoEntrada'.
     * 
     * @return String Texto estructurado con los nombres de eventos, descripciones y precios
     */
    public String obtenerListaEventos() {
        String resultado = "--- CATÁLOGO DE EVENTOS Y PRECIOS ---\n\n";
        Connection con = null;
        Statement st = null;
        ResultSet rs = null;

        // Consulta SQL combinada para cruzar los eventos con sus tarifas disponibles
        String sql = "SELECT e.nombreEvento, e.descripcionEvento, t.nombreTipoEntrada, t.precioTipoEntrada "
                   + "FROM Eventos e, TipoEntrada t "
                   + "ORDER BY e.nombreEvento, t.precioTipoEntrada ASC";

        try {
            con = config.getConexion();
            st = con.createStatement();
            rs = st.executeQuery(sql);

            String eventoActual = "";

            while (rs.next()) {
                String eventoFila = rs.getString("nombreEvento");
                
                // Si cambiamos de evento en las filas, pintamos su cabecera y descripción
                if (!eventoFila.equals(eventoActual)) {
                    eventoActual = eventoFila;
                    resultado += "\nEVENTO: " + eventoActual.toUpperCase() + "\n";
                    resultado += "Descripción: " + rs.getString("descripcionEvento") + "\n";
                    resultado += "TARIFAS DISPONIBLES:\n";
                }
                
                // Añadimos cada tipo de entrada con su precio correspondiente
                resultado += "   • " + rs.getString("nombreTipoEntrada") + ": " + rs.getDouble("precioTipoEntrada") + " €\n";
            }
            resultado += "\n--------------------------------------------------------\n";
            
        } catch (SQLException e) {
            resultado = "Error al cargar los eventos y precios desde la Base de Datos.";
        } finally {
            config.cerrarConexion(con);
        }
        return resultado;
    }

    /**
     * Pobla dinámicamente un elemento selector Choice con los nombres de los eventos.
     * Usando la columna 'nombreEvento' de la tabla 'Eventos'.
     * 
     * @param combo Selector de tipo java.awt.Choice a rellenar
     */
    public void cargarComboEventos(java.awt.Choice combo) {
        Connection con = null;
        Statement st = null;
        ResultSet rs = null;
        combo.removeAll(); // Limpieza preventiva del componente gráfico

        try {
            con = config.getConexion();
            st = con.createStatement();
            rs = st.executeQuery("SELECT nombreEvento FROM Eventos");
            while (rs.next()) {
                combo.add(rs.getString("nombreEvento"));
            }
        } catch (SQLException e) {
            System.err.println("Error al rellenar combo de eventos: " + e.getMessage());
        } finally {
            config.cerrarConexion(con);
        }
    }

    /**
     * Pobla dinámicamente un elemento selector Choice con las categorías de entradas.
     * Usando la columna 'nombreTipoEntrada' de la tabla 'TipoEntrada'.
     * 
     * @param combo Selector de tipo java.awt.Choice a rellenar
     */
    public void cargarComboTipos(java.awt.Choice combo) {
        Connection con = null;
        Statement st = null;
        ResultSet rs = null;
        combo.removeAll();

        try {
            con = config.getConexion();
            st = con.createStatement();
            rs = st.executeQuery("SELECT nombreTipoEntrada FROM TipoEntrada");
            while (rs.next()) {
                combo.add(rs.getString("nombreTipoEntrada"));
            }
        } catch (SQLException e) {
            System.err.println("Error al rellenar combo de tipos: " + e.getMessage());
        } finally {
            config.cerrarConexion(con);
        }
    }

    /**
     * Recupera el coste unitario asignado a una modalidad específica de entrada.
     * Usando la columna 'precioTipoEntrada' filtrando por 'nombreTipoEntrada'.
     * 
     * @param nombreTipo Identificador textual de la modalidad de ticket
     * @return double Importe monetario asociado (precioTipoEntrada)
     */
    public double obtenerPrecioTipo(String nombreTipo) {
        double precio = 0.0;
        Connection con = null;
        Statement st = null;
        ResultSet rs = null;

        try {
            con = config.getConexion();
            st = con.createStatement();
            rs = st.executeQuery("SELECT precioTipoEntrada FROM TipoEntrada WHERE nombreTipoEntrada = '" + nombreTipo + "'");
            if (rs.next()) {
                precio = rs.getDouble("precioTipoEntrada");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener precio: " + e.getMessage());
        } finally {
            config.cerrarConexion(con);
        }
        return precio;
    }

    /**
     * Almacena de forma permanente la orden de compra en la tabla 'Entrada'.
     * Utiliza consultas parametrizadas (PreparedStatement) para neutralizar 
     * amenazas de Inyección SQL, garantizando la seguridad en la persistencia.
     * Además, añade automáticamente la marca temporal con la función NOW() de SQL.
     * 
     * @param evento Nombre del evento seleccionado
     * @param tipo Nombre de la tarifa seleccionada
     * @param comprador Nombre del usuario solicitante
     * @param dni Documento de identidad o email del usuario
     * @param cantidad Volumen de tickets a adquirir
     * @param total Coste económico total calculado de la transacción
     * @return boolean True si el registro fue insertado con éxito en MySQL
     */
    public boolean guardarTicketBD(String evento, String tipo, String comprador, String dni, int cantidad, double total) {
        Connection con = null;
        PreparedStatement ps = null;
        boolean exito = false;

        // Sentencia SQL adaptada al 100% a tus tablas, columnas y claves foráneas reales
        String sql = "INSERT INTO Entrada (idEventoFK, idTipoFK, nombreCompradorEntrada, dniCompradorEntrada, fechaCompraEntrada, cantidadEntrada, pagoTotalEntrada) VALUES "
                   + "((SELECT idEvento FROM Eventos WHERE nombreEvento=?), (SELECT idTipoEntrada FROM TipoEntrada WHERE nombreTipoEntrada=?), ?, ?, NOW(), ?, ?)";

        try {
            con = config.getConexion();
            ps = con.prepareStatement(sql);
            
            // Mapeo seguro de variables en los marcadores de posición (?)
            ps.setString(1, evento);
            ps.setString(2, tipo);
            ps.setString(3, comprador);
            ps.setString(4, dni);
            ps.setInt(5, cantidad);
            ps.setDouble(6, total);

            // Ejecución del comando de inserción DML en el servidor
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                exito = true;
            }
        } catch (SQLException e) {
            System.err.println("Error en la inserción de la entrada: " + e.getMessage());
        } finally {
            config.cerrarConexion(con);
        }
        return exito;
    }
}