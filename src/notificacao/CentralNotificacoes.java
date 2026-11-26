package notificacao;

import java.util.ArrayList;
import java.util.List;

public class CentralNotificacoes {
    private final List<Notificacao> notificacoes = new ArrayList<>();

    public void publicar(TipoNotificacao tipo, String mensagem) {
        notificacoes.add(new Notificacao(tipo, mensagem));
    }

    public List<Notificacao> listar() {
        List<Notificacao> recentesPrimeiro = new ArrayList<>();
        for (int i = notificacoes.size() - 1; i >= 0; i--) {
            recentesPrimeiro.add(notificacoes.get(i));
        }
        return recentesPrimeiro;
    }

    public int quantidade() {
        return notificacoes.size();
    }
}
