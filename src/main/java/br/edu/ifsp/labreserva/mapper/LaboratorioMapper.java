package br.edu.ifsp.labreserva.mapper;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;

public class LaboratorioMapper {

    public static LaboratorioDTO paraDTO(Laboratorio laboratorio) {

        return new LaboratorioDTO(
                laboratorio.getId(),
                laboratorio.getCodigo(),
                laboratorio.getNome(),
                laboratorio.getCapacidade(),
                laboratorio.getRecursos(),
                laboratorio.isAtivo()
        );
    }

    public static Laboratorio paraEntidade(LaboratorioEntradaDTO dto) {

        Laboratorio laboratorio = new Laboratorio();

        laboratorio.setCodigo(dto.getCodigo());
        laboratorio.setNome(dto.getNome());
        laboratorio.setCapacidade(dto.getCapacidade());
        laboratorio.setRecursos(dto.getRecursos());
        laboratorio.setAtivo(dto.getAtivo());

        return laboratorio;
    }
}