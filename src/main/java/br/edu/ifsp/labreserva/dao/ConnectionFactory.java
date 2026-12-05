package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;


public final class ConnectionFactory {

    public static final String NOME_JNDI = "java:comp/env/jdbc/LabReservaDB";

    private static volatile DataSource dataSource;

    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        return obterDataSource().getConnection();
    }

    /**
     * Usado somente FORA do Tomcat (importador de linha de comando, L05), onde não existe JNDI:
     * o programa cria o seu DataSource e o registra aqui antes de chamar os serviços.
     */
    public static void configurar(DataSource fonte) {
        dataSource = fonte;
    }

    private static DataSource obterDataSource() throws SQLException {
        DataSource ds = dataSource;
        if (ds == null) {
            synchronized (ConnectionFactory.class) {
                ds = dataSource;
                if (ds == null) {
                    try {
                        ds = (DataSource) new InitialContext().lookup(NOME_JNDI);
                    } catch (NamingException e) {
                        throw new SQLException("DataSource " + NOME_JNDI
                                + " não encontrado. Verifique o META-INF/context.xml.", e);
                    }
                    dataSource = ds;
                }
            }
        }
        return ds;
    }
}
