package br.edu.ifsp.labreserva.web.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tabela de rotas: associa (método, modelo de caminho) a um Comando. Ex.: PATCH /reservas/{id}/aprovar. */
public class Roteador {

    public record Resolucao(Comando comando, Map<String, String> parametros) { }

    private record Rota(String metodo, Pattern padrao, List<String> nomes, Comando comando) { }

    private static final Pattern VARIAVEL = Pattern.compile("\\{([a-zA-Z]+)}");

    private final List<Rota> rotas = new ArrayList<>();

    public void registrar(String metodo, String modelo, Comando comando) {
        List<String> nomes = new ArrayList<>();
        StringBuilder regex = new StringBuilder();
        Matcher m = VARIAVEL.matcher(modelo);
        int fim = 0;
        while (m.find()) {
            regex.append(Pattern.quote(modelo.substring(fim, m.start()))).append("([^/]+)");
            nomes.add(m.group(1));
            fim = m.end();
        }
        regex.append(Pattern.quote(modelo.substring(fim)));
        rotas.add(new Rota(metodo, Pattern.compile(regex.toString()), nomes, comando));
    }

    public Optional<Resolucao> resolver(String metodo, String caminho) {
        String limpo = normalizar(caminho);
        for (Rota rota : rotas) {
            Matcher m = rota.padrao().matcher(limpo);
            if (rota.metodo().equals(metodo) && m.matches()) {
                Map<String, String> parametros = new HashMap<>();
                for (int i = 0; i < rota.nomes().size(); i++) parametros.put(rota.nomes().get(i), m.group(i + 1));
                return Optional.of(new Resolucao(rota.comando(), parametros));
            }
        }
        return Optional.empty();
    }

    /** O caminho existe, mas com outro método? (resposta 405 em vez de 404) */
    public boolean caminhoConhecido(String caminho) {
        String limpo = normalizar(caminho);
        for (Rota rota : rotas) if (rota.padrao().matcher(limpo).matches()) return true;
        return false;
    }

    private String normalizar(String caminho) {
        String c = caminho == null || caminho.isEmpty() ? "/" : caminho;
        return c.length() > 1 && c.endsWith("/") ? c.substring(0, c.length() - 1) : c;
    }
}
