package proyecto;

import javax.swing.*;
import java.util.ArrayList;

// --- MODELOS DE DATOS ---

class Libro {
    int codigo;
    String titulo, autor;
    int cantidad;

    public Libro(int codigo, String titulo, String autor, int cantidad) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.cantidad = cantidad;
    }
}

class Usuario {
    String username, password, rol;
    public Usuario(String username, String password, String rol) {
        this.username = username;
        this.password = password;
        this.rol = rol;
    }
}

class Prestamo {
    Usuario estudiante;
    Libro libro;
    String estado; // "Pendiente", "Aprobado", "Devuelto"

    public Prestamo(Usuario estudiante, Libro libro) {
        this.estudiante = estudiante;
        this.libro = libro;
        this.estado = "Pendiente";
    }
}

// --- CLASE PRINCIPAL ---

public class Bibliosoluciones {
    static ArrayList<Libro> inventario = new ArrayList<>();
    static ArrayList<Usuario> usuarios = new ArrayList<>();
    static ArrayList<Prestamo> listaPrestamos = new ArrayList<>();
    static Usuario usuarioLogueado = null;

    public static void main(String[] args) {
        usuarios.add(new Usuario("admin", "1234", "Administrador"));
        usuarios.add(new Usuario("estudiante", "123", "Estudiante"));
        inventario.add(new Libro(101, "Java para Principiantes", "G. Lopez", 5));
        menuAcceso();
    }

    public static void menuAcceso() {
        String[] opciones = {"Iniciar Sesión", "Crear Cuenta", "Salir"};
        while (true) {
            int seleccion = JOptionPane.showOptionDialog(null, 
                "BIBLIOSOLUCIONES SAS\nPortal de Acceso", "Inicio",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);

            if (seleccion == 0) iniciarSesion();
            else if (seleccion == 1) crearCuenta();
            else if (seleccion == 2 || seleccion == -1) System.exit(0);
        }
    }

    public static void iniciarSesion() {
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Object[] message = { "Usuario:", userField, "Contraseña:", passField };

        int option = JOptionPane.showConfirmDialog(null, message, "Login", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String uInput = userField.getText();
            String pInput = new String(passField.getPassword());

            for (Usuario u : usuarios) {
                if (u.username.equals(uInput) && u.password.equals(pInput)) {
                    usuarioLogueado = u;
                    JOptionPane.showMessageDialog(null, "Bienvenido " + uInput + " (" + u.rol + ")");
                    if (u.rol.equals("Estudiante")) menuEstudiante();
                    else menuAdminDocente();
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos.");
        }
    }

    public static void crearCuenta() {
        String user = JOptionPane.showInputDialog("Defina su nombre de usuario:");
        if (user == null || user.isEmpty()) return;
        for (Usuario u : usuarios) {
            if (u.username.equalsIgnoreCase(user)) {
                JOptionPane.showMessageDialog(null, "Error: El usuario ya existe.");
                return;
            }
        }
        String pass = JOptionPane.showInputDialog("Defina su contraseña:");
        if (pass == null) return;
        String[] roles = {"Administrador", "Docente", "Estudiante"};
        int r = JOptionPane.showOptionDialog(null, "Seleccione su rol:", "Tipo de Cuenta",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, roles, roles[2]);
        if (r != -1) {
            usuarios.add(new Usuario(user, pass, roles[r]));
            JOptionPane.showMessageDialog(null, "Cuenta creada con éxito.");
        }
    }

    // ==========================================
    // MENÚS POR ROL
    // ==========================================

    public static void menuAdminDocente() {
        while (usuarioLogueado != null) {
            String menu = "PANEL ADMINISTRATIVO (" + usuarioLogueado.rol + ")\n" +
                          "1. Registrar Libro\n" +
                          "2. Actualizar Stock\n" +
                          "3. Consultar Libro\n" +
                          "4. Generar Reporte Inventario\n" +
                          "5. GESTIONAR SOLICITUDES (Pendientes)\n" +
                          "6. VER LIBROS PRESTADOS (Historial)\n" +
                          "7. Cerrar Sesión";

            String input = JOptionPane.showInputDialog(null, menu + "\nSeleccione una opción:");
            if (input == null || input.equals("7")) { usuarioLogueado = null; break; }

            switch (input) {
                case "1" -> registrarLibro();
                case "2" -> actualizarStock();
                case "3" -> consultarLibro();
                case "4" -> generarReporte();
                case "5" -> gestionarSolicitudes();
                case "6" -> verTodosLosPrestamos();
                default -> JOptionPane.showMessageDialog(null, "Opción no válida.");
            }
        }
    }

    public static void menuEstudiante() {
        while (usuarioLogueado != null) {
            String menu = "PORTAL ESTUDIANTIL\n" +
                          "1. Consultar Catálogo\n" +
                          "2. Solicitar Préstamo\n" +
                          "3. VER MIS PRÉSTAMOS / DEVOLVER\n" +
                          "4. Cerrar Sesión";

            String input = JOptionPane.showInputDialog(null, menu + "\nSeleccione una opción:");
            if (input == null || input.equals("4")) { usuarioLogueado = null; break; }

            switch (input) {
                case "1" -> consultarLibro();
                case "2" -> solicitarPrestamo();
                case "3" -> verMisPrestamos();
            }
        }
    }

    // ==========================================
    // LÓGICA DE PRÉSTAMOS Y DEVOLUCIONES
    // ==========================================

    public static void solicitarPrestamo() {
        try {
            int cod = Integer.parseInt(JOptionPane.showInputDialog("Código del libro para solicitar:"));
            for (Libro l : inventario) {
                if (l.codigo == cod) {
                    if (l.cantidad > 0) {
                        listaPrestamos.add(new Prestamo(usuarioLogueado, l));
                        JOptionPane.showMessageDialog(null, "Solicitud enviada al Administrador.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Sin stock disponible.");
                    }
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Libro no encontrado.");
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error en el código."); }
    }

    public static void verMisPrestamos() {
        StringBuilder sb = new StringBuilder("MIS LIBROS:\n");
        ArrayList<Prestamo> misP = new ArrayList<>();
        
        for (Prestamo p : listaPrestamos) {
            if (p.estudiante.username.equals(usuarioLogueado.username) && p.estado.equals("Aprobado")) {
                misP.add(p);
                sb.append(misP.size() - 1).append(". ").append(p.libro.titulo).append("\n");
            }
        }

        if (misP.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No tienes libros prestados actualmente.");
            return;
        }

        String res = JOptionPane.showInputDialog(sb.toString() + "\nIngrese el número para DEVOLVER (o cancelar):");
        if (res == null) return;
        try {
            int idx = Integer.parseInt(res);
            Prestamo p = misP.get(idx);
            p.estado = "Devuelto";
            p.libro.cantidad++; // El libro vuelve al inventario
            JOptionPane.showMessageDialog(null, "Has devuelto: " + p.libro.titulo + ". ¡Gracias!");
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Selección inválida."); }
    }

    public static void verTodosLosPrestamos() {
        StringBuilder sb = new StringBuilder("HISTORIAL DE PRÉSTAMOS ACTIVOS:\n");
        boolean hayActivos = false;
        for (Prestamo p : listaPrestamos) {
            if (p.estado.equals("Aprobado")) {
                sb.append("- ").append(p.estudiante.username).append(" tiene: ").append(p.libro.titulo).append("\n");
                hayActivos = true;
            }
        }
        if (!hayActivos) sb.append("No hay libros en préstamo actualmente.");
        JOptionPane.showMessageDialog(null, new JScrollPane(new JTextArea(sb.toString())));
    }

    public static void gestionarSolicitudes() {
        StringBuilder sb = new StringBuilder("SOLICITUDES PENDIENTES:\n");
        ArrayList<Prestamo> pendientes = new ArrayList<>();
        for (Prestamo p : listaPrestamos) {
            if (p.estado.equals("Pendiente")) {
                pendientes.add(p);
                sb.append(pendientes.size() - 1).append(". ").append(p.estudiante.username).append(" -> ").append(p.libro.titulo).append("\n");
            }
        }
        if (pendientes.isEmpty()) { JOptionPane.showMessageDialog(null, "No hay solicitudes pendientes."); return; }

        String res = JOptionPane.showInputDialog(sb.toString() + "\nIngrese número para APROBAR:");
        if (res == null) return;
        try {
            int idx = Integer.parseInt(res);
            Prestamo p = pendientes.get(idx);
            if (p.libro.cantidad > 0) {
                p.estado = "Aprobado";
                p.libro.cantidad--;
                JOptionPane.showMessageDialog(null, "¡Aprobado!");
            } else { JOptionPane.showMessageDialog(null, "Ya no hay stock."); }
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error."); }
    }

    // ==========================================
    // FUNCIONES BÁSICAS (INVENTARIO)
    // ==========================================

    public static void registrarLibro() {
        try {
            int cod = Integer.parseInt(JOptionPane.showInputDialog("Código:"));
            String tit = JOptionPane.showInputDialog("Título:");
            String aut = JOptionPane.showInputDialog("Autor:");
            int cant = Integer.parseInt(JOptionPane.showInputDialog("Cantidad:"));
            inventario.add(new Libro(cod, tit, aut, cant));
            JOptionPane.showMessageDialog(null, "Registrado.");
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error en datos."); }
    }

    public static void actualizarStock() {
        try {
            int cod = Integer.parseInt(JOptionPane.showInputDialog("Código:"));
            for (Libro l : inventario) {
                if (l.codigo == cod) {
                    l.cantidad = Integer.parseInt(JOptionPane.showInputDialog("Nueva cantidad:"));
                    JOptionPane.showMessageDialog(null, "Actualizado.");
                    return;
                }
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error."); }
    }

    public static void consultarLibro() {
        try {
            int cod = Integer.parseInt(JOptionPane.showInputDialog("Código:"));
            for (Libro l : inventario) {
                if (l.codigo == cod) {
                    JOptionPane.showMessageDialog(null, l.titulo + " | Autor: " + l.autor + " | Stock: " + l.cantidad);
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "No encontrado.");
        } catch (Exception e) { JOptionPane.showMessageDialog(null, "Error."); }
    }

    public static void generarReporte() {
        StringBuilder sb = new StringBuilder("ID | TÍTULO | STOCK\n------------------\n");
        for (Libro l : inventario) sb.append(l.codigo).append(" | ").append(l.titulo).append(" | ").append(l.cantidad).append("\n");
        JOptionPane.showMessageDialog(null, new JScrollPane(new JTextArea(sb.toString())));
    }
}