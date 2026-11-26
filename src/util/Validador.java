package util;

import excecao.DadosInvalidosException;

public final class Validador {

    private Validador() { }

    public static boolean textoPreenchido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return textoPreenchido(email) && email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    public static void exigirTexto(String valor, String campo) throws DadosInvalidosException {
        if (!textoPreenchido(valor)) {
            throw new DadosInvalidosException("O campo \"" + campo + "\" é obrigatório.");
        }
    }

    public static void exigirEmail(String email) throws DadosInvalidosException {
        if (!emailValido(email)) {
            throw new DadosInvalidosException("E-mail inválido.");
        }
    }

    public static void exigirSenha(String senha) throws DadosInvalidosException {
        if (senha == null || senha.length() < Constantes.TAMANHO_MINIMO_SENHA) {
            throw new DadosInvalidosException("A senha deve ter pelo menos "
                    + Constantes.TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }

    public static void exigirIdade(int idade) throws DadosInvalidosException {
        if (idade < 0 || idade > Constantes.IDADE_MAXIMA_ANIMAL) {
            throw new DadosInvalidosException("Idade inválida (use um valor entre 0 e "
                    + Constantes.IDADE_MAXIMA_ANIMAL + ").");
        }
    }
}
