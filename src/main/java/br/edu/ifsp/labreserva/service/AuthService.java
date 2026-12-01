package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Usuario;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Base64;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {

    public Optional<Usuario> autenticar(String email, String senha)
            throws SQLException {

        try (Connection conn = ConnectionFactory.getConnection()) {

            UsuarioDAO dao = new UsuarioDAO(conn);

            Optional<Usuario> resultado = dao.buscarPorEmail(email);

            if (resultado.isEmpty()) {
                return Optional.empty();
            }

            Usuario usuario = resultado.get();

            if (verificarSenha(senha, usuario.getSenhaHash())) {
                return Optional.of(usuario);
            }

            return Optional.empty();
        }
    }

    private boolean verificarSenha(String senha, String senhaHash) {

        String[] partes = senhaHash.split("\\$");

        if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
            return false;
        }

        try {
            int iteracoes = Integer.parseInt(partes[1]);

            byte[] salt = Base64.getDecoder().decode(partes[2]);

            byte[] hashOriginal = Base64.getDecoder().decode(partes[3]);

            PBEKeySpec spec = new PBEKeySpec(
                    senha.toCharArray(),
                    salt,
                    iteracoes,
                    hashOriginal.length * 8
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] hashDigitado = factory.generateSecret(spec).getEncoded();

                return MessageDigest.isEqual(hashOriginal, hashDigitado);
            } finally {
                spec.clearPassword();
            }

        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }
}