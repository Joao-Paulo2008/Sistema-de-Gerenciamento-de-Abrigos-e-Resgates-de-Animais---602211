package util;

import java.time.format.DateTimeFormatter;

public final class Constantes {
    public static final String NOME_ABRIGO = "Abrigo de Animais";
    public static final int DIAS_ALERTA_VACINA = 7;
    public static final int DIAS_ALERTA_EVENTO = 7;
    public static final int TAMANHO_MINIMO_SENHA = 4;
    public static final int IDADE_MAXIMA_ANIMAL = 40;
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Constantes() { }
}
