package servico;

import excecao.AbrigoException;
import excecao.AnimalIndisponivelException;
import excecao.DadosInvalidosException;
import excecao.EntidadeNaoEncontradaException;
import java.util.ArrayList;
import java.util.List;
import modelo.adocao.Adocao;
import modelo.adocao.Adotante;
import modelo.adocao.SolicitacaoAdocao;
import modelo.adocao.TipoMoradia;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.animal.Porte;
import modelo.usuario.Usuario;
import notificacao.CentralNotificacoes;
import notificacao.TipoNotificacao;
import repositorio.Repositorio;
import util.Validador;

public class AdocaoServico {
    private final Repositorio<SolicitacaoAdocao> solicitacoes;
    private final Repositorio<Adocao> adocoes;
    private final Repositorio<Adotante> adotantes;
    private final AnimalServico animais;
    private final CentralNotificacoes central;

    public AdocaoServico(Repositorio<SolicitacaoAdocao> solicitacoes, Repositorio<Adocao> adocoes,
                         Repositorio<Adotante> adotantes, AnimalServico animais,
                         CentralNotificacoes central) {
        this.solicitacoes = solicitacoes;
        this.adocoes = adocoes;
        this.adotantes = adotantes;
        this.animais = animais;
        this.central = central;
    }

    //  adotantes
    public Adotante cadastrarAdotante(String nome, String telefone, TipoMoradia moradia,
                                      String preferenciaEspecie, Porte preferenciaPorte)
            throws DadosInvalidosException {
        Validador.exigirTexto(nome, "nome");
        Validador.exigirTexto(telefone, "telefone");
        Adotante adotante = new Adotante(nome.trim(), telefone.trim(), moradia,
                preferenciaEspecie == null ? "" : preferenciaEspecie.trim(), preferenciaPorte);
        adotantes.salvar(adotante);
        return adotante;
    }

    public Adotante buscarAdotante(int id) throws EntidadeNaoEncontradaException {
        Adotante adotante = adotantes.buscarPorId(id);
        if (adotante == null) {
            throw new EntidadeNaoEncontradaException("Adotante " + id + " não encontrado.");
        }
        return adotante;
    }

    public List<Adotante> listarAdotantes() {
        return adotantes.listarTodos();
    }

    // solicitação
    public SolicitacaoAdocao solicitar(int idAnimal, int idAdotante) throws AbrigoException {
        Animal animal = animais.buscarPorId(idAnimal);
        Adotante adotante = buscarAdotante(idAdotante);

        if (!animal.estaDisponivel()) {
            throw new AnimalIndisponivelException("O animal " + animal.getNome()
                    + " não está disponível para adoção (status: " + animal.getStatusAdocao() + ").");
        }
        for (SolicitacaoAdocao s : solicitacoes.listarTodos()) {
            if (s.estaPendente() && s.getAnimal() == animal && s.getAdotante() == adotante) {
                throw new DadosInvalidosException("Este adotante já tem uma solicitação pendente para este animal.");
            }
        }

        SolicitacaoAdocao solicitacao = new SolicitacaoAdocao(animal, adotante);
        solicitacoes.salvar(solicitacao);
        central.publicar(TipoNotificacao.adocao, "Nova solicitação de adoção: " + adotante.getNome()
                + " quer adotar " + animal.getNome() + ".");
        return solicitacao;
    }

    //  decisão (só administrador)
    public Adocao aprovar(Usuario autor, int idSolicitacao) throws AbrigoException {

        Permissoes.exigirAprovacaoAdocao(autor, "aprovar adoções");
        SolicitacaoAdocao solicitacao = buscarSolicitacao(idSolicitacao);

        if (!solicitacao.estaPendente()) {
            throw new DadosInvalidosException("Esta solicitação já foi decidida (" + solicitacao.getStatus() + ").");
        }
        Animal animal = solicitacao.getAnimal();
        if (!animal.estaDisponivel()) {
            throw new AnimalIndisponivelException("O animal " + animal.getNome()
                    + " não está disponível para adoção (status: " + animal.getStatusAdocao() + ").");
        }

        Adocao adocao = new Adocao(animal, solicitacao.getAdotante(), autor);
        animal.marcarComoAdotado();
        solicitacao.getAdotante().registrarAdocao();
        solicitacao.aprovar();
        adocoes.salvar(adocao);

        // as outras solicitações pendentes do mesmo animal ficam recusadas
        for (SolicitacaoAdocao outra : solicitacoes.listarTodos()) {
            if (outra != solicitacao && outra.getAnimal() == animal && outra.estaPendente()) {
                outra.recusar("Animal adotado por outro candidato");
            }
        }
        central.publicar(TipoNotificacao.adocao, "Adoção aprovada: " + animal.getNome()
                + " foi adotado por " + solicitacao.getAdotante().getNome() + ".");
        return adocao;
    }

    public void recusar(Usuario autor, int idSolicitacao, String motivo) throws AbrigoException {
        Permissoes.exigirAprovacaoAdocao(autor, "rejeitar adoções");
        Validador.exigirTexto(motivo, "motivo");
        SolicitacaoAdocao solicitacao = buscarSolicitacao(idSolicitacao);
        if (!solicitacao.estaPendente()) {
            throw new DadosInvalidosException("Esta solicitação já foi decidida (" + solicitacao.getStatus() + ").");
        }
        solicitacao.recusar(motivo.trim());
        central.publicar(TipoNotificacao.adocao, "Solicitação de " + solicitacao.getAdotante().getNome()
                + " para adotar " + solicitacao.getAnimal().getNome() + " foi recusada.");
    }

    // devolução
    public void devolver(Usuario autor, int idAdocao, String motivo) throws AbrigoException {
        Permissoes.exigirAprovacaoAdocao(autor, "registrar devoluções");
        Validador.exigirTexto(motivo, "motivo");
        Adocao adocao = adocoes.buscarPorId(idAdocao);
        if (adocao == null) {
            throw new EntidadeNaoEncontradaException("Adoção " + idAdocao + " não encontrada.");
        }
        if (!adocao.estaAtiva()) {
            throw new DadosInvalidosException("Esta adoção já foi devolvida.");
        }

        adocao.registrarDevolucao(motivo.trim());
        adocao.getAdotante().registrarDevolucao();

        Animal animal = adocao.getAnimal();
        if (animal.getEstadoSaude() == EstadoSaude.critico) {
            animal.marcarComoIndisponivel();
        } else {
            animal.marcarComoDisponivel();
        }
        central.publicar(TipoNotificacao.adocao, animal.getNome() + " foi devolvido por "
                + adocao.getAdotante().getNome() + ".");
    }

    //  consultas
    private SolicitacaoAdocao buscarSolicitacao(int id) throws EntidadeNaoEncontradaException {
        SolicitacaoAdocao solicitacao = solicitacoes.buscarPorId(id);
        if (solicitacao == null) {
            throw new EntidadeNaoEncontradaException("Solicitação " + id + " não encontrada.");
        }
        return solicitacao;
    }

    public List<SolicitacaoAdocao> listarSolicitacoes() {
        return solicitacoes.listarTodos();
    }

    public List<SolicitacaoAdocao> listarPendentes() {
        List<SolicitacaoAdocao> pendentes = new ArrayList<>();
        for (SolicitacaoAdocao s : solicitacoes.listarTodos()) {
            if (s.estaPendente()) {
                pendentes.add(s);
            }
        }
        return pendentes;
    }


    public List<SolicitacaoAdocao> listarCandidatos(int idAnimal) {
        List<SolicitacaoAdocao> candidatos = new ArrayList<>();
        for (SolicitacaoAdocao s : solicitacoes.listarTodos()) {
            if (s.getAnimal().getId() == idAnimal) {
                candidatos.add(s);
            }
        }
        return candidatos;
    }


    public List<Adocao> listarAdocoes() {
        return adocoes.listarTodos();
    }

    public List<Adocao> listarAdocoesAtivas() {
        List<Adocao> ativas = new ArrayList<>();
        for (Adocao a : adocoes.listarTodos()) {
            if (a.estaAtiva()) {
                ativas.add(a);
            }
        }
        return ativas;
    }
}
