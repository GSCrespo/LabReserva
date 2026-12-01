package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import jakarta.servlet.http.HttpSession;

/** O que um Comando enxerga da requisição: parâmetros do caminho, corpo, usuário e resposta. */
public class ContextoApi {

    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final Map<String, String> parametrosCaminho;

    public ContextoApi(HttpServletRequest req, HttpServletResponse resp, Map<String, String> parametrosCaminho) {
        this.req = req;
        this.resp = resp;
        this.parametrosCaminho = parametrosCaminho;
    }

    public String parametro(String nome) { return req.getParameter(nome); }

    /** Parâmetro do caminho convertido para número (ex.: {id}); texto inválido vira 400. */
    public long idCaminho(String nome) {
        try {
            return Long.parseLong(parametrosCaminho.get(nome));
        } catch (NumberFormatException e) {
            throw new ErroApiException(400, "Identificador inválido: " + parametrosCaminho.get(nome));
        }
    }

    public String lerCorpo() throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader leitor = req.getReader()) {
            String linha;
            while ((linha = leitor.readLine()) != null) sb.append(linha).append('\n');
        }
        return sb.toString();
    }

    /** Usuário da sessão; sem ele, 401. (O FiltroAutenticacao, F02, já barra antes de chegar aqui.) */
    public UsuarioSessao exigirUsuario() {
        UsuarioSessao usuario = UsuarioSessao.de(req);
        if (usuario == null) throw new ErroApiException(401, "Autenticação necessária.");
        return usuario;
    }

    public void responder(int status, String json) throws IOException {
        RespostaJson.escrever(resp, status, json);
    }

    public void semConteudo() {
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
    
    /** Encerra a sessão atual do usuário, caso exista. */
    public void encerrarSessao() {
    	
    	/** Busca a sessão sem criar uma nova. */
        HttpSession sessao = req.getSession(false);

        if (sessao != null) {
            sessao.invalidate();
        }
    }
    
    /** Cria a sessão do usuário autenticado. */
    public void iniciarSessao(UsuarioSessao usuario) {

        HttpSession sessao = req.getSession(true);

        req.changeSessionId();

        sessao.setAttribute(UsuarioSessao.ATRIBUTO, usuario);
    }
}
