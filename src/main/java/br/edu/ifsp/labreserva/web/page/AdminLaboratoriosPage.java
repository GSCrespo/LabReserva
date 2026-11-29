package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Page Controller de /admin/laboratorios: cadastro, edição e ativação, com Validator + PRG. */
@WebServlet("/admin/laboratorios")
public class AdminLaboratoriosPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;

        Laboratorio form = new Laboratorio();
        form.setAtivo(true);
        Long editar = lerLong(req.getParameter("editar"));
        if (editar != null) {
            try (Connection conn = ConnectionFactory.getConnection()) {
                form = new LaboratorioDAO(conn).buscarPorId(editar).orElse(form);
            } catch (SQLException e) {
                throw new ServletException("Erro ao consultar o laboratório.", e);
            }
        }
        abrir(req, resp, form, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;

        if ("alternar".equals(req.getParameter("acao"))) {
            alternarAtivo(req, resp);
        } else {
            salvar(req, resp);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> erros = new ArrayList<>();
        Laboratorio form = new Laboratorio();
        form.setId(lerLong(req.getParameter("id")));
        form.setCodigo(req.getParameter("codigo") == null ? null : req.getParameter("codigo").trim().toUpperCase());
        form.setNome(req.getParameter("nome"));
        form.setRecursos(req.getParameter("recursos"));
        form.setAtivo("on".equals(req.getParameter("ativo")));
        try {
            form.setCapacidade(Integer.parseInt(req.getParameter("capacidade").trim()));
        } catch (RuntimeException e) {
            erros.add("Informe uma capacidade válida (número inteiro).");
        }
        if (erros.isEmpty()) {
            erros.addAll(validator.validar(form));         // todas as mensagens de uma vez
        }
        if (!erros.isEmpty()) {
            abrir(req, resp, form, erros);                 // erro de validação: FORWARD
            return;
        }

        // TODO (L01, feature/service-layer): trocar o acesso direto ao DAO pelo LaboratorioService.
        try (Connection conn = ConnectionFactory.getConnection()) {
            LaboratorioDAO dao = new LaboratorioDAO(conn);
            if (form.getId() == null) {
                dao.inserir(form);
            } else if (!dao.atualizar(form)) {
                abrir(req, resp, form, List.of("Laboratório não encontrado."));
                return;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            abrir(req, resp, form, List.of("Já existe um laboratório com o código " + form.getCodigo() + "."));
            return;
        } catch (SQLException e) {
            throw new ServletException("Erro ao salvar o laboratório.", e);
        }
        redirecionar(req, resp, "/admin/laboratorios", "Laboratório " + form.getCodigo() + " salvo.");   // REDIRECT
    }

    private void alternarAtivo(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = lerLong(req.getParameter("id"));
        String mensagem;
        try (Connection conn = ConnectionFactory.getConnection()) {
            LaboratorioDAO dao = new LaboratorioDAO(conn);
            Laboratorio lab = id == null ? null : dao.buscarPorId(id).orElse(null);
            if (lab == null) {
                abrir(req, resp, novoFormulario(), List.of("Laboratório não encontrado."));
                return;
            }
            lab.setAtivo(!lab.isAtivo());
            dao.atualizar(lab);
            mensagem = "Laboratório " + lab.getCodigo() + (lab.isAtivo() ? " ativado." : " desativado.");
        } catch (SQLException e) {
            throw new ServletException("Erro ao alterar o laboratório.", e);
        }
        redirecionar(req, resp, "/admin/laboratorios", mensagem);
    }

    private Laboratorio novoFormulario() {
        Laboratorio l = new Laboratorio();
        l.setAtivo(true);
        return l;
    }

    private void abrir(HttpServletRequest req, HttpServletResponse resp, Laboratorio form, List<String> erros)
            throws ServletException, IOException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            req.setAttribute("laboratorios", new LaboratorioDAO(conn).listarTodos());
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar os laboratórios.", e);
        }
        req.setAttribute("form", form);
        if (erros == null) {
            encaminhar(req, resp, "admin/laboratorios.jsp");
        } else {
            encaminharComErros(req, resp, "admin/laboratorios.jsp", erros);
        }
    }
}
