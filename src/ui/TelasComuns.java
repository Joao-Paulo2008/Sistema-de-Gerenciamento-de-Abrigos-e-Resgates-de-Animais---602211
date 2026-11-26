package ui;

import excecao.AbrigoException;
import java.time.LocalDate;
import java.util.List;
import modelo.adocao.Adotante;
import modelo.adocao.SolicitacaoAdocao;
import modelo.adocao.TipoMoradia;
import modelo.animal.Animal;
import modelo.animal.Porte;
import modelo.animal.StatusAdocao;
import modelo.atividade.Atividade;
import modelo.saude.Vacina;
import modelo.usuario.Voluntario;
import notificacao.Notificacao;
import util.Constantes;


public final class TelasComuns {

    private TelasComuns() { }

    public static void verAnimaisDisponiveis(Contexto ctx) {
        Entrada.mostrarLista("Animais disponíveis para adoção", ctx.animais().listarDisponiveis(),
                "Nenhum animal disponível no momento.");
    }

    public static void buscarAnimais(Contexto ctx) {
        String nome = Entrada.lerTexto("Nome (ou parte dele, vazio = qualquer):");
        String especie = Entrada.lerTexto("Espécie (vazio = qualquer):");
        Porte porte = Entrada.lerOpcaoOuNenhum("Porte:", Porte.values());
        StatusAdocao status = Entrada.lerOpcaoOuNenhum("Status de adoção:", StatusAdocao.values());

        List<Animal> resultado = ctx.animais().buscar(nome, especie, porte, status);
        Entrada.mostrarLista("Resultado da busca (" + resultado.size() + ")", resultado,
                "Nenhum animal encontrado com esses filtros.");
    }

    public static Adotante cadastrarAdotante(Contexto ctx) throws AbrigoException {
        String nome = Entrada.lerTextoObrigatorio("Nome do adotante:");
        String telefone = Entrada.lerTextoObrigatorio("Telefone:");
        TipoMoradia moradia = Entrada.lerOpcao("Tipo de moradia:", TipoMoradia.values());
        String especie = Entrada.lerTexto("Espécie preferida (vazio = qualquer):");
        Porte porte = Entrada.lerOpcaoOuNenhum("Porte preferido:", Porte.values());

        Adotante adotante = ctx.adocoes().cadastrarAdotante(nome, telefone, moradia, especie, porte);
        Entrada.mostrar("Adotante cadastrado! ID: " + adotante.getId());
        return adotante;
    }

    public static void solicitarAdocao(Contexto ctx) throws AbrigoException {
        List<Animal> disponiveis = ctx.animais().listarDisponiveis();
        if (disponiveis.isEmpty()) {
            Entrada.mostrar("Não há animais disponíveis para adoção no momento.");
            return;
        }
        Animal animal = Entrada.lerItem("Animal a ser adotado:", disponiveis);

        Adotante adotante;
        List<Adotante> existentes = ctx.adocoes().listarAdotantes();
        if (existentes.isEmpty()) {
            adotante = cadastrarAdotante(ctx);
        } else {
            int escolha = Entrada.menu("Adotante", "Quem está solicitando a adoção?",
                    new String[] {"Adotante já cadastrado", "Cadastrar novo adotante"});
            if (escolha == -1) {
                throw new CancelamentoException();
            }
            adotante = escolha == 0 ? Entrada.lerItem("Adotante:", existentes) : cadastrarAdotante(ctx);
        }

        SolicitacaoAdocao solicitacao = ctx.adocoes().solicitar(animal.getId(), adotante.getId());
        Entrada.mostrar("Solicitação nº " + solicitacao.getId() + " registrada!\n"
                + "Um administrador vai analisar o pedido.");
    }

    public static void verNotificacoes(Contexto ctx) {
        LocalDate hoje = LocalDate.now();
        StringBuilder texto = new StringBuilder();

        texto.append("=== Vacinas próximas do vencimento ===\n");
        List<Vacina> vacinas = ctx.saude().vacinasProximasDoVencimento(Constantes.DIAS_ALERTA_VACINA);
        if (vacinas.isEmpty()) {
            texto.append("  (nenhuma)\n");
        }
        for (Vacina v : vacinas) {
            texto.append("  - ").append(v.getNomeVacina()).append(" de ").append(v.getAnimal().getNome())
                    .append(v.estaAtrasada(hoje) ? ": reforço ATRASADO desde " : ": reforço em ")
                    .append(v.getProximaDose().format(Constantes.FORMATO_DATA)).append("\n");
        }

        texto.append("\n=== Próximos eventos (")
                .append(Constantes.DIAS_ALERTA_EVENTO).append(" dias) ===\n");
        List<Atividade> proximas = ctx.atividades().listarProximas(Constantes.DIAS_ALERTA_EVENTO);
        if (proximas.isEmpty()) {
            texto.append("  (nenhum)\n");
        }
        for (Atividade a : proximas) {
            texto.append("  - ").append(a.getTipo()).append(": ").append(a.getTitulo())
                    .append(" em ").append(a.getData().format(Constantes.FORMATO_DATA)).append("\n");
        }

        texto.append("\n=== Mural ===\n");
        List<Notificacao> mural = ctx.central().listar();
        if (mural.isEmpty()) {
            texto.append("  (sem notificações)\n");
        }
        for (Notificacao n : mural) {
            texto.append("  ").append(n).append("\n");
        }
        Entrada.mostrarTexto("Notificações", texto.toString());
    }

    //  voluntário
    public static void candidatarAtividade(Contexto ctx, Voluntario voluntario) throws AbrigoException {
        Atividade atividade = Entrada.lerItem("Atividade:", ctx.atividades().listarFuturas(),
                a -> "[" + a.getId() + "] " + a.getTipo() + ": " + a.getTitulo() + " - "
                        + a.getData().format(Constantes.FORMATO_DATA)
                        + " (vagas restantes: " + a.getVagasRestantes() + ")");
        ctx.atividades().inscrever(voluntario, atividade.getId());
        Entrada.mostrar("Inscrição confirmada em \"" + atividade.getTitulo() + "\"!");
    }

    public static void verMeusAnimais(Voluntario voluntario) {
        Entrada.mostrarLista("Meus animais", voluntario.getAnimaisSobResponsabilidade(),
                "Você ainda não tem animais sob sua responsabilidade.");
    }

    public static void verHistoricoParticipacoes(Contexto ctx, Voluntario voluntario) {
        Entrada.mostrarLista("Meu histórico de participações", ctx.atividades().listarDoVoluntario(voluntario),
                "Você ainda não participou de nenhuma atividade.");
    }
}
