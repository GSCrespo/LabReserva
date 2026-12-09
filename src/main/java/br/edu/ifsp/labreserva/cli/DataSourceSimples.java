package br.edu.ifsp.labreserva.cli;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;
import javax.sql.DataSource;

/**
 * DataSource mínimo para programas que rodam FORA do Tomcat (onde não há JNDI nem pool).
 * É o único lugar do projeto que usa DriverManager, e ele não roda no Tomcat (N02).
 */
public class DataSourceSimples implements DataSource {

    private final String url;
    private final String usuario;
    private final String senha;

    public DataSourceSimples(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    @Override
    public Connection getConnection(String usuario, String senha) throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    @Override public PrintWriter getLogWriter() { return null; }
    @Override public void setLogWriter(PrintWriter out) { }
    @Override public void setLoginTimeout(int segundos) { DriverManager.setLoginTimeout(segundos); }
    @Override public int getLoginTimeout() { return DriverManager.getLoginTimeout(); }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public <T> T unwrap(Class<T> tipo) throws SQLException {
        throw new SQLException("Não é um wrapper de " + tipo.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> tipo) {
        return false;
    }
}
