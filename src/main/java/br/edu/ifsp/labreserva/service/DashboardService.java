package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.model.Usuario;

/** Contrato do dashboard. A implementação (consultas agregadas com GROUP BY) entra na D02. */
public interface DashboardService {

    /** Admin: monta o dashboard num único DTO agregado. */
    DashboardDTO montar(Usuario usuario);
}
