package br.edu.ifsp.labreserva.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

public class FiltroEncoding implements Filter {

    @Override
    public void doFilter(ServletRequest req,
                         ServletResponse resp,
                         FilterChain chain)
            throws IOException, ServletException {

        // Define a codificação da requisição, e depois a codificação da resposta.
        req.setCharacterEncoding("UTF-8");

        resp.setCharacterEncoding("UTF-8");

        chain.doFilter(req, resp);
    }
}