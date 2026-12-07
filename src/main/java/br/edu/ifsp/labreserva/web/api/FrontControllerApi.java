package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.NaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraNegocioException;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * Front Controller da API: ponto único de entrada de /api/*. Resolve a rota, executa o Comando
 * e converte qualquer falha em JSON {"erro": "..."}. Adicionar um endpoint = registrar um Comando
 * em RotasApi; este roteamento não muda.
 */
@WebServlet(name = "FrontControllerApi", urlPatterns = "/api/*")
public class FrontControllerApi extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private transient Roteador roteador;

    @Override
    public void init() {
        roteador = new Roteador();
        RotasApi.registrar(roteador);
    }

    /** Sobrescreve service (e não doGet/doPost) para tratar também o PATCH. */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Provisório: o FiltroEncoding (F01) passa a fazer isso para toda a aplicação.
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String caminho = req.getPathInfo();
        try {
            Optional<Roteador.Resolucao> rota = roteador.resolver(req.getMethod(), caminho);
            if (rota.isEmpty()) {
                if (roteador.caminhoConhecido(caminho)) {
                    RespostaJson.erro(resp, 405, "Método não permitido para este endpoint.");
                } else {
                    RespostaJson.erro(resp, 404, "Endpoint não encontrado.");
                }
                return;
            }
            rota.get().comando().executar(new ContextoApi(req, resp, rota.get().parametros()));
        } catch (ErroApiException e) {
            RespostaJson.erro(resp, e.getStatus(), e.getMessage());
        } catch (DadosInvalidosException e) {
                RespostaJson.erro(resp, 400, e.getMessage());    
        } catch (ConflitoHorarioException e) {
            RespostaJson.erro(resp, 409, e.getMessage());
        } catch (RegraNegocioException e) {
            RespostaJson.erro(resp, 422, e.getMessage());
        } catch (NaoEncontradoException e) {
            RespostaJson.erro(resp, 404, e.getMessage());
        } catch (AcessoNegadoException e) {
            RespostaJson.erro(resp, 403, e.getMessage());
        } catch (AplicacaoException e) {
            log("Falha na API", e);
            RespostaJson.erro(resp, 500, "Erro interno do servidor.");
        } catch (RuntimeException e) {
            log("Erro inesperado na API", e);
            RespostaJson.erro(resp, 500, "Erro interno do servidor.");
        }
    }
}
