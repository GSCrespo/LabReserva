package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;

/**
 * Verificações do usuário autenticado que TODA operação de serviço recebe como parâmetro (L03).
 * Os serviços não conhecem sessão nem servlet: quem chama (página, API, importador) entrega o Usuario.
 */
final class Autorizacao {

    private Autorizacao() { }

    static void exigirUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() == null || usuario.getPerfil() == null) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
    }

    static void exigirAdmin(Usuario usuario, String acao) {
        exigirUsuario(usuario);
        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Apenas o administrador pode " + acao + ".");
        }
    }

    static void exigirProfessorOuAdmin(Usuario usuario, String acao) {
        exigirUsuario(usuario);
        if (usuario.getPerfil() == Perfil.ALUNO) {
            throw new AcessoNegadoException("Apenas professor ou administrador pode " + acao + ".");
        }
    }
}
