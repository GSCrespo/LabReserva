package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.web.UsuarioSessao;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FiltroAuditoria implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Registra o inicio da requisicao.
        long inicio = System.nanoTime();

        String dataHora = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        // Identifica o usuario sem criar uma sessao.
        UsuarioSessao usuario = UsuarioSessao.de(req);

        String nome = usuario != null
                ? usuario.getNome()
                : "Anonimo";

        int status = 500;

        try {
         
            chain.doFilter(request, response);

            status = resp.getStatus();

        } finally {

            // Calcula em milissegundos.
            long duracao = (System.nanoTime() - inicio) / 1_000_000;

            System.out.println(
                    "[AUDITORIA] " + dataHora
                    + " | Usuario: " + nome
                    + " | Metodo: " + req.getMethod()
                    + " | URI: " + req.getRequestURI()
                    + " | Status: " + status
                    + " | Duracao: " + duracao + " ms"
            );
        }
    }
}