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

    /** Agenda de um laboratório entre duas datas (inclusive): só reservas ativas. */
    public List<Reserva> listarAgenda(long laboratorioId, LocalDate de, LocalDate ate) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas "
                + "WHERE laboratorio_id = ? AND data BETWEEN ? AND ? AND status IN ('PENDENTE','CONFIRMADA') "
                + "ORDER BY data, hora_inicio";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, laboratorioId);
            ps.setObject(2, de);
            ps.setObject(3, ate);
            return lista(ps);
        }
    }

    /** Todas as reservas de um usuário, em qualquer status, da mais recente para a mais antiga. */
    public List<Reserva> listarPorUsuario(long usuarioId) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE usuario_id = ? "
                + "ORDER BY data DESC, hora_inicio DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            return lista(ps);
        }
    }

    /** Reservas aguardando aprovação do administrador. */
    public List<Reserva> listarPendentes() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE status = 'PENDENTE' ORDER BY data, hora_inicio";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            return lista(ps);
        }
    }

    // A01 - Listar todas as reservas com filtros opcionais
    public List<Reserva> listarTodas(StatusReserva status, Long laboratorioId)
            throws SQLException {

        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE 1 = 1";

        if (status != null) {
            sql += " AND status = ?";
        }

        if (laboratorioId != null) {
            sql += " AND laboratorio_id = ?";
        }

        sql += " ORDER BY data DESC, hora_inicio DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            int indice = 1;

            if (status != null) {
                ps.setString(indice++, status.name());
            }

            if (laboratorioId != null) {
                ps.setLong(indice, laboratorioId);
            }

            return lista(ps);
        }
    }

    /**
     * Reservas ativas do laboratório que se sobrepõem à faixa informada.
     * Sobreposição: inicio_existente < fim_novo E fim_existente > inicio_novo
     * (uma termina às 10:00 e a outra começa às 10:00: NÃO há conflito).
     */
    public List<Reserva> buscarAtivasSobrepostas(long laboratorioId, LocalDate data,
            LocalTime inicio, LocalTime fim) throws SQLException {

        return sobrepostas(laboratorioId, data, inicio, fim, 0, false);
    }

    /** Igual à anterior, ignorando uma reserva e travando as linhas lidas. */
    public List<Reserva> buscarAtivasSobrepostasParaAtualizacao(long laboratorioId, LocalDate data,
            LocalTime inicio, LocalTime fim, long ignorarId) throws SQLException {

        return sobrepostas(laboratorioId, data, inicio, fim, ignorarId, true);
    }

    private List<Reserva> sobrepostas(long laboratorioId, LocalDate data, LocalTime inicio, LocalTime fim,
            long ignorarId, boolean travar) throws SQLException {

        String sql = "SELECT " + COLUNAS + " FROM reservas "
                + "WHERE laboratorio_id = ? AND data = ? AND status IN ('PENDENTE','CONFIRMADA') "
                + "AND hora_inicio < ? AND hora_fim > ? AND id <> ?"
                + (travar ? " FOR UPDATE" : "");

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, laboratorioId);
            ps.setObject(2, data);
            ps.setObject(3, fim);
            ps.setObject(4, inicio);
            ps.setLong(5, ignorarId);

            return lista(ps);
        }
    }

    /** Quantas reservas ativas o usuário tem daqui para frente (limite do ALUNO). */
    public int contarFuturasAtivas(long usuarioId, LocalDate hoje, LocalTime agora) throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservas WHERE usuario_id = ? AND status IN ('PENDENTE','CONFIRMADA') "
                + "AND (data > ? OR (data = ? AND hora_inicio > ?))";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setObject(2, hoje);
            ps.setObject(3, hoje);
            ps.setObject(4, agora);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Reserva inserir(Reserva r) throws SQLException {

        if (r.getCriadaEm() == null) {
            r.setCriadaEm(LocalDateTime.now().withNano(0));
        }

        String sql = "INSERT INTO reservas (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
                + "participantes, finalidade, status, criada_em, grupo_recorrencia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getLaboratorioId());
            ps.setLong(2, r.getUsuarioId());
            ps.setObject(3, r.getData());
            ps.setObject(4, r.getHoraInicio());
            ps.setObject(5, r.getHoraFim());
            ps.setInt(6, r.getParticipantes());
            ps.setString(7, r.getFinalidade());
            ps.setString(8, r.getStatus().name());
            ps.setObject(9, r.getCriadaEm());
            ps.setString(10, r.getGrupoRecorrencia());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setId(keys.getLong(1));
                }
            }
        }

        return r;
    }

    private List<Reserva> lista(PreparedStatement ps) throws SQLException {

        List<Reserva> lista = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }

        return lista;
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