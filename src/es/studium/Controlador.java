package es.studium;

import java.awt.Button;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

/**
 * Capa de Controlador - Sistema de Venta de Tickets.
 * Implementa las interfaces controladoras de eventos de AWT. Actúa como mediador
 * coordinando las llamadas de interacción del usuario en la Vista con los procesos del Modelo.
 * * @author TuNombre y TuPareja
 * @version 1.0
 */
public class Controlador implements ActionListener, WindowListener {

    // Instancias de acoplamiento del patrón arquitectónico MVC
    Vista vista;
    Modelo modelo;

    // Buffer de variables de control de estado de transacción
    String eventoSeleccionado = "";
    String tipoSeleccionado = "";
    String nombreCliente = "";
    String emailCliente = ""; // Variable modificada para el Email en lugar de DNI
    int cantidadTickets = 0;
    double precioUnitario = 0.0;
    double precioTotal = 0.0;

    /**
     * Constructor del controlador. Vincula los componentes de la vista con sus 
     * respectivos escuchadores (Listeners) de eventos físicos.
     * * @param vista Capa de presentación visual
     * @param modelo Capa logicial de datos
     */
    public Controlador(Vista vista, Modelo modelo) {
        this.vista = vista;
        this.modelo = modelo;

        // Enlace del receptor del cierre de la ventana física
        this.vista.ventana.addWindowListener(this);

        // Registro de escuchadores sobre la colección de botones de la interfaz
        this.vista.btnInfoEventos.addActionListener(this);
        this.vista.btnSacarTicket.addActionListener(this);
        this.vista.btnVolverHome.addActionListener(this);
        this.vista.btnSiguiente.addActionListener(this);
        this.vista.btnCancelar.addActionListener(this);
        this.vista.btnConfirmarPagar.addActionListener(this);
        this.vista.btnAceptarFinal.addActionListener(this);

        // Hace visible la ventana del sistema tras finalizar la carga estructural
        this.vista.ventana.setVisible(true);
    }

    /**
     * Intercepta y procesa todos los clics físicos realizados en la aplicación.
     * * @param e Evento de acción capturado por el entorno operativo
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        // Extracción de la etiqueta descriptiva del componente emisor
        String botonPulsado = ((Button) e.getSource()).getLabel();

        // FLUJO - PANTALLA INICIAL: Solicitud de catálogo
        if (botonPulsado.equals("Información de Eventos")) {
            String datosEventos = modelo.obtenerListaEventos();
            vista.txtAreaEventos.setText(datosEventos);
            
            // Sincronización de componentes dinámicos Choice con MySQL
            modelo.cargarComboEventos(vista.comboEventos);
            modelo.cargarComboTipos(vista.comboTipos);
            
            vista.mostrarPantallaFormulario();
        }
        // FLUJO - PANTALLA INICIAL: Acceso directo a compra rápida
        else if (botonPulsado.equals("Sacar Ticket")) {
            vista.txtAreaEventos.setText("--- FORMULARIO DE COMPRA RÁPIDA ---");
            modelo.cargarComboEventos(vista.comboEventos);
            modelo.cargarComboTipos(vista.comboTipos);
            
            vista.mostrarPantallaFormulario();
        }
        // FLUJO - FORMULARIO: Cancelación y retorno de navegación
        else if (botonPulsado.equals("Volver")) {
            vista.mostrarPantallaHome();
        }
        // FLUJO - FORMULARIO: Validación sintáctica de datos del solicitante
        else if (botonPulsado.equals("Siguiente")) {
            try {
                // Captura y limpieza de espacios en blanco de los controles
                eventoSeleccionado = vista.comboEventos.getSelectedItem();
                tipoSeleccionado = vista.comboTipos.getSelectedItem();
                nombreCliente = vista.txtNombre.getText().trim();
                emailCliente = vista.txtEmail.getText().trim(); // Captura modificada al nuevo txtEmail de la Vista
                cantidadTickets = Integer.parseInt(vista.txtCantidad.getText().trim());

                // Validación lógica manual de obligatoriedad de campos (incluyendo el email)
                if (nombreCliente.isEmpty() || emailCliente.isEmpty() || cantidadTickets <= 0) {
                    throw new Exception();
                }

                // Procesamiento aritmético de importes financieros a través del Modelo
                precioUnitario = modelo.obtenerPrecioTipo(tipoSeleccionado);
                precioTotal = precioUnitario * cantidadTickets;

                // Generación estructurada del resumen reflejando exclusivamente el Email
                String resumen = "RESUMEN DE COMPRA KIOSKO\n"
                               + "===========================\n"
                               + "Evento: " + eventoSeleccionado + "\n"
                               + "Tipo Entrada: " + tipoSeleccionado + " (Precio Unitario: " + precioUnitario + "€)\n"
                               + "Cantidad: " + cantidadTickets + "\n\n"
                               + "DATOS DEL SOLICITANTE:\n"
                               + "Nombre: " + nombreCliente + "\n"
                               + "Email: " + emailCliente + "\n"
                               + "===========================\n"
                               + "TOTAL IMPORTE: " + precioTotal + " €";

                vista.txtAreaResumen.setText(resumen);
                vista.mostrarPantallaResumen();

            } catch (Exception ex) {
                // Notificación visual de error en el canal informativo de la pantalla
                vista.txtAreaEventos.setText("[AVISO] Rellena todos los campos correctamente y pon una cantidad válida.");
            }
        }
        // FLUJO - RESUMEN: Abortar transacción en curso
        else if (botonPulsado.equals("Cancelar")) {
            limpiarCamposFormulario();
            vista.mostrarPantallaHome();
        }
        // FLUJO - RESUMEN: Confirmación de orden de pago y registro definitivo
        else if (botonPulsado.equals("Confirmar y Pagar")) {
            // Envío adaptado de parámetros al modelo utilizando la variable emailCliente
            boolean insertadoCorrectamente = modelo.guardarTicketBD(
                eventoSeleccionado, tipoSeleccionado, nombreCliente, emailCliente, cantidadTickets, precioTotal
            );

            if (insertadoCorrectamente) {
                vista.mostrarPantallaFinal();
            } else {
                vista.txtAreaResumen.setText("[ERROR] No se pudo guardar el ticket en la Base de Datos. Comprueba la conexión.");
            }
        }
        // FLUJO - PANTALLA FINAL: Finalización de sesión y reset de variables
        else if (botonPulsado.equals("Aceptar")) {
            limpiarCamposFormulario();
            vista.mostrarPantallaHome();
        }
    }

    /**
     * Vacía las cajas de entrada de texto de la Vista para garantizar la privacidad 
     * de los datos entre diferentes transacciones de clientes del kiosko.
     */
    private void limpiarCamposFormulario() {
        vista.txtNombre.setText("");
        vista.txtEmail.setText(""); // Limpieza adaptada al campo txtEmail
        vista.txtCantidad.setText("");
        vista.txtAreaEventos.setText("");
        vista.txtAreaResumen.setText("");
    }

    // --- MÉTODOS OBLIGATORIOS EXIGIDOS POR LA INTERFAZ WINDOWLISTENER ---
    @Override
    public void windowClosing(WindowEvent e) {
        // Destrucción del proceso de ejecución de la JVM al pulsar en el botón 'X'
        System.exit(0);
    }

    @Override
    public void windowActivated(WindowEvent e) {}
    @Override
    public void windowClosed(WindowEvent e) {}
    @Override
    public void windowDeactivated(WindowEvent e) {}
    @Override
    public void windowDeiconified(WindowEvent e) {}
    @Override
    public void windowIconified(WindowEvent e) {}
    @Override
    public void windowOpened(WindowEvent e) {}
}