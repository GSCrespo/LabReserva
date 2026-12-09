package br.edu.ifsp.labreserva.dto;

public class LaboratorioDTO {

    private Long id;
    private String codigo;
    private String nome;
    private int capacidade;
    private String recursos;
    private boolean ativo;

    public LaboratorioDTO(Long id, String codigo, String nome,
                          int capacidade, String recursos, boolean ativo) {
        this.id = id;
        this.codigo = codigo;
        this.nome = nome;
        this.capacidade = capacidade;
        this.recursos = recursos;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public String getRecursos() {
        return recursos;
    }

    public boolean isAtivo() {
        return ativo;
    }
}