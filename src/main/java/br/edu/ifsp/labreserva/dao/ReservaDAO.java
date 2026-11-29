package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaDAO {

    private static final String COLUNAS = "id, laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
            + "participantes, finalidade, status, criada_em, grupo_recorrencia";

    private final Connection conn;

    public ReservaDAO(Connection conn) {
        this.conn = conn;
    }

    public Optional<Reserva> buscarPorId(long id) throws SQLException {
        return buscarPorId(id, false);
    }

    /** Lê a reserva travando a linha até o fim da transação (usado em J07). */
    public Optional<Reserva> buscarPorIdParaAtualizacao(long id) throws SQLException {
        return buscarPorId(id, true);
    }

    private Optional<Reserva> buscarPorId(long id, boolean travar) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE id = ?" + (travar ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public boolean atualizarStatus(long id, StatusReserva novoStatus) throws SQLException {
        String sql = "UPDATE reservas SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, novoStatus.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getLong("id"));
        r.setLaboratorioId(rs.getLong("laboratorio_id"));
        r.setUsuarioId(rs.getLong("usuario_id"));
        r.setData(rs.getObject("data", LocalDate.class));
        r.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        r.setHoraFim(rs.getObject("hora_fim", LocalTime.class));
        r.setParticipantes(rs.getInt("participantes"));
        r.setFinalidade(rs.getString("finalidade"));
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        r.setCriadaEm(rs.getObject("criada_em", LocalDateTime.class));
        r.setGrupoRecorrencia(rs.getString("grupo_recorrencia"));
        return r;
    }
}
