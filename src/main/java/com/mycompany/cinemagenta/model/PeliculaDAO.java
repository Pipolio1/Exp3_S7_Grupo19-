package com.mycompany.cinemagenta.model;

import com.mycompany.cinemagenta.model.Pelicula;
import com.mycompany.cinemagenta.conector.ConnectionDB;
import java.sql.*;
import java.util.*;

public class PeliculaDAO {

    public boolean insertar(Pelicula pelicula) {
        String sql = "INSERT INTO Cartelera (id, titulo, director, anio, duracion, genero) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pelicula.getId());
            ps.setString(2, pelicula.getTitulo());
            ps.setString(3, pelicula.getDirector());
            ps.setInt(4, pelicula.getAnio());
            ps.setInt(5, pelicula.getDuracion());
            ps.setString(6, pelicula.getGenero());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Pelicula> listar() {
        List<Pelicula> lista = new ArrayList<>();
        String sql = "SELECT * FROM Cartelera ORDER BY id DESC";
        try (Connection con = ConnectionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pelicula(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("director"),
                        rs.getInt("anio"),
                        rs.getInt("duracion"),
                        rs.getString("genero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Pelicula> buscarPorTitulo(String titulo) {
        List<Pelicula> lista = new ArrayList<>();
        String sql = "SELECT * FROM Cartelera WHERE titulo LIKE ?";
        try (Connection con = ConnectionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + titulo + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Pelicula(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("director"),
                        rs.getInt("anio"),
                        rs.getInt("duracion"),
                        rs.getString("genero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
