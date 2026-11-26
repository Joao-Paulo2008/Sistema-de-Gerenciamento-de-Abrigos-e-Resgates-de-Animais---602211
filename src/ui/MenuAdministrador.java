package ui;

import compatibilidade.ServicoCompatibilidade;
import excecao.AbrigoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.adocao.Adocao;
import modelo.adocao.SolicitacaoAdocao;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.animal.Porte;
import modelo.atividade.Atividade;
import modelo.usuario.Administrador;
import modelo.usuario.Usuario;
import modelo.usuario.Voluntario;
import notificacao.TipoNotificacao;
import relatorio.Relatorio;
import relatorio.RelatorioAdocoes;
import relatorio.RelatorioAnimais;
import relatorio.RelatorioTratamento;
import relatorio.RelatorioVoluntarios;
import util.Constantes;

public class MenuAdministrador {
    private final Contexto ctx;
    private final Administrador admin;

    public MenuAdministrador(Contexto ctx, Administrador admin) {
        this.ctx = ctx;
        this.admin = admin;
    }

    public void exibir() {
        int escolha;
        do {
            escolha = admin.exibirMenu();
            switch (escolha) {
                case 0:
                    menuAnimais();
                    break;
                case 1:
                    menuAdocoes();
                    break;
                case 2:
                    menuAtividades();
                    break;
                case 3:
                    menuUsuarios();
                    break;
                case 4:
                    menuRelatorios();
                    break;
                case 5:
                    menuNotificacoes();
                    break;
                default:
                    break;
            }
        } while (escolha != 6 && escolha != -1);
    }

    private void menuAnimais() {
        String[] opcoes = {
                "Cadastrar animal",           // 0
                "Editar animal",              // 1
                "Remover animal",             // 2
                "Buscar / filtrar animais",   // 3
                "Listar todos os animais",    // 4
                "Disponibilizar para adoção", // 5
                "Tornar indisponível",        // 6
                "Atribuir responsável",       // 7
                "Remover responsável",        // 8
                "Voltar"                      // 9
        };
        int escolha;
        do {
            escolha = Entrada.menu("Animais", "Gerenciar animais:", opcoes);
            switch (escolha) {
                case 0:
                    Entrada.executar(this::cadastrarAnimal);
                    break;
                case 1:
                    Entrada.executar(this::editarAnimal);
                    break;
                case 2:
                    Entrada.executar(this::removerAnimal);
                    break;
                case 3:
                    Entrada.executar(() -> TelasComuns.buscarAnimais(ctx));
                    break;
                case 4:
                    Entrada.mostrarLista("Todos os animais", ctx.animais().listarTodos(),
                            "Nenhum animal cadastrado.");
                    break;
                case 5:
                    Entrada.executar(this::disponibilizarAnimal);
                    break;
                case 6:
                    Entrada.executar(this::indisponibilizarAnimal);
                    break;
                case 7:
                    Entrada.executar(this::atribuirResponsavel);
                    break;
                case 8:
                    Entrada.executar(this::removerResponsavel);
                    break;
                default:
                    break;
            }
        } while (escolha != 9 && escolha != -1);
    }

    private Animal escolherAnimal(String mensagem) throws AbrigoException {
        return Entrada.lerItem(mensagem, ctx.animais().listarTodos());
    }

    private void cadastrarAnimal() throws AbrigoException {
        String nome = Entrada.lerTextoObrigatorio("Nome do animal:");
        String especie = Entrada.lerTextoObrigatorio("Espécie (ex.: Cão, Gato):");
        String raca = Entrada.lerTextoObrigatorio("Raça:");
        int idade = Entrada.lerInt("Idade (em anos):");
        Porte porte = Entrada.lerOpcao("Porte:", Porte.values());
        EstadoSaude saude = Entrada.lerOpcao("Estado de saúde:", EstadoSaude.values());

        Animal animal = ctx.animais().cadastrar(admin, nome, especie, raca, idade, porte, saude);
        Entrada.mostrar("Animal cadastrado!\n" + animal);
    }

    private void editarAnimal() throws AbrigoException {
        Animal animal = escolherAnimal("Animal a editar:");
        String nome = Entrada.lerTextoObrigatorio("Nome:", animal.getNome());
        String especie = Entrada.lerTextoObrigatorio("Espécie:", animal.getEspecie());
        String raca = Entrada.lerTextoObrigatorio("Raça:", animal.getRaca());
        int idade = Entrada.lerInt("Idade (atual: " + animal.getIdade() + "):");
        Porte porte = Entrada.lerOpcao("Porte (atual: " + animal.getPorte() + "):", Porte.values());

        ctx.animais().editar(admin, animal.getId(), nome, especie, raca, idade, porte);
        Entrada.mostrar("Animal atualizado!\n" + animal);
    }

    private void removerAnimal() throws AbrigoException {
        Animal animal = escolherAnimal("Animal a remover:");
        if (Entrada.confirmar("Remover " + animal.getNome() + " definitivamente?")) {
            ctx.animais().remover(admin, animal.getId());
            Entrada.mostrar("Animal removido.");
        }
    }

    private void disponibilizarAnimal() throws AbrigoException {
        Animal animal = escolherAnimal("Animal a disponibilizar para adoção:");
        ctx.animais().disponibilizar(admin, animal.getId());
        Entrada.mostrar(animal.getNome() + " agora está disponível para adoção.");
    }

    private void indisponibilizarAnimal() throws AbrigoException {
        Animal animal = escolherAnimal("Animal a tornar indisponível:");
        ctx.animais().indisponibilizar(admin, animal.getId());
        Entrada.mostrar(animal.getNome() + " agora está indisponível para adoção.");
    }

    private void atribuirResponsavel() throws AbrigoException {
        Animal animal = escolherAnimal("Animal:");
        Voluntario voluntario = Entrada.lerItem("Voluntário responsável:", ctx.usuarios().listarVoluntarios());
        ctx.animais().atribuirResponsavel(admin, voluntario.getId(), animal.getId());
        Entrada.mostrar(voluntario.getNome() + " agora é responsável por " + animal.getNome() + ".");
    }

    private void removerResponsavel() throws AbrigoException {
        Animal animal = escolherAnimal("Animal:");
        ctx.animais().removerResponsavel(admin, animal.getId());
        Entrada.mostrar(animal.getNome() + " ficou sem voluntário responsável.");
    }

    private void menuAdocoes() {
        String[] opcoes = {
                "Ver solicitações pendentes",           // 0
                "Aprovar solicitação",                  // 1
                "Recusar solicitação",                  // 2
                "Candidatos de um animal",              // 3
                "Histórico de adoções",                 // 4
                "Registrar devolução",                  // 5
                "Cadastrar adotante",                   // 6
                "Solicitar adoção",                     // 7
                "Sugerir adotantes (compatibilidade)",  // 8
                "Voltar"                                // 9
        };
        int escolha;
        do {
            escolha = Entrada.menu("Adoções", "Processo de adoção:", opcoes);
            switch (escolha) {
                case 0:
                    Entrada.mostrarLista("Solicitações pendentes", ctx.adocoes().listarPendentes(),
                            "Nenhuma solicitação pendente.");
                    break;
                case 1:
                    Entrada.executar(this::aprovarSolicitacao);
                    break;
                case 2:
                    Entrada.executar(this::recusarSolicitacao);
                    break;
                case 3:
                    Entrada.executar(this::verCandidatos);
                    break;
                case 4:
                    Entrada.mostrarLista("Histórico de adoções", ctx.adocoes().listarAdocoes(),
                            "Nenhuma adoção realizada ainda.");
                    break;
                case 5:
                    Entrada.executar(this::registrarDevolucao);
                    break;
                case 6:
                    Entrada.executar(() -> TelasComuns.cadastrarAdotante(ctx));
                    break;
                case 7:
                    Entrada.executar(() -> TelasComuns.solicitarAdocao(ctx));
                    break;
                case 8:
                    Entrada.executar(this::sugerirAdotantes);
                    break;
                default:
                    break;
            }
        } while (escolha != 9 && escolha != -1);
    }

    private void aprovarSolicitacao() throws AbrigoException {
        SolicitacaoAdocao s = Entrada.lerItem("Solicitação a aprovar:", ctx.adocoes().listarPendentes());
        Adocao adocao = ctx.adocoes().aprovar(admin, s.getId());
        Entrada.mostrar("Adoção concluída!\n" + adocao);
    }

    private void recusarSolicitacao() throws AbrigoException {
        SolicitacaoAdocao s = Entrada.lerItem("Solicitação a recusar:", ctx.adocoes().listarPendentes());
        String motivo = Entrada.lerTextoObrigatorio("Motivo da recusa:");
        ctx.adocoes().recusar(admin, s.getId(), motivo);
        Entrada.mostrar("Solicitação recusada.");
    }

    private void verCandidatos() throws AbrigoException {
        Animal animal = escolherAnimal("Ver candidatos de qual animal?");
        Entrada.mostrarLista("Candidatos de " + animal.getNome(),
                ctx.adocoes().listarCandidatos(animal.getId()),
                "Nenhuma solicitação para " + animal.getNome() + ".");
    }

    private void registrarDevolucao() throws AbrigoException {
        Adocao adocao = Entrada.lerItem("Adoção a devolver:", ctx.adocoes().listarAdocoesAtivas());
        String motivo = Entrada.lerTextoObrigatorio("Motivo da devolução:");
        ctx.adocoes().devolver(admin, adocao.getId(), motivo);
        Entrada.mostrar("Devolução registrada. " + adocao.getAnimal().getNome() + " voltou ao abrigo.");
    }

    private void sugerirAdotantes() throws AbrigoException {
        Animal animal = Entrada.lerItem("Sugerir adotantes para qual animal?", ctx.animais().listarDisponiveis());
        List<ServicoCompatibilidade.Sugestao> sugestoes =
                ctx.compatibilidade().sugerirAdotantes(animal, ctx.adocoes().listarAdotantes());
        Entrada.mostrarLista("Adotantes mais compatíveis com " + animal.getNome(), sugestoes,
                "Nenhum adotante cadastrado ainda.");
    }


    private void menuAtividades() {
        String[] opcoes = {
                "Agendar atividade",              // 0
                "Listar atividades",              // 1
                "Adicionar animal em feira",      // 2
                "Registrar doação em evento",     // 3
                "Voltar"                          // 4
        };
        int escolha;
        do {
            escolha = Entrada.menu("Atividades", "Agendamento de atividades:", opcoes);
            switch (escolha) {
                case 0:
                    Entrada.executar(this::agendarAtividade);
                    break;
                case 1:
                    Entrada.mostrarLista("Atividades", ctx.atividades().listarTodas(),
                            "Nenhuma atividade agendada.");
                    break;
                case 2:
                    Entrada.executar(this::adicionarAnimalNaFeira);
                    break;
                case 3:
                    Entrada.executar(this::registrarDoacao);
                    break;
                default:
                    break;
            }
        } while (escolha != 4 && escolha != -1);
    }

    private void agendarAtividade() throws AbrigoException {
        String[] tipos = {"Mutirão de limpeza", "Campanha de vacinação", "Feira de adoção", "Evento beneficente"};
        String tipo = Entrada.lerOpcao("Tipo de atividade:", tipos);

        String titulo = Entrada.lerTextoObrigatorio("Título:");
        String descricao = Entrada.lerTexto("Descrição (opcional):");
        LocalDate data = Entrada.lerData("Data da atividade");
        String local = Entrada.lerTextoObrigatorio("Local:");
        int vagas = Entrada.lerInt("Número de vagas para voluntários:");

        Atividade atividade;
        if (tipo.equals(tipos[0])) {
            String area = Entrada.lerTextoObrigatorio("Área a ser limpa:");
            List<String> materiais = new ArrayList<>();
            String material = Entrada.lerTexto("Material necessário (vazio = terminar):");
            while (!material.isEmpty()) {
                materiais.add(material);
                material = Entrada.lerTexto("Outro material (vazio = terminar):");
            }
            atividade = ctx.atividades().cadastrarMutirao(admin, titulo, descricao, data, local, vagas,
                    area, materiais);
        } else if (tipo.equals(tipos[1])) {
            String vacina = Entrada.lerTextoObrigatorio("Vacina aplicada:");
            String especieAlvo = Entrada.lerTextoObrigatorio("Espécie alvo:");
            atividade = ctx.atividades().cadastrarCampanhaVacinacao(admin, titulo, descricao, data, local,
                    vagas, vacina, especieAlvo);
        } else if (tipo.equals(tipos[2])) {
            atividade = ctx.atividades().cadastrarFeiraAdocao(admin, titulo, descricao, data, local, vagas);
        } else {
            double meta = Entrada.lerDouble("Meta de arrecadação (R$):");
            atividade = ctx.atividades().cadastrarEventoBeneficente(admin, titulo, descricao, data, local,
                    vagas, meta);
        }
        Entrada.mostrar("Atividade agendada!\n" + atividade);
    }

    private void adicionarAnimalNaFeira() throws AbrigoException {
        Atividade feira = Entrada.lerItem("Feira de adoção:", ctx.atividades().listarFuturas(),
                a -> "[" + a.getId() + "] " + a.getTipo() + ": " + a.getTitulo());
        Animal animal = Entrada.lerItem("Animal que vai para a feira:", ctx.animais().listarDisponiveis());
        ctx.atividades().adicionarAnimalNaFeira(admin, feira.getId(), animal.getId());
        Entrada.mostrar(animal.getNome() + " adicionado à feira.");
    }

    private void registrarDoacao() throws AbrigoException {
        Atividade evento = Entrada.lerItem("Evento:", ctx.atividades().listarTodas(),
                a -> "[" + a.getId() + "] " + a.getTipo() + ": " + a.getTitulo());
        double valor = Entrada.lerDouble("Valor da doação (R$):");
        ctx.atividades().registrarDoacao(admin, evento.getId(), valor);
        Entrada.mostrar("Doação registrada.\n" + evento);
    }

    private void menuUsuarios() {
        String[] opcoes = {
                "Listar usuários",           // 0
                "Ativar / desativar usuário",// 1
                "Cadastrar administrador",   // 2
                "Voltar"                     // 3
        };
        int escolha;
        do {
            escolha = Entrada.menu("Usuários", "Gerenciar usuários:", opcoes);
            switch (escolha) {
                case 0:
                    Entrada.mostrarLista("Usuários", ctx.usuarios().listarTodos(), "Nenhum usuário.");
                    break;
                case 1:
                    Entrada.executar(this::alternarAtivacao);
                    break;
                case 2:
                    Entrada.executar(this::cadastrarAdministrador);
                    break;
                default:
                    break;
            }
        } while (escolha != 3 && escolha != -1);
    }

    private void alternarAtivacao() throws AbrigoException {
        Usuario alvo = Entrada.lerItem("Usuário:", ctx.usuarios().listarTodos());
        if (alvo.isAtivo()) {
            ctx.usuarios().desativar(admin, alvo.getId());
            Entrada.mostrar(alvo.getNome() + " foi desativado.");
        } else {
            ctx.usuarios().ativar(admin, alvo.getId());
            Entrada.mostrar(alvo.getNome() + " foi ativado.");
        }
    }

    private void cadastrarAdministrador() throws AbrigoException {
        String nome = Entrada.lerTextoObrigatorio("Nome:");
        String email = Entrada.lerTextoObrigatorio("E-mail:");
        String telefone = Entrada.lerTextoObrigatorio("Telefone:");
        String senha = Entrada.lerSenha("Senha (mínimo " + Constantes.TAMANHO_MINIMO_SENHA + " caracteres):");
        String cargo = Entrada.lerTextoObrigatorio("Cargo:");
        Administrador novo = ctx.usuarios().cadastrarAdministrador(admin, nome, email, telefone, senha, cargo);
        Entrada.mostrar("Administrador cadastrado: " + novo.getNome());
    }


    private void menuRelatorios() {
        String[] opcoes = {
                "Animais resgatados e espécies",  // 0
                "Adoções e taxa mensal",          // 1
                "Voluntários ativos",             // 2
                "Animais em tratamento",          // 3
                "Voltar"                          // 4
        };
        int escolha;
        do {
            escolha = Entrada.menu("Relatórios", "Escolha o relatório:", opcoes);
            switch (escolha) {
                case 0:
                    mostrar(new RelatorioAnimais(ctx.animais().listarTodos()));
                    break;
                case 1:
                    mostrar(new RelatorioAdocoes(ctx.adocoes().listarAdocoes(), ctx.animais().listarTodos()));
                    break;
                case 2:
                    mostrar(new RelatorioVoluntarios(ctx.usuarios().listarVoluntarios()));
                    break;
                case 3:
                    mostrar(new RelatorioTratamento(ctx.animais().listarTodos()));
                    break;
                default:
                    break;
            }
        } while (escolha != 4 && escolha != -1);
    }

    private void mostrar(Relatorio relatorio) {
        Entrada.mostrarTexto(relatorio.getTitulo(), relatorio.gerar());
    }

    private void menuNotificacoes() {
        String[] opcoes = {"Ver notificações", "Publicar aviso geral", "Voltar"};
        int escolha;
        do {
            escolha = Entrada.menu("Notificações", "Notificações do abrigo:", opcoes);
            switch (escolha) {
                case 0:
                    TelasComuns.verNotificacoes(ctx);
                    break;
                case 1:
                    Entrada.executar(this::publicarAviso);
                    break;
                default:
                    break;
            }
        } while (escolha != 2 && escolha != -1);
    }

    private void publicarAviso() {
        String mensagem = Entrada.lerTextoObrigatorio("Aviso para todos:");
        ctx.central().publicar(TipoNotificacao.aviso, mensagem);
        Entrada.mostrar("Aviso publicado.");
    }
}
