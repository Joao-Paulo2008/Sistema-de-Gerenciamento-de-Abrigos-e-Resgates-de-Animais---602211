package notificacao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notificacao {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final TipoNotificacao tipo;
    private final String mensagem;
    private final LocalDateTime dataHora;

    public Notificacao(TipoNotificacao tipo, String mensagem) {
        this.tipo = tipo;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now();
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }
    public String getMensagem() {
        return mensagem;
    }
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    @Override
    public String toString() {
        return "[" + dataHora.format(FORMATO) + "] (" + tipo + ") " + mensagem;
    }
}
