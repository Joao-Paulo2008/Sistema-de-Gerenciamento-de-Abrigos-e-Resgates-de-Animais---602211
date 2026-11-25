package servico;

import excecao.AbrigoException;
import excecao.AtividadeLotadaException;
import excecao.DadosInvalidosException;
import excecao.EntidadeNaoEncontradaException;
import excecao.InscricaoDuplicadaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modelo.animal.Animal;
import modelo.atividade.Atividade;
import modelo.atividade.CampanhaVacinacao;
import modelo.atividade.EventoBeneficente;
import modelo.atividade.FeiraAdocao;
import modelo.atividade.Mutirao;
import modelo.usuario.Usuario;
import modelo.usuario.Voluntario;
import notificacao.CentralNotificacoes;
import notificacao.TipoNotificacao;
import repositorio.Repositorio;
import util.Constantes;
import util.Validador;

public class AtividadeServico {
    private final Repositorio<Atividade> atividades;
    private final AnimalServico animais;
    private final CentralNotificacoes central;

    public AtividadeServico(Repositorio<Atividade> atividades, AnimalServico animais,
                            CentralNotificacoes central) {
        this.atividades = atividades;
        this.animais = animais;
        this.central = central;
    }

    //  agendamento (só administrador)
    public Mutirao cadastrarMutirao(Usuario autor, String titulo, String descricao, LocalDate data,
                                    String local, int vagas, String areaLimpeza,
                                    List<String> materiais) throws AbrigoException {
        validarBase(autor, titulo, local, data, vagas);
        Validador.exigirTexto(areaLimpeza, "área de limpeza");
        Mutirao mutirao = new Mutirao(titulo.trim(), descricao, data, local.trim(), vagas, areaLimpeza.trim());
        if (materiais != null) {
            for (String material : materiais) {
                mutirao.adicionarMaterial(material);
            }
        }
        publicar(mutirao);
        return mutirao;
    }

    public CampanhaVacinacao cadastrarCampanhaVacinacao(Usuario autor, String titulo, String descricao,
                                                        LocalDate data, String local, int vagas,
                                                        String vacina, String especieAlvo) throws AbrigoException {
        validarBase(autor, titulo, local, data, vagas);
        Validador.exigirTexto(vacina, "vacina");
        Validador.exigirTexto(especieAlvo, "espécie alvo");
        CampanhaVacinacao campanha = new CampanhaVacinacao(titulo.trim(), descricao, data, local.trim(),
                vagas, vacina.trim(), especieAlvo.trim());
        publicar(campanha);
        return campanha;
    }

    public FeiraAdocao cadastrarFeiraAdocao(Usuario autor, String titulo, String descricao, LocalDate data,
                                            String local, int vagas) throws AbrigoException {
        validarBase(autor, titulo, local, data, vagas);
        FeiraAdocao feira = new FeiraAdocao(titulo.trim(), descricao, data, local.trim(), vagas);
        publicar(feira);
        return feira;
    }

    public EventoBeneficente cadastrarEventoBeneficente(Usuario autor, String titulo, String descricao,
                                                        LocalDate data, String local, int vagas,
                                                        double meta) throws AbrigoException {
        validarBase(autor, titulo, local, data, vagas);
        if (meta <= 0) {
            throw new DadosInvalidosException("A meta de arrecadação deve ser maior que zero.");
        }
        EventoBeneficente evento = new EventoBeneficente(titulo.trim(), descricao, data, local.trim(), vagas, meta);
        publicar(evento);
        return evento;
    }

    private void validarBase(Usuario autor, String titulo, String local, LocalDate data, int vagas)
            throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "agendar atividades");
        Validador.exigirTexto(titulo, "título");
        Validador.exigirTexto(local, "local");
        if (data == null || data.isBefore(LocalDate.now())) {
            throw new DadosInvalidosException("A data da atividade não pode estar no passado.");
        }
        if (vagas <= 0) {
            throw new DadosInvalidosException("O número de vagas deve ser maior que zero.");
        }
    }

    private void publicar(Atividade atividade) {
        atividades.salvar(atividade);
        central.publicar(TipoNotificacao.evento, "Nova atividade: " + atividade.getTipo() + " \""
                + atividade.getTitulo() + "\" em " + atividade.getData().format(Constantes.FORMATO_DATA) + ".");
    }

    public void adicionarAnimalNaFeira(Usuario autor, int idFeira, int idAnimal) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "montar feiras de adoção");
        Atividade atividade = buscarPorId(idFeira);
        if (!(atividade instanceof FeiraAdocao)) {
            throw new DadosInvalidosException("A atividade " + idFeira + " não é uma feira de adoção.");
        }
        Animal animal = animais.buscarPorId(idAnimal);
        ((FeiraAdocao) atividade).adicionarAnimal(animal);
    }

    public void registrarDoacao(Usuario autor, int idEvento, double valor) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "registrar doações");
        Atividade atividade = buscarPorId(idEvento);
        if (!(atividade instanceof EventoBeneficente)) {
            throw new DadosInvalidosException("A atividade " + idEvento + " não é um evento beneficente.");
        }
        if (valor <= 0) {
            throw new DadosInvalidosException("O valor da doação deve ser maior que zero.");
        }
        ((EventoBeneficente) atividade).registrarDoacao(valor);
    }

    //  inscrição de voluntários
    public void inscrever(Voluntario voluntario, int idAtividade) throws AbrigoException {
        Atividade atividade = buscarPorId(idAtividade);
        if (!voluntario.isAtivo()) {
            throw new DadosInvalidosException("Voluntário inativo não pode se inscrever.");
        }
        if (atividade.getData().isBefore(LocalDate.now())) {
            throw new DadosInvalidosException("Esta atividade já aconteceu.");
        }
        if (atividade.estaInscrito(voluntario)) {
            throw new InscricaoDuplicadaException("Você já está inscrito em \"" + atividade.getTitulo() + "\".");
        }
        if (!atividade.temVaga()) {
            throw new AtividadeLotadaException("A atividade \"" + atividade.getTitulo() + "\" está lotada.");
        }
        atividade.inscrever(voluntario);
    }

    public void cancelarInscricao(Voluntario voluntario, int idAtividade) throws AbrigoException {
        Atividade atividade = buscarPorId(idAtividade);
        if (!atividade.estaInscrito(voluntario)) {
            throw new DadosInvalidosException("Você não está inscrito nesta atividade.");
        }
        atividade.cancelarInscricao(voluntario);
    }

    //  consultas
    public Atividade buscarPorId(int id) throws EntidadeNaoEncontradaException {
        Atividade atividade = atividades.buscarPorId(id);
        if (atividade == null) {
            throw new EntidadeNaoEncontradaException("Atividade " + id + " não encontrada.");
        }
        return atividade;
    }

    public List<Atividade> listarTodas() {
        List<Atividade> lista = atividades.listarTodos();
        lista.sort(Comparator.comparing(Atividade::getData));
        return lista;
    }

    /** Atividades que ainda vão acontecer (hoje em diante). */
    public List<Atividade> listarFuturas() {
        List<Atividade> futuras = new ArrayList<>();
        for (Atividade a : listarTodas()) {
            if (!a.getData().isBefore(LocalDate.now())) {
                futuras.add(a);
            }
        }
        return futuras;
    }

    /** Atividades que acontecem nos próximos "dias" dias. */
    public List<Atividade> listarProximas(int dias) {
        LocalDate hoje = LocalDate.now();
        List<Atividade> proximas = new ArrayList<>();
        for (Atividade a : listarTodas()) {
            if (!a.getData().isBefore(hoje) && !a.getData().isAfter(hoje.plusDays(dias))) {
                proximas.add(a);
            }
        }
        return proximas;
    }

    /** Histórico de participações: atividades em que o voluntário está (ou esteve) inscrito. */
    public List<Atividade> listarDoVoluntario(Voluntario voluntario) {
        List<Atividade> participacoes = new ArrayList<>();
        for (Atividade a : listarTodas()) {
            if (a.estaInscrito(voluntario)) {
                participacoes.add(a);
            }
        }
        return participacoes;
    }
}
