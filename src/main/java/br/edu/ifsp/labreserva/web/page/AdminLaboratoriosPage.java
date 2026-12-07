package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.ErroNegocioException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Controller de /admin/laboratorios: cadastro, edição e ativação (PRG).
 * Validação, perfil ADMIN e código repetido são decididos pelo LaboratorioService (L02).
 */
@WebServlet("/admin/laboratorios")
public class AdminLaboratoriosPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final LaboratorioService laboratorioService = new LaboratorioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

        Laboratorio form = novoFormulario();
        List<String> erros = null;
        Long editar = lerLong(req.getParameter("editar"));
        if (editar != null) {
            try {
                form = laboratorioService.buscarPorId(usuario, editar);
            } catch (ErroNegocioException e) {
                erros = e.getMensagens();
            }
        }
        abrir(req, resp, usuario, form, erros);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao logado = usuarioOuLogin(req, resp);
        if (logado == null) return;
        Usuario usuario = logado.paraUsuario();

        if ("alternar".equals(req.getParameter("acao"))) {
            alternarAtivo(req, resp, usuario);
        } else {
            salvar(req, resp, usuario);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        List<String> erros = new ArrayList<>();
        Laboratorio form = new Laboratorio();
        form.setId(lerLong(req.getParameter("id")));
        form.setCodigo(req.getParameter("codigo"));
        form.setNome(req.getParameter("nome"));
        form.setRecursos(req.getParameter("recursos"));
        form.setAtivo("on".equals(req.getParameter("ativo")));
        try {
            form.setCapacidade(Integer.parseInt(req.getParameter("capacidade").trim()));
        } catch (RuntimeException e) {
            erros.add("Informe uma capacidade válida (número inteiro).");
        }
        if (!erros.isEmpty()) {
            abrir(req, resp, usuario, form, erros);                // texto que não virou número: FORWARD
            return;
        }

        try {
            Laboratorio salvo = form.getId() == null
                    ? laboratorioService.cadastrar(usuario, form)
                    : laboratorioService.atualizar(usuario, form);
            redirecionar(req, resp, "/admin/laboratorios", "Laboratório " + salvo.getCodigo() + " salvo.");  // REDIRECT
        } catch (ErroNegocioException e) {
            abrir(req, resp, usuario, form, e.getMensagens());     // validação, código repetido, 404: FORWARD
        }
    }

    private void alternarAtivo(HttpServletRequest req, HttpServletResponse resp, Usuario usuario)
            throws ServletException, IOException {
        Long id = lerLong(req.getParameter("id"));
        if (id == null) {
            abrir(req, resp, usuario, novoFormulario(), List.of("Laboratório inválido."));
            return;
        }
        try {
            Laboratorio lab = laboratorioService.alternarAtivo(usuario, id);
            redirecionar(req, resp, "/admin/laboratorios",
                    "Laboratório " + lab.getCodigo() + (lab.isAtivo() ? " ativado." : " desativado."));
        } catch (ErroNegocioException e) {
            abrir(req, resp, usuario, novoFormulario(), e.getMensagens());
        }
    }

    private Laboratorio novoFormulario() {
        Laboratorio l = new Laboratorio();
        l.setAtivo(true);
        return l;
    }

    private void abrir(HttpServletRequest req, HttpServletResponse resp, Usuario usuario, Laboratorio form,
            List<String> erros) throws ServletException, IOException {
        req.setAttribute("laboratorios", laboratorioService.listarTodos(usuario));
        req.setAttribute("form", form);
        if (erros == null) {
            encaminhar(req, resp, "admin/laboratorios.jsp");
        } else {
            encaminharComErros(req, resp, "admin/laboratorios.jsp", erros);
        }
    }
}
