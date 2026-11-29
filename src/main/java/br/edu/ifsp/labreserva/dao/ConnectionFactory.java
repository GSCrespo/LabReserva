package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public final class ConnectionFactory {

	private static final String DRIVER  = "com.mysql.cj.jdbc.Driver";
    private static final String URL     = "jdbc:mysql://localhost:3306/labreserva";
    private static final String USUARIO = "root";
    private static final String SENHA   = "SUA_SENHA_AQUI";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "Driver JDBC não encontrado (" + DRIVER + "). Copie o jar do MySQL para WEB-INF/lib.");
        }
    }

    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    private static String valor(String chave, String padrao) {
        String v = System.getProperty(chave);
        if (v == null || v.isEmpty()) v = System.getenv(chave);
        return (v == null || v.isEmpty()) ? padrao : v;
    }
}
