package com.mycompany.cinemagenta;

import com.mycompany.cinemagenta.model.PeliculaDAO;
import com.mycompany.cinemagenta.model.Pelicula;
import com.mycompany.cinemagenta.conector.ConnectionDB;
import javax.swing.*;
import java.sql.*;
import java.util.List;

public class CineMagenta extends JFrame {

    PeliculaDAO dao = new PeliculaDAO();

    public CineMagenta() {
        setTitle("Sistema Cine Magenta");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu menuPeliculas = new JMenu("Películas");
        JMenuItem agregar = new JMenuItem("Agregar");
        JMenuItem listar = new JMenuItem("Listar");
        JMenuItem buscar = new JMenuItem("Buscar");
        JMenuItem modificar = new JMenuItem("Modificar");
        JMenuItem eliminar = new JMenuItem("Eliminar");
        JMenuItem salir = new JMenuItem("Salir");

        menuPeliculas.add(agregar);
        menuPeliculas.add(listar);
        menuPeliculas.add(buscar);
        menuPeliculas.add(modificar);
        menuPeliculas.add(eliminar);
        menuPeliculas.addSeparator();
        menuPeliculas.add(salir);

        menuBar.add(menuPeliculas);
        setJMenuBar(menuBar);

        salir.addActionListener(e -> System.exit(0));
        agregar.addActionListener(e -> agregarPelicula());
        listar.addActionListener(e -> listarPeliculasDB());
        buscar.addActionListener(e -> buscarPelicula());
        modificar.addActionListener(e -> modificarPelicula());
        eliminar.addActionListener(e -> eliminarPelicula());
    }

    // Agregar película con ID aleatorio
    private void agregarPelicula() {
        try (Connection con = ConnectionDB.getConnection()) {
            int randomId;
            do {
                randomId = (int) (Math.random() * 9000) + 1000;
                PreparedStatement check = con.prepareStatement("SELECT COUNT(*) FROM Cartelera WHERE id = ?");
                check.setInt(1, randomId);
                ResultSet rs = check.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) break;
            } while (true);

            JLabel idLabel = new JLabel("ID generado: " + randomId);
            JTextField tituloField = new JTextField();
            JTextField directorField = new JTextField();
            JTextField anioField = new JTextField();
            JTextField duracionField = new JTextField();
            String[] generos = {"Comedia", "Drama", "Accion", "Terror", "Ciencia Ficcion", "Romance"};
            JComboBox<String> generoBox = new JComboBox<>(generos);

            Object[] inputs = {
                idLabel,
                "Título:", tituloField,
                "Director:", directorField,
                "Año:", anioField,
                "Duración (minutos):", duracionField,
                "Género:", generoBox
            };

            int opcion = JOptionPane.showConfirmDialog(this, inputs, "Agregar Película", JOptionPane.OK_CANCEL_OPTION);
            if (opcion != JOptionPane.OK_OPTION) return;

            try {
                int anio = Integer.parseInt(anioField.getText().trim());
                int duracion = Integer.parseInt(duracionField.getText().trim());
                String titulo = tituloField.getText().trim();
                String director = directorField.getText().trim();
                String genero = (String) generoBox.getSelectedItem();

                Pelicula p = new Pelicula(randomId, titulo, director, anio, duracion, genero);

                if (dao.insertar(p)) {
                    JOptionPane.showMessageDialog(this, "Película guardada con ID: " + randomId);
                } else {
                    JOptionPane.showMessageDialog(this, "Error al guardar la película.");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Año y Duración deben ser números.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la base de datos: " + ex.getMessage());
        }
    }

    // Listar películas con scroll
    private void listarPeliculasDB() {
        List<Pelicula> peliculas = dao.listar();

        if (peliculas == null || peliculas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay películas registradas.");
            return;
        }

        StringBuilder sb = new StringBuilder("Películas registradas:\n\n");
        for (Pelicula p : peliculas) {
            sb.append("ID: ").append(p.getId()).append("\n")
              .append("Título: ").append(p.getTitulo()).append("\n")
              .append("Director: ").append(p.getDirector()).append("\n")
              .append("Año: ").append(p.getAnio()).append("\n")
              .append("Duración: ").append(p.getDuracion()).append(" min\n")
              .append("Género: ").append(p.getGenero()).append("\n")
              .append("----------------------------\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Cartelera", JOptionPane.INFORMATION_MESSAGE);
    }

    // Buscar película usando DAO
    private void buscarPelicula() {
        String titulo = JOptionPane.showInputDialog(this, "Ingrese título a buscar:");
        if (titulo == null || titulo.trim().isEmpty()) return;

        List<Pelicula> resultados = dao.buscarPorTitulo(titulo);

        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron películas con ese título.");
            return;
        }

        StringBuilder sb = new StringBuilder("Resultados de búsqueda:\n\n");
        for (Pelicula p : resultados) {
            sb.append("ID: ").append(p.getId()).append("\n")
              .append("Título: ").append(p.getTitulo()).append("\n")
              .append("Director: ").append(p.getDirector()).append("\n")
              .append("Año: ").append(p.getAnio()).append("\n")
              .append("Duración: ").append(p.getDuracion()).append(" min\n")
              .append("Género: ").append(p.getGenero()).append("\n")
              .append("----------------------------\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Resultado de búsqueda", JOptionPane.INFORMATION_MESSAGE);
    }

    // Modificar película (igual que antes)
    private void modificarPelicula() {
        String idStr = JOptionPane.showInputDialog(this, "Ingrese ID de la película a modificar:");
        if (idStr == null) return;

        try {
            int id = Integer.parseInt(idStr);

            try (Connection con = ConnectionDB.getConnection()) {
                String sql = "SELECT * FROM Cartelera WHERE id = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, "No existe una película con ese ID.");
                    return;
                }

                JTextField tituloField = new JTextField(rs.getString("titulo"));
                JTextField directorField = new JTextField(rs.getString("director"));
                JTextField anioField = new JTextField(String.valueOf(rs.getInt("anio")));
                JTextField duracionField = new JTextField(String.valueOf(rs.getInt("duracion")));
                String[] generos = {"Comedia", "Drama", "Accion", "Terror", "Ciencia Ficcion", "Romance"};
                JComboBox<String> generoBox = new JComboBox<>(generos);
                generoBox.setSelectedItem(rs.getString("genero"));

                Object[] inputs = {
                    "Título:", tituloField,
                    "Director:", directorField,
                    "Año:", anioField,
                    "Duración:", duracionField,
                    "Género:", generoBox
                };

                int opcion = JOptionPane.showConfirmDialog(this, inputs, "Modificar Película", JOptionPane.OK_CANCEL_OPTION);
                if (opcion != JOptionPane.OK_OPTION) return;

                String titulo = tituloField.getText().trim();
                String director = directorField.getText().trim();
                int anio = Integer.parseInt(anioField.getText().trim());
                int duracion = Integer.parseInt(duracionField.getText().trim());
                String genero = (String) generoBox.getSelectedItem();

                String update = "UPDATE Cartelera SET titulo=?, director=?, anio=?, duracion=?, genero=? WHERE id=?";
                PreparedStatement updatePs = con.prepareStatement(update);
                updatePs.setString(1, titulo);
                updatePs.setString(2, director);
                updatePs.setInt(3, anio);
                updatePs.setInt(4, duracion);
                updatePs.setString(5, genero);
                updatePs.setInt(6, id);
                updatePs.executeUpdate();

                JOptionPane.showMessageDialog(this, "Película modificada con éxito!");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en modificación: " + ex.getMessage());
        }
    }

    // Eliminar película (igual que antes)
    private void eliminarPelicula() {
        String idStr = JOptionPane.showInputDialog(this, "Ingrese ID de la película a eliminar:");
        if (idStr == null) return;

        try {
            int id = Integer.parseInt(idStr);

            try (Connection con = ConnectionDB.getConnection()) {
                String sql = "DELETE FROM Cartelera WHERE id = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, id);
                int filas = ps.executeUpdate();

                if (filas > 0) {
                    JOptionPane.showMessageDialog(this, "Película eliminada.");
                } else {
                    JOptionPane.showMessageDialog(this, "No existe una película con ese ID.");
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CineMagenta().setVisible(true));
    }
}
