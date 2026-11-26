package ui;

import excecao.AbrigoException;
import excecao.DadosInvalidosException;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import util.Constantes;


public final class Entrada {
    private static final String TITULO = Constantes.NOME_ABRIGO;
    private static final String QUALQUER = "(qualquer)";

    private Entrada() { }

    //  executar uma tela tratando as exceções
    public static void executar(Acao acao) {
        try {
            acao.executar();
        } catch (CancelamentoException e) {
            mostrar("Operação cancelada.");
        } catch (AbrigoException e) {
            mostrarErro(e.getMessage());
        }
    }

    //  saída
    public static void mostrar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new Dimension(720, 360));
        JOptionPane.showMessageDialog(null, rolagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarLista(String titulo, List<?> itens, String mensagemVazia) {
        if (itens.isEmpty()) {
            mostrar(mensagemVazia);
            return;
        }
        StringBuilder texto = new StringBuilder();
        for (Object item : itens) {
            texto.append(item).append("\n");
        }
        mostrarTexto(titulo, texto.toString());
    }

    public static boolean confirmar(String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(null, pergunta, TITULO, JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    //  entrada de texto

    public static String lerTexto(String mensagem) {
        String texto = JOptionPane.showInputDialog(null, mensagem, TITULO, JOptionPane.QUESTION_MESSAGE);
        if (texto == null) {
            throw new CancelamentoException();
        }
        return texto.trim();
    }

    public static String lerTextoObrigatorio(String mensagem) {
        String texto = lerTexto(mensagem);
        while (texto.isEmpty()) {
            mostrarErro("Este campo é obrigatório.");
            texto = lerTexto(mensagem);
        }
        return texto;
    }


    public static String lerTextoObrigatorio(String mensagem, String valorInicial) {
        while (true) {
            Object resposta = JOptionPane.showInputDialog(null, mensagem, TITULO,
                    JOptionPane.QUESTION_MESSAGE, null, null, valorInicial);
            if (resposta == null) {
                throw new CancelamentoException();
            }
            String texto = resposta.toString().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            mostrarErro("Este campo é obrigatório.");
        }
    }

    public static String lerSenha(String mensagem) {
        JPasswordField campo = new JPasswordField();
        int resposta = JOptionPane.showConfirmDialog(null, new Object[] {mensagem, campo}, TITULO,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) {
            throw new CancelamentoException();
        }
        return new String(campo.getPassword());
    }

    //  números e datas
    public static int lerInt(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarErro("Digite um número inteiro válido!");
            }
        }
    }

    public static double lerDouble(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem).replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                mostrarErro("Digite um número válido (ex.: 150.50)!");
            }
        }
    }

    public static LocalDate lerData(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem + " (dd/MM/aaaa)");
            try {
                return LocalDate.parse(texto, Constantes.FORMATO_DATA);
            } catch (DateTimeParseException e) {
                mostrarErro("Data inválida! Use o formato dd/MM/aaaa.");
            }
        }
    }


    public static LocalDate lerDataOpcional(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem + " (dd/MM/aaaa, vazio = sem data)");
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto, Constantes.FORMATO_DATA);
            } catch (DateTimeParseException e) {
                mostrarErro("Data inválida! Use o formato dd/MM/aaaa.");
            }
        }
    }

    //  escolhas
    public static <T> T lerOpcao(String mensagem, T[] opcoes) {
        Object escolhida = JOptionPane.showInputDialog(null, mensagem, TITULO,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolhida == null) {
            throw new CancelamentoException();
        }
        @SuppressWarnings("unchecked")
        T resultado = (T) escolhida;
        return resultado;
    }

    public static <T> T lerOpcaoOuNenhum(String mensagem, T[] opcoes) {
        Object[] valores = new Object[opcoes.length + 1];
        valores[0] = QUALQUER;
        for (int i = 0; i < opcoes.length; i++) {
            valores[i + 1] = opcoes[i];
        }
        Object escolhida = JOptionPane.showInputDialog(null, mensagem, TITULO,
                JOptionPane.QUESTION_MESSAGE, null, valores, valores[0]);
        if (escolhida == null) {
            throw new CancelamentoException();
        }
        if (QUALQUER.equals(escolhida)) {
            return null;
        }
        @SuppressWarnings("unchecked")
        T resultado = (T) escolhida;
        return resultado;
    }

    public static <T> T lerItem(String mensagem, List<T> itens, Function<T, String> rotulo)
            throws DadosInvalidosException {
        if (itens.isEmpty()) {
            throw new DadosInvalidosException("Não há nenhum item disponível para escolher.");
        }
        String[] rotulos = new String[itens.size()];
        for (int i = 0; i < itens.size(); i++) {
            rotulos[i] = rotulo.apply(itens.get(i));
        }
        Object escolhido = JOptionPane.showInputDialog(null, mensagem, TITULO,
                JOptionPane.QUESTION_MESSAGE, null, rotulos, rotulos[0]);
        if (escolhido == null) {
            throw new CancelamentoException();
        }
        return itens.get(Arrays.asList(rotulos).indexOf(escolhido));
    }

    public static <T> T lerItem(String mensagem, List<T> itens) throws DadosInvalidosException {
        return lerItem(mensagem, itens, item -> String.valueOf(item).replaceAll("\\s+", " "));
    }

    public static int menu(String titulo, String mensagem, String[] opcoes) {
        Object escolhida = JOptionPane.showInputDialog(null, mensagem, titulo,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolhida == null) {
            return -1;
        }
        return Arrays.asList(opcoes).indexOf(escolhida);
    }
}
