package br.edu.ifsp.labreserva.dto;

public class AgendaPublicaDTO {

    private String data;
    private String horaInicio;
    private String horaFim;

    public AgendaPublicaDTO(String data,
            String horaInicio, String horaFim) {

        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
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
}