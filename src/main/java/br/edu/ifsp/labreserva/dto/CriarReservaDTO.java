package br.edu.ifsp.labreserva.dto;

public class CriarReservaDTO {

    private Long laboratorioId;
    private String data;
    private String horaInicio;
    private String horaFim;
    private Integer participantes;
    private String finalidade;
    private Integer semanas;

    public Long getLaboratorioId() {
        return laboratorioId;
    }

    public String getData() {
        return data;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public String getHoraFim() {
        return horaFim;
    }

    public Integer getParticipantes() {
        return participantes;
    }

    public String getFinalidade() {
        return finalidade;
    }
    
    public Integer getSemanas() {
        return semanas;
    }
}