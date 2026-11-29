package br.edu.ifsp.labreserva.web;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;

/**
 * Único dado do usuário guardado na sessão: id, nome e perfil (nunca a senha).
 * Contrato entre o login (feature/sessao), as páginas e a API.
 */
public class UsuarioSessao implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String ATRIBUTO = "usuarioLogado";

    private final long id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioSessao(long id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }
    public boolean isAdmin() { return perfil == Perfil.ADMIN; }
    public boolean isProfessorOuAdmin() { return perfil == Perfil.PROFESSOR || perfil == Perfil.ADMIN; }

    /** Usuário logado na requisição atual, ou null. Não cria sessão. */
    public static UsuarioSessao de(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao == null ? null : (UsuarioSessao) sessao.getAttribute(ATRIBUTO);
    }

    /** Monta o Usuario (sem senha) que as operações de serviço recebem como parâmetro. */
    public Usuario paraUsuario() {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        u.setPerfil(perfil);
        return u;
    }
}
