package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Laboratorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LaboratorioDAO {

    private static final String COLUNAS = "id, codigo, nome, capacidade, recursos, ativo";

    private final Connection conn;

    public LaboratorioDAO(Connection conn) {
        this.conn = conn;
    }

    public Optional<Laboratorio> buscarPorId(long id) throws SQLException {
        return buscarPorId(id, false);
    }

    /**
     * Lê o laboratório e TRAVA a linha até o fim da transação (SELECT ... FOR UPDATE).
     * Usado em J05/J06/J07 para serializar as operações sobre o mesmo laboratório.
     */
    public Optional<Laboratorio> buscarPorIdParaAtualizacao(long id) throws SQLException {
        return buscarPorId(id, true);
    }

    private Optional<Laboratorio> buscarPorId(long id, boolean travar) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios WHERE id = ?" + (travar ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Laboratorio> buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios WHERE codigo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public List<Laboratorio> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios ORDER BY codigo";
        List<Laboratorio> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean atualizar(Laboratorio l) throws SQLException {
        String sql = "UPDATE laboratorios SET codigo = ?, nome = ?, capacidade = ?, recursos = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getCodigo());
            ps.setString(2, l.getNome());
            ps.setInt(3, l.getCapacidade());
            ps.setString(4, l.getRecursos());
            ps.setBoolean(5, l.isAtivo());
            ps.setLong(6, l.getId());
            return ps.executeUpdate() > 0;
        }
    }
    
    public Laboratorio inserir(Laboratorio l) throws SQLException {
        String sql = "INSERT INTO laboratorios (codigo, nome, capacidade, recursos, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getCodigo());
            ps.setString(2, l.getNome());
            ps.setInt(3, l.getCapacidade());
            ps.setString(4, l.getRecursos());
            ps.setBoolean(5, l.isAtivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getLong(1));
            }
        }
        return l;
    }


    private Laboratorio mapear(ResultSet rs) throws SQLException {
        Laboratorio l = new Laboratorio();
        l.setId(rs.getLong("id"));
        l.setCodigo(rs.getString("codigo"));
        l.setNome(rs.getString("nome"));
        l.setCapacidade(rs.getInt("capacidade"));
        l.setRecursos(rs.getString("recursos"));
        l.setAtivo(rs.getBoolean("ativo"));
        return l;
    }
}
