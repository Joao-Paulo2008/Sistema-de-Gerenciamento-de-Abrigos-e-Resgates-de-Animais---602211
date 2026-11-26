package ui;

import modelo.usuario.Voluntario;

public class MenuVoluntario {
    private final Contexto ctx;
    private final Voluntario voluntario;

    public MenuVoluntario(Contexto ctx, Voluntario voluntario) {
        this.ctx = ctx;
        this.voluntario = voluntario;
    }

    public void exibir() {
        int escolha;
        do {
            escolha = voluntario.exibirMenu();
            switch (escolha) {
                case 0:
                    Entrada.executar(() -> TelasComuns.verAnimaisDisponiveis(ctx));
                    break;
                case 1:
                    Entrada.executar(() -> TelasComuns.solicitarAdocao(ctx));
                    break;
                case 2:
                    Entrada.executar(() -> TelasComuns.candidatarAtividade(ctx, voluntario));
                    break;
                case 3:
                    Entrada.executar(() -> TelasComuns.verMeusAnimais(voluntario));
                    break;
                case 4:
                    Entrada.executar(() -> TelasComuns.verHistoricoParticipacoes(ctx, voluntario));
                    break;
                case 5:
                    Entrada.executar(() -> TelasComuns.verNotificacoes(ctx));
                    break;
                default:
                    break;
            }
        } while (escolha != 6 && escolha != -1);
    }
}
