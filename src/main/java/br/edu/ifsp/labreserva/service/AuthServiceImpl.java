package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Usuario;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Login por e-mail e senha. Hash no formato pbkdf2$iteracoes$salt(base64)$hash(base64). */
public class AuthServiceImpl implements AuthService {

    @Override
    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null) {
            return Optional.empty();
        }
        return ExecutorBanco.semTransacao(conn -> {
            Optional<Usuario> resultado = new UsuarioDAO(conn).buscarPorEmail(email.trim());
            if (resultado.isPresent() && verificarSenha(senha, resultado.get().getSenhaHash())) {
                return resultado;
            }
            return Optional.<Usuario>empty();
        });
    }

    private boolean verificarSenha(String senha, String senhaHash) {
        if (senhaHash == null) {
            return false;
        }
        String[] partes = senhaHash.split("\\$");
        if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
            return false;
        }
        try {
            int iteracoes = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashOriginal = Base64.getDecoder().decode(partes[3]);

            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, hashOriginal.length * 8);
            try {
                byte[] hashDigitado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(hashOriginal, hashDigitado);
            } finally {
                spec.clearPassword();
            }
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }
}
