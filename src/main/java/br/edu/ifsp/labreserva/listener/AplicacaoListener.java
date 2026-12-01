package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.sql.Connection;
import java.sql.SQLException;

public class AplicacaoListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {

        System.out.println("[LabReserva] Iniciando aplicacao...");

        try (Connection conn = ConnectionFactory.getConnection()) {

            if (conn.isValid(5)) {
                System.out.println("[LabReserva] Banco conectado com sucesso!");
            } else {
                System.out.println("[LabReserva] Conexao invalida.");
            }

        } catch (SQLException e) {

            System.err.println("[LabReserva] Erro ao conectar ao banco: "
                    + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {

        System.out.println("[LabReserva] Aplicacao encerrada.");
    }
}