package br.edu.ifsp.labreserva.cli;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.ErroNegocioException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.NaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraNegocioException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Importador de reservas do semestre (L05). Roda FORA do Tomcat, com main.
 * Autentica um administrador e cria cada linha do CSV pela MESMA operação de serviço da web
 * (ReservaService.reservar / reservarRecorrente). Informa o resultado de cada linha e continua após erros.
 *
 * CSV (separador ponto e vírgula, uma reserva por linha, em nome do administrador):
 *   laboratorio;data;inicio;fim;participantes;semanas;finalidade
 *   LAB01;2026-12-14;08:00;10:00;28;4;Aula de Banco de Dados
 * data: aaaa-mm-dd ou dd/mm/aaaa. semanas: vazio ou 1 = avulsa; de 2 a 8 = recorrente.
 * Linhas vazias e linhas começadas por # são ignoradas.
 *
 * Uso: ImportadorReservas arquivo.csv --email admin@x.com --senha S [--db-url U] [--db-user U] [--db-senha S]
 * (também aceita LABRESERVA_ADMIN_EMAIL, LABRESERVA_ADMIN_SENHA, LABRESERVA_DB_URL, LABRESERVA_DB_USER
 * e LABRESERVA_DB_PASSWORD). Código de saída: 0 tudo certo; 1 alguma linha falhou; 2 erro de uso ou de login.
 */
public final class ImportadorReservas {

    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/labreserva"
            + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Sao_Paulo";
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);   // 31/02 é erro, não vira 28/02
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("H:mm");

    private ImportadorReservas() { }

    public static void main(String[] args) {
        System.exit(executar(args, System.out));
    }

    /** Separado do main para poder ser chamado em testes. Devolve o código de saída. */
    public static int executar(String[] args, PrintStream saida) {
        Map<String, String> opcoes = new HashMap<>();
        String arquivo = null;
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("--")) {
                if (i + 1 >= args.length) {
                    return uso(saida, "Falta o valor de " + args[i] + ".");
                }
                opcoes.put(args[i], args[++i]);
            } else if (arquivo == null) {
                arquivo = args[i];
            } else {
                return uso(saida, "Argumento inesperado: " + args[i]);
            }
        }
        String email = opcao(opcoes, "--email", "LABRESERVA_ADMIN_EMAIL", null);
        String senha = opcao(opcoes, "--senha", "LABRESERVA_ADMIN_SENHA", null);
        if (arquivo == null || email == null || senha == null) {
            return uso(saida, "Informe o arquivo CSV e as credenciais do administrador.");
        }

        List<String> linhas;
        try {
            linhas = Files.readAllLines(Path.of(arquivo), StandardCharsets.UTF_8);
        } catch (IOException e) {
            saida.println("Não foi possível ler o arquivo " + arquivo + ": " + e.getMessage());
            return 2;
        }

        // Fora do Tomcat não existe JNDI: o importador cria o seu DataSource e o registra na ConnectionFactory.
        ConnectionFactory.configurar(new DataSourceSimples(
                opcao(opcoes, "--db-url", "LABRESERVA_DB_URL", URL_PADRAO),
                opcao(opcoes, "--db-user", "LABRESERVA_DB_USER", "root"),
                opcao(opcoes, "--db-senha", "LABRESERVA_DB_PASSWORD", "")));

        Usuario admin;
        try {
            AuthService auth = new AuthServiceImpl();
            Optional<Usuario> autenticado = auth.autenticar(email, senha);
            if (autenticado.isEmpty() || autenticado.get().getPerfil() != Perfil.ADMIN) {
                saida.println("Credenciais inválidas ou o usuário não é administrador.");
                return 2;
            }
            admin = autenticado.get();
        } catch (AplicacaoException e) {
            saida.println("Não foi possível acessar o banco de dados: " + causa(e));
            return 2;
        }
        saida.println("Importando " + arquivo + " como " + admin.getNome() + " (" + admin.getEmail() + ")");

        ReservaService reservas = new ReservaServiceImpl();
        LaboratorioService laboratorios = new LaboratorioServiceImpl();
        int ok = 0, falhas = 0;
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            int numero = i + 1;
            if (linha.isEmpty() || linha.startsWith("#") || (i == 0 && cabecalho(linha))) {
                continue;
            }
            try {
                saida.println("Linha " + numero + ": OK - " + importar(admin, linha, reservas, laboratorios));
                ok++;
            } catch (ErroNegocioException e) {
                saida.println("Linha " + numero + ": ERRO " + rotulo(e) + " - " + String.join(" ", e.getMensagens()));
                falhas++;
            } catch (LinhaInvalidaException e) {
                saida.println("Linha " + numero + ": ERRO de formato - " + e.getMessage());
                falhas++;
            } catch (AplicacaoException e) {
                saida.println("Linha " + numero + ": ERRO de banco de dados - " + causa(e));
                falhas++;
            }
        }
        saida.println("Resumo: " + ok + " linha(s) importada(s), " + falhas + " com erro.");
        return falhas == 0 ? 0 : 1;
    }

    private static String importar(Usuario admin, String linha, ReservaService reservas,
            LaboratorioService laboratorios) {
        String[] campos = linha.split(";", 7);        // a finalidade (última) pode conter ponto e vírgula
        if (campos.length < 7) {
            throw new LinhaInvalidaException("esperados 7 campos (laboratorio;data;inicio;fim;participantes;"
                    + "semanas;finalidade), encontrados " + campos.length);
        }
        Laboratorio lab = laboratorios.buscarPorCodigo(admin, campos[0]);

        Reserva pedido = new Reserva();
        pedido.setLaboratorioId(lab.getId());
        pedido.setData(lerData(campos[1]));
        pedido.setHoraInicio(lerHora(campos[2], "início"));
        pedido.setHoraFim(lerHora(campos[3], "fim"));
        pedido.setParticipantes(lerInteiro(campos[4], "participantes", 0));
        int semanas = lerInteiro(campos[5], "semanas", 1);
        pedido.setFinalidade(campos[6]);

        if (semanas > 1) {
            List<Reserva> criadas = reservas.reservarRecorrente(admin, pedido, semanas);
            return criadas.size() + " reservas criadas (" + lab.getCodigo() + ", a partir de " + pedido.getData() + ")";
        }
        Reserva criada = reservas.reservar(admin, pedido);
        return "reserva " + criada.getId() + " criada (" + lab.getCodigo() + ", " + pedido.getData() + ", "
                + criada.getStatus() + ")";
    }

    private static LocalDate lerData(String texto) {
        String t = texto.trim();
        try {
            return t.contains("/") ? LocalDate.parse(t, DATA_BR) : LocalDate.parse(t);
        } catch (RuntimeException e) {
            throw new LinhaInvalidaException("data inválida: '" + t + "' (use aaaa-mm-dd ou dd/mm/aaaa)");
        }
    }

    private static LocalTime lerHora(String texto, String nome) {
        String t = texto.trim();
        try {
            return t.contains(":") ? LocalTime.parse(t, HORA) : LocalTime.of(Integer.parseInt(t), 0);
        } catch (RuntimeException e) {
            throw new LinhaInvalidaException("horário de " + nome + " inválido: '" + t + "' (use hh:mm)");
        }
    }

    private static int lerInteiro(String texto, String nome, int padraoSeVazio) {
        String t = texto.trim();
        if (t.isEmpty()) {
            return padraoSeVazio;
        }
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new LinhaInvalidaException(nome + " inválido: '" + t + "'");
        }
    }

    private static boolean cabecalho(String linha) {
        return linha.toLowerCase().startsWith("laboratorio");
    }

    private static String rotulo(ErroNegocioException e) {
        if (e instanceof ConflitoHorarioException) return "409 (conflito de horário)";
        if (e instanceof RegraNegocioException) return "422 (regra violada)";
        if (e instanceof NaoEncontradoException) return "404 (não encontrado)";
        if (e instanceof AcessoNegadoException) return "403 (acesso negado)";
        return "400 (dados inválidos)";
    }

    private static String causa(Throwable e) {
        return e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
    }

    private static String opcao(Map<String, String> opcoes, String nome, String variavel, String padrao) {
        String valor = opcoes.get(nome);
        if (valor == null || valor.isEmpty()) valor = System.getenv(variavel);
        return (valor == null || valor.isEmpty()) ? padrao : valor;
    }

    private static int uso(PrintStream saida, String motivo) {
        saida.println(motivo);
        saida.println("Uso: ImportadorReservas <arquivo.csv> --email <admin> --senha <senha>"
                + " [--db-url <url>] [--db-user <usuario>] [--db-senha <senha>]");
        return 2;
    }

    /** Linha do CSV que não pôde ser convertida em reserva. */
    private static final class LinhaInvalidaException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        LinhaInvalidaException(String mensagem) { super(mensagem); }
    }
}
