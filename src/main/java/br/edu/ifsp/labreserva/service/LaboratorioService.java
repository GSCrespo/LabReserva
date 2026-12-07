package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.model.Laboratorio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class LaboratorioService {

    public List<Laboratorio> listarTodos() throws SQLException {

        try (Connection conn = ConnectionFactory.getConnection()) {

            LaboratorioDAO dao = new LaboratorioDAO(conn);

            return dao.listarTodos();
        }
    }

    public Laboratorio cadastrar(Laboratorio laboratorio) throws SQLException {

        try (Connection conn = ConnectionFactory.getConnection()) {

            LaboratorioDAO dao = new LaboratorioDAO(conn);

            if (dao.buscarPorCodigo(laboratorio.getCodigo()).isPresent()) {

                throw new IllegalArgumentException(
                        "Código de laboratório já cadastrado.");
            }

            return dao.inserir(laboratorio);
        }
    }

    // Atualizar laboratorio
    public Laboratorio atualizar(long id, Laboratorio laboratorio)
            throws SQLException {

        try (Connection conn = ConnectionFactory.getConnection()) {

            LaboratorioDAO dao = new LaboratorioDAO(conn);

            if (dao.buscarPorId(id).isEmpty()) {
                return null;
            }

            var existente = dao.buscarPorCodigo(laboratorio.getCodigo());

            if (existente.isPresent() && existente.get().getId() != id) {

                throw new IllegalArgumentException(
                        "Código de laboratório já cadastrado.");
            }

            laboratorio.setId(id);

            if (!dao.atualizar(laboratorio)) {
                return null;
            }

            return laboratorio;
        }
    }
}