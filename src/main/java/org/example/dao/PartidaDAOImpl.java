package org.example.dao;

import org.example.model.Partida;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PartidaDAOImpl implements PartidaDAO {

    private final Connection connection;

    public PartidaDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int crear(Partida partida) {

        // fecha_partida la genera la BD automaticamente con CURRENT_TIMESTAMP
        String sql = "INSERT INTO PARTIDA(id_jugador, id_categoria, dificultad, puntaje_total, aciertos, total_preguntas) VALUES (?,?,?,?,?,?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, partida.getId_jugador());
            stmt.setInt(2, partida.getId_categoria());
            stmt.setString(3, partida.getDificultad());
            stmt.setInt(4, partida.getPuntaje_total());
            stmt.setInt(5, partida.getAciertos());
            stmt.setInt(6, partida.getTotal_preguntas());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    @Override
    public Partida leer(int id) {

        String sql = "SELECT * FROM PARTIDA WHERE id_partida=?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                Partida p = new Partida(
                        rs.getInt("id_partida"),
                        rs.getInt("id_jugador"),
                        rs.getInt("id_categoria"),
                        rs.getString("dificultad"),
                        rs.getInt("puntaje_total"),
                        rs.getInt("aciertos"),
                        rs.getInt("total_preguntas")
                );
                p.setFecha_partida(rs.getString("fecha_partida"));
                return p;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public void actualizar(Partida partida) {

        String sql = "UPDATE PARTIDA SET id_jugador=?, id_categoria=?, dificultad=?, puntaje_total=?, aciertos=?, total_preguntas=? WHERE id_partida=?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, partida.getId_jugador());
            stmt.setInt(2, partida.getId_categoria());
            stmt.setString(3, partida.getDificultad());
            stmt.setInt(4, partida.getPuntaje_total());
            stmt.setInt(5, partida.getAciertos());
            stmt.setInt(6, partida.getTotal_preguntas());
            stmt.setInt(7, partida.getId_partida());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(int id) {

        String sqlRespuestas = "DELETE FROM RESPUESTA WHERE id_partida=?";
        String sqlPartida = "DELETE FROM PARTIDA WHERE id_partida=?";

        try {
            PreparedStatement stmt1 = connection.prepareStatement(sqlRespuestas);
            stmt1.setInt(1, id);
            stmt1.executeUpdate();

            PreparedStatement stmt2 = connection.prepareStatement(sqlPartida);
            stmt2.setInt(1, id);
            stmt2.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Partida> listar() {

        List<Partida> lista = new ArrayList<>();

        String sql = "SELECT * FROM PARTIDA";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Partida p = new Partida(
                        rs.getInt("id_partida"),
                        rs.getInt("id_jugador"),
                        rs.getInt("id_categoria"),
                        rs.getString("dificultad"),
                        rs.getInt("puntaje_total"),
                        rs.getInt("aciertos"),
                        rs.getInt("total_preguntas")
                );
                p.setFecha_partida(rs.getString("fecha_partida"));
                lista.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
}