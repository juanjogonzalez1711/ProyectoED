package es.studium;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.CardLayout;
import java.awt.Choice;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Capa de Vista (UI) - Sistema de Venta de Tickets.
 * Diseña la interfaz gráfica del kiosko autoservicio utilizando componentes 
 * clásicos de AWT (Abstract Window Toolkit) coordinados con layouts avanzados.
 * * @author TuNombre y TuPareja
 * @version 1.0
 */
public class Vista {

    // Ventana física principal contenedora del Kiosko
    Frame ventana = new Frame("Kiosko Autoservicio - Venta de Tickets");
    
    // Contenedor dinámico central y gestor de pantallas (CardLayout)
    Panel contenedorCartas = new Panel();
    CardLayout cartasLayout = new CardLayout();

    // COMPONENTES - PANTALLA PRINCIPAL (Home)
    Panel panelHome = new Panel();
    Label lblBienvenida = new Label("BIENVENIDO AL KIOSKO DE TICKETS", Label.CENTER);
    Button btnInfoEventos = new Button("Información de Eventos");
    Button btnSacarTicket = new Button("Sacar Ticket");

    // COMPONENTES - PANTALLA CONSULTA Y FORMULARIO DE CLIENTE
    Panel panelFormulario = new Panel();
    TextArea txtAreaEventos = new TextArea(5, 40); // Visor de registros SQL
    Choice comboEventos = new Choice(); // Desplegable de selección AWT
    Choice comboTipos = new Choice();   
    TextField txtNombre = new TextField(20);
    TextField txtEmail = new TextField(25); // Componente modificado para el Email en lugar de DNI
    TextField txtCantidad = new TextField(5);
    Button btnSiguiente = new Button("Siguiente");
    Button btnVolverHome = new Button("Volver");

    // COMPONENTES - PANTALLA DE RESUMEN DE TRANSACCIÓN
    Panel panelResumen = new Panel();
    TextArea txtAreaResumen = new TextArea(8, 40); // Desglose monetario
    Button btnConfirmarPagar = new Button("Confirmar y Pagar");
    Button btnCancelar = new Button("Cancelar");

    // COMPONENTES - PANTALLA FINAL DE AGRADECIMIENTO
    Panel panelFinal = new Panel();
    Label lblGracias = new Label("¡Gracias por su compra! Su ticket ha sido procesado.", Label.CENTER);
    Button btnAceptarFinal = new Button("Aceptar");

    /**
     * Constructor de la clase. Inicializa, maqueta y distribuye todos los 
     * componentes gráficos sobre los paneles de la interfaz.
     */
    public Vista() {
        // Configuración de disposiciones espaciales principales
        ventana.setLayout(new BorderLayout());
        contenedorCartas.setLayout(cartasLayout);

        // --- MAQUETACIÓN DE PANTALLA 1: HOME (Estructura en Rejilla Vertical) ---
        panelHome.setLayout(new GridLayout(3, 1, 10, 10));
        lblBienvenida.setBackground(Color.LIGHT_GRAY);
        panelHome.add(lblBienvenida);
        panelHome.add(btnInfoEventos);
        panelHome.add(btnSacarTicket);

        // --- MAQUETACIÓN DE PANTALLA 2: FORMULARIO (Diseño Mixto) ---
        panelFormulario.setLayout(new BorderLayout());
        txtAreaEventos.setEditable(false); // Evita alteraciones externas del texto
        panelFormulario.add(txtAreaEventos, BorderLayout.NORTH);
        
        // Rejilla de inserción de campos de entrada de datos
        Panel panelCampos = new Panel(new GridLayout(6, 2, 5, 5));
        panelCampos.add(new Label("Selecciona Evento:"));
        panelCampos.add(comboEventos);
        panelCampos.add(new Label("Tipo de Entrada:"));
        panelCampos.add(comboTipos);
        panelCampos.add(new Label("Nombre Completo:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new Label("Email del Cliente:")); // Texto de etiqueta actualizado
        panelCampos.add(txtEmail);
        panelCampos.add(new Label("Cantidad:"));
        panelCampos.add(txtCantidad);
        panelCampos.add(btnVolverHome);
        panelCampos.add(btnSiguiente);
        panelFormulario.add(panelCampos, BorderLayout.CENTER);

        // --- MAQUETACIÓN DE PANTALLA 3: CONFIRMACIÓN ---
        panelResumen.setLayout(new BorderLayout());
        txtAreaResumen.setEditable(false);
        panelResumen.add(new Label("Resumen de Transacción:", Label.CENTER), BorderLayout.NORTH);
        panelResumen.add(txtAreaResumen, BorderLayout.CENTER);
        
        Panel panelBotonesResumen = new Panel(new FlowLayout());
        panelBotonesResumen.add(btnCancelar);
        panelBotonesResumen.add(btnConfirmarPagar);
        panelResumen.add(panelBotonesResumen, BorderLayout.SOUTH);

        // --- MAQUETACIÓN DE PANTALLA 4: FINALIZACIÓN ---
        panelFinal.setLayout(new GridLayout(2, 1, 10, 10));
        lblGracias.setBackground(Color.GREEN);
        panelFinal.add(lblGracias);
        panelFinal.add(btnAceptarFinal);

        // Inserción ordenada de los paneles secundarios dentro del CardLayout
        contenedorCartas.add(panelHome, "P_HOME");
        contenedorCartas.add(panelFormulario, "P_FORMULARIO");
        contenedorCartas.add(panelResumen, "P_RESUMEN");
        contenedorCartas.add(panelFinal, "P_FINAL");

        // Adición del organizador de cartas a la zona central de la ventana
        ventana.add(contenedorCartas, BorderLayout.CENTER);

        // Atributos físicos y dimensiones de la UI
        ventana.setSize(450, 400);
        ventana.setLocationRelativeTo(null); // Centrado de coordenadas en pantalla
        
        // Gestión anónima del control de apagado para liberar recursos al cerrar la ventana
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
    }

    // Métodos funcionales de navegación para la alternancia de ventanas desde el Controlador
    public void mostrarPantallaHome() {
        cartasLayout.show(contenedorCartas, "P_HOME");
    }

    public void mostrarPantallaFormulario() {
        cartasLayout.show(contenedorCartas, "P_FORMULARIO");
    }

    public void mostrarPantallaResumen() {
        cartasLayout.show(contenedorCartas, "P_RESUMEN");
    }

    public void mostrarPantallaFinal() {
        cartasLayout.show(contenedorCartas, "P_FINAL");
    }
}