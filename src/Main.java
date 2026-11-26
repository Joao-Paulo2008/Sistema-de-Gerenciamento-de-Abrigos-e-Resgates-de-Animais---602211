import compatibilidade.ServicoCompatibilidade;
import excecao.AbrigoException;
import java.time.LocalDate;
import modelo.adocao.Adocao;
import modelo.adocao.Adotante;
import modelo.adocao.SolicitacaoAdocao;
import modelo.adocao.TipoMoradia;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.animal.Porte;
import modelo.atividade.Atividade;
import modelo.usuario.Administrador;
import modelo.usuario.Usuario;
import modelo.usuario.Veterinario;
import modelo.usuario.Voluntario;
import notificacao.CentralNotificacoes;
import repositorio.Repositorio;
import repositorio.RepositorioEmMemoria;
import servico.AdocaoServico;
import servico.AnimalServico;
import servico.AtividadeServico;
import servico.SaudeServico;
import servico.UsuarioServico;
import ui.Contexto;
import ui.MenuPrincipal;

public class Main {

    public static void main(String[] args) {
        Repositorio<Usuario> repoUsuarios = new RepositorioEmMemoria<>(Usuario::getId);
        Repositorio<Animal> repoAnimais = new RepositorioEmMemoria<>(Animal::getId);
        Repositorio<Adocao> repoAdocoes = new RepositorioEmMemoria<>(Adocao::getId);
        Repositorio<Adotante> repoAdotantes = new RepositorioEmMemoria<>(Adotante::getId);
        Repositorio<SolicitacaoAdocao> repoSolicitacoes = new RepositorioEmMemoria<>(SolicitacaoAdocao::getId);
        Repositorio<Atividade> repoAtividades = new RepositorioEmMemoria<>(Atividade::getId);

        CentralNotificacoes central = new CentralNotificacoes();

        UsuarioServico usuarios = new UsuarioServico(repoUsuarios);
        AnimalServico animais = new AnimalServico(repoAnimais, repoAdocoes, usuarios, central);
        AdocaoServico adocoes = new AdocaoServico(repoSolicitacoes, repoAdocoes, repoAdotantes, animais, central);
        SaudeServico saude = new SaudeServico(animais, central);
        AtividadeServico atividades = new AtividadeServico(repoAtividades, animais, central);

        Contexto contexto = new Contexto(usuarios, animais, adocoes, saude, atividades, central,
                new ServicoCompatibilidade());

        try {
            carregarDadosDeExemplo(usuarios, animais, adocoes, saude, atividades);
        } catch (AbrigoException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
        }

        new MenuPrincipal(contexto).exibir();
    }

    /**
     * Logins de exemplo:  admin@abrigo.com / admin123
     *                     vet@abrigo.com / vet123
     *                     voluntario@abrigo.com / vol123
     */
    private static void carregarDadosDeExemplo(UsuarioServico usuarios, AnimalServico animais,
                                               AdocaoServico adocoes, SaudeServico saude,
                                               AtividadeServico atividades) throws AbrigoException {
        Administrador admin = usuarios.cadastrarAdministradorInicial("Administrador", "admin@abrigo.com",
                "(88) 90000-0000", "admin123", "Coordenador");
        Veterinario vet = usuarios.cadastrarVeterinario("Dra. Ana", "vet@abrigo.com",
                "(88) 90000-0001", "vet123", "CRMV-CE 0000", "Clínica geral");
        Voluntario voluntario = usuarios.cadastrarVoluntario("Carlos", "voluntario@abrigo.com",
                "(88) 90000-0002", "vol123", "Finais de semana");

        Animal rex = animais.cadastrar(admin, "Rex", "Cão", "Vira-lata", 3, Porte.medio, EstadoSaude.saudavel);
        animais.cadastrar(admin, "Mel", "Gato", "Siamês", 2, Porte.pequeno, EstadoSaude.saudavel);
        animais.cadastrar(admin, "Thor", "Cão", "Pastor Alemão", 5, Porte.grande, EstadoSaude.em_atendimento);
        animais.cadastrar(admin, "Luna", "Gato", "Persa", 1, Porte.pequeno, EstadoSaude.critico);

        animais.atribuirResponsavel(admin, voluntario.getId(), rex.getId());

        saude.registrarConsulta(vet, rex.getId(), null, "Check-up de rotina", "Saudável");
        saude.registrarVacina(vet, rex.getId(), LocalDate.now().minusDays(358), "Antirrábica",
                LocalDate.now().plusDays(7));

        adocoes.cadastrarAdotante("Maria Souza", "(88) 91111-1111", TipoMoradia.casa_com_quintal, "Cão", Porte.grande);
        adocoes.cadastrarAdotante("João Lima", "(88) 92222-2222", TipoMoradia.apartamento, "Gato", Porte.pequeno);

        atividades.cadastrarMutirao(admin, "Limpeza do canil", "Limpeza geral dos canis",
                LocalDate.now().plusDays(3), "Abrigo", 10, "Canil principal",
                java.util.Arrays.asList("Vassouras", "Luvas", "Sacos de lixo"));
        atividades.cadastrarFeiraAdocao(admin, "Feira de adoção da praça", "Feira mensal",
                LocalDate.now().plusDays(20), "Praça central", 15);

    }
}
