package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abre a conexão, executa a operação e SEMPRE a devolve ao pool (N03).
 * emTransacao faz commit/rollback; semTransacao serve para consultas e operações de um só comando.
 */
final class ExecutorBanco {

    @FunctionalInterface
    interface Operacao<T> {
        T executar(Connection conn) throws SQLException;
    }

    private ExecutorBanco() { }

    static <T> T semTransacao(Operacao<T> operacao) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            return operacao.executar(conn);
        } catch (SQLException e) {
            throw new AplicacaoException("Erro ao acessar o banco de dados.", e);
        }
    }

    static <T> T emTransacao(Operacao<T> operacao) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            try {
                conn.setAutoCommit(false);
                T resultado = operacao.executar(conn);
                conn.commit();
                return resultado;
            } catch (SQLException e) {
                reverter(conn);
                throw new AplicacaoException("Erro ao acessar o banco de dados.", e);
            } catch (RuntimeException e) {
                reverter(conn);
                throw e;
            } finally {
                restaurarAutoCommit(conn);
            }
        } catch (SQLException e) {
            throw new AplicacaoException("Erro ao acessar o banco de dados.", e);
        }
    }

    private static void reverter(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignorada) {
            // a conexão será fechada de qualquer forma
        }
    }

    private static void restaurarAutoCommit(Connection conn) {
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignorada) {
            // conexão quebrada: o pool a descarta
        }
    }
}
