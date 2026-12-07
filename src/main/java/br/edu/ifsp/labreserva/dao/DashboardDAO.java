package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.time.DayOfWeek;

public class DashboardDAO {

    public Map<String, Integer> reservasPorStatus()
            throws SQLException {

        Map<String, Integer> resultado = new LinkedHashMap<>();

        String sql = "SELECT status, COUNT(*) AS total "
                   + "FROM reservas GROUP BY status";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                resultado.put(
                    rs.getString("status"),
                    rs.getInt("total")
                );
            }
        }

        return resultado;
    }

    public Map<String, Integer> laboratoriosMaisUsados()
            throws SQLException {

        Map<String, Integer> resultado = new LinkedHashMap<>();

        String sql = "SELECT l.nome, COUNT(*) AS total "
                   + "FROM reservas r "
                   + "JOIN laboratorios l ON r.laboratorio_id = l.id "
                   + "WHERE r.status = 'CONFIRMADA' "
                   + "GROUP BY l.id, l.nome "
                   + "ORDER BY total DESC, l.id "
                   + "LIMIT 3";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                resultado.put(
                    rs.getString("nome"),
                    rs.getInt("total")
                );
            }
        }

        return resultado;
    }

    public String horarioMaiorProcura() throws SQLException {

        String sql = "SELECT hora_inicio, COUNT(*) AS total "
                   + "FROM reservas "
                   + "WHERE status IN ('PENDENTE', 'CONFIRMADA') "
                   + "GROUP BY hora_inicio "
                   + "ORDER BY total DESC, hora_inicio "
                   + "LIMIT 1";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getString("hora_inicio");
            }
        }

        return "Sem reservas";
    }
    
    public Map<String, Double> ocupacaoSemana()
            throws SQLException {

        Map<String, Double> resultado = new LinkedHashMap<>();

        LocalDate inicio = LocalDate.now()
                .with(DayOfWeek.MONDAY);

        LocalDate fim = inicio.plusDays(4);

        String sql = "SELECT l.codigo, "
                   + "ROUND(COALESCE(SUM(TIME_TO_SEC("
                   + "TIMEDIFF(r.hora_fim, r.hora_inicio))), 0) "
                   + "/ 288000 * 100, 2) AS ocupacao "
                   + "FROM laboratorios l "
                   + "LEFT JOIN reservas r ON l.id = r.laboratorio_id "
                   + "AND r.data BETWEEN ? AND ? "
                   + "AND r.status IN ('PENDENTE', 'CONFIRMADA') "
                   + "WHERE l.ativo = TRUE "
                   + "GROUP BY l.id, l.codigo "
                   + "ORDER BY l.codigo";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, inicio);
            stmt.setObject(2, fim);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    resultado.put(
                        rs.getString("codigo"),
                        rs.getDouble("ocupacao")
                    );
                }
            }
        }

        return resultado;
    }
}