package br.edu.ifsp.labreserva.dto;

public class LaboratorioEntradaDTO {

    private String codigo;
    private String nome;
    private Integer capacidade;
    private String recursos;
    private Boolean ativo;

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public String getRecursos() {
        return recursos;
    }

    public Boolean getAtivo() {
        return ativo;
    }
}