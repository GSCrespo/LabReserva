package br.edu.ifsp.labreserva.web.api;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import br.edu.ifsp.labreserva.dto.ErroDTO;
import com.google.gson.Gson;

/** Escrita de respostas JSON (sem biblioteca externa). Erros seguem sempre o formato {"erro": "..."}. */
public final class RespostaJson {

    private RespostaJson() { }

    public static void escrever(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(json);
    }

    public static void erro(HttpServletResponse resp, int status,
            String mensagem) throws IOException {

    		ErroDTO dto = new ErroDTO(mensagem == null ? "" : mensagem);

    		Gson gson = new Gson();

			escrever(resp, status, gson.toJson(dto));
	}

    public static String escapar(String texto) {
        if (texto == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
            }
        }
        return sb.toString();
    }
}
