package br.edu.ifsp.labreserva.mapper;

import br.edu.ifsp.labreserva.dto.UsuarioDTO;
import br.edu.ifsp.labreserva.dto.UsuarioSessaoDTO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.web.UsuarioSessao;

public class UsuarioMapper {

    public static UsuarioSessaoDTO paraDTO(UsuarioSessao usuario) {

        return new UsuarioSessaoDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getPerfil()
        );
    }

    public static UsuarioDTO paraDTO(Usuario usuario) {

        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil()
        );
    }
}