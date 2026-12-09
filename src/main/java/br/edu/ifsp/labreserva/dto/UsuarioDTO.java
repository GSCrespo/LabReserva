package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.Perfil;

public class UsuarioDTO {

    private Long id;
    private String nome;
    private String email;
    private Perfil perfil;

    public UsuarioDTO(Long id, String nome, String email, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public Perfil getPerfil() {
        return perfil;
    }
}