package br.edu.ifsp.labreserva.dto;

public class ReservaDTO {

    private Long id;
    private long laboratorioId;
    private long usuarioId;
    private String data;
    private String horaInicio;
    private String horaFim;
    private int participantes;
    private String finalidade;
    private String status;
    private String criadaEm;
    private String grupoRecorrencia;

    public ReservaDTO(Long id, long laboratorioId, long usuarioId,
                      String data, String horaInicio, String horaFim,
                      int participantes, String finalidade, String status,
                      String criadaEm, String grupoRecorrencia) {

        this.id = id;
        this.laboratorioId = laboratorioId;
        this.usuarioId = usuarioId;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.participantes = participantes;
        this.finalidade = finalidade;
        this.status = status;
        this.criadaEm = criadaEm;
        this.grupoRecorrencia = grupoRecorrencia;
    }
}