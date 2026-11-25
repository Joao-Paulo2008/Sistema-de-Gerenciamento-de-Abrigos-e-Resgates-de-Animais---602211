package servico;

import excecao.AbrigoException;
import excecao.DadosInvalidosException;
import excecao.VacinaDuplicadaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.saude.Cirurgia;
import modelo.saude.Consulta;
import modelo.saude.HistoricoMedico;
import modelo.saude.Medicamento;
import modelo.saude.Tratamento;
import modelo.saude.Vacina;
import modelo.usuario.Usuario;
import modelo.usuario.Veterinario;
import notificacao.CentralNotificacoes;
import notificacao.TipoNotificacao;
import relatorio.RelatorioSaudeAnimal;
import util.Validador;

public class SaudeServico {
    private final Map<Integer, HistoricoMedico> historicos = new HashMap<>();
    private final AnimalServico animais;
    private final CentralNotificacoes central;

    public SaudeServico(AnimalServico animais, CentralNotificacoes central) {
        this.animais = animais;
        this.central = central;
    }

    private HistoricoMedico historicoDe(Animal animal) {
        HistoricoMedico historico = historicos.get(animal.getId());
        if (historico == null) {
            historico = new HistoricoMedico(animal);
            historicos.put(animal.getId(), historico);
        }
        return historico;
    }

    private LocalDate dataValida(LocalDate data) throws DadosInvalidosException {
        if (data == null) {
            return LocalDate.now();
        }
        if (data.isAfter(LocalDate.now())) {
            throw new DadosInvalidosException("A data do registro não pode estar no futuro.");
        }
        return data;
    }

    //  registros (Regra 4: só veterinário altera dado médico)
    public Consulta registrarConsulta(Usuario autor, int idAnimal, LocalDate data, String motivo,
                                      String diagnostico) throws AbrigoException {
        Veterinario vet = Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        Validador.exigirTexto(motivo, "motivo");
        Validador.exigirTexto(diagnostico, "diagnóstico");
        Consulta consulta = new Consulta(animal, vet, dataValida(data), motivo.trim(), diagnostico.trim());
        historicoDe(animal).adicionar(consulta);
        return consulta;
    }

    public Vacina registrarVacina(Usuario autor, int idAnimal, LocalDate data, String nomeVacina,
                                  LocalDate proximaDose) throws AbrigoException {
        Veterinario vet = Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        Validador.exigirTexto(nomeVacina, "vacina");
        LocalDate dataAplicacao = dataValida(data);
        if (proximaDose != null && !proximaDose.isAfter(dataAplicacao)) {
            throw new DadosInvalidosException("A próxima dose deve ser depois da data da aplicação.");
        }

        HistoricoMedico historico = historicoDe(animal);
        // Regra 2: não pode haver vacinação duplicada na mesma data
        if (historico.existeVacina(nomeVacina.trim(), dataAplicacao)) {
            throw new VacinaDuplicadaException("A vacina \"" + nomeVacina.trim() + "\" já foi registrada para "
                    + animal.getNome() + " nesta data.");
        }
        Vacina vacina = new Vacina(animal, vet, dataAplicacao, nomeVacina.trim(), proximaDose);
        historico.adicionar(vacina);
        return vacina;
    }

    public Medicamento registrarMedicamento(Usuario autor, int idAnimal, LocalDate data, String nome,
                                            String dosagem, LocalDate dataFim) throws AbrigoException {
        Veterinario vet = Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        Validador.exigirTexto(nome, "medicamento");
        Validador.exigirTexto(dosagem, "dosagem");
        LocalDate inicio = dataValida(data);
        if (dataFim != null && dataFim.isBefore(inicio)) {
            throw new DadosInvalidosException("A data de término não pode ser antes do início.");
        }
        Medicamento medicamento = new Medicamento(animal, vet, inicio, nome.trim(), dosagem.trim(), dataFim);
        historicoDe(animal).adicionar(medicamento);
        return medicamento;
    }

    public Cirurgia registrarCirurgia(Usuario autor, int idAnimal, LocalDate data, String procedimento,
                                      String observacoes) throws AbrigoException {
        Veterinario vet = Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        Validador.exigirTexto(procedimento, "procedimento");
        Cirurgia cirurgia = new Cirurgia(animal, vet, dataValida(data), procedimento.trim(),
                Validador.textoPreenchido(observacoes) ? observacoes.trim() : "sem observações");
        historicoDe(animal).adicionar(cirurgia);
        return cirurgia;
    }

    public Tratamento registrarTratamento(Usuario autor, int idAnimal, LocalDate data, String descricao,
                                          LocalDate dataFimPrevista) throws AbrigoException {
        Veterinario vet = Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        Validador.exigirTexto(descricao, "descrição do tratamento");
        LocalDate inicio = dataValida(data);
        if (dataFimPrevista != null && dataFimPrevista.isBefore(inicio)) {
            throw new DadosInvalidosException("A data de término não pode ser antes do início.");
        }
        Tratamento tratamento = new Tratamento(animal, vet, inicio, descricao.trim(), dataFimPrevista);
        historicoDe(animal).adicionar(tratamento);
        return tratamento;
    }


    public void atualizarEstadoSaude(Usuario autor, int idAnimal, EstadoSaude novoEstado) throws AbrigoException {
        Permissoes.exigirVeterinario(autor);
        Animal animal = animais.buscarPorId(idAnimal);
        animal.setEstadoSaude(novoEstado);
        if (novoEstado == EstadoSaude.critico && animal.estaDisponivel()) {
            animal.marcarComoIndisponivel();
            central.publicar(TipoNotificacao.aviso, animal.getNome()
                    + " está em estado crítico e foi retirado da lista de adoção.");
        }
    }

    //  consultas
    public HistoricoMedico consultarHistorico(Usuario solicitante, int idAnimal) throws AbrigoException {
        Permissoes.exigirAcessoMedico(solicitante);
        return historicoDe(animais.buscarPorId(idAnimal));
    }

    public String emitirRelatorioSaude(Usuario solicitante, int idAnimal) throws AbrigoException {
        Permissoes.exigirAcessoMedico(solicitante);
        Animal animal = animais.buscarPorId(idAnimal);
        return new RelatorioSaudeAnimal(animal, historicoDe(animal)).gerar();
    }


    public List<Vacina> vacinasProximasDoVencimento(int dias) {
        LocalDate hoje = LocalDate.now();
        List<Vacina> alertas = new ArrayList<>();

        for (HistoricoMedico historico : historicos.values()) {
            Map<String, Vacina> ultimaPorVacina = new HashMap<>();
            for (Vacina v : historico.getVacinas()) {
                String chave = v.getNomeVacina().toLowerCase();
                Vacina atual = ultimaPorVacina.get(chave);
                if (atual == null || v.getData().isAfter(atual.getData())
                        || (v.getData().equals(atual.getData()) && v.getId() > atual.getId())) {
                    ultimaPorVacina.put(chave, v);
                }
            }
            for (Vacina v : ultimaPorVacina.values()) {
                if (v.venceAte(dias, hoje)) {
                    alertas.add(v);
                }
            }
        }
        alertas.sort(Comparator.comparing(Vacina::getProximaDose));
        return alertas;
    }
}
