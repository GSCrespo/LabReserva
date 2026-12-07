package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.Perfil;

public class UsuarioSessaoDTO {

    private Long id;
    private String nome;
    private Perfil perfil;

    public UsuarioSessaoDTO(Long id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }
}