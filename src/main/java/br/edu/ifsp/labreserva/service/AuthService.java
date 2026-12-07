package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Usuario;
import java.util.Optional;

/** Contrato de autenticação. Quem chama decide a mensagem (a mesma para e-mail inexistente e senha errada). */
public interface AuthService {

    /** Usuário autenticado, ou vazio se o e-mail não existe ou a senha não confere. */
    Optional<Usuario> autenticar(String email, String senha);
}
