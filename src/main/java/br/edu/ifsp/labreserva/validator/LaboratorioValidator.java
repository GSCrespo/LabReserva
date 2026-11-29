package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Laboratorio;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Valida o formato dos dados de um laboratório. Devolve todas as mensagens de uma vez. */
public class LaboratorioValidator {

    private static final Pattern CODIGO = Pattern.compile("[A-Za-z0-9]{2,20}");

    public List<String> validar(Laboratorio l) {
        List<String> erros = new ArrayList<>();
        if (l == null) {
            erros.add("Dados do laboratório não informados.");
            return erros;
        }

        String codigo = l.getCodigo() == null ? "" : l.getCodigo().trim();
        if (codigo.isEmpty()) {
            erros.add("Informe o código do laboratório (ex.: LAB01).");
        } else if (!CODIGO.matcher(codigo).matches()) {
            erros.add("O código deve ter de 2 a 20 letras ou números, sem espaços (ex.: LAB01).");
        }

        String nome = l.getNome() == null ? "" : l.getNome().trim();
        if (nome.isEmpty()) {
            erros.add("Informe o nome do laboratório.");
        } else if (nome.length() > 100) {
            erros.add("O nome deve ter no máximo 100 caracteres.");
        }

        if (l.getCapacidade() < 1) {
            erros.add("A capacidade deve ser de pelo menos 1 pessoa.");
        }

        if (l.getRecursos() != null && l.getRecursos().length() > 255) {
            erros.add("Os recursos devem ter no máximo 255 caracteres.");
        }
        return erros;
    }
}
