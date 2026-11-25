package modelo.adocao;

import java.time.LocalDate;
import modelo.animal.Animal;
import util.Constantes;

public class SolicitacaoAdocao {
    private static int proximoId = 1;

    private final int id;
    private final Animal animal;
    private final Adotante adotante;
    private final LocalDate dataSolicitacao;
    private StatusSolicitacao status;
    private LocalDate dataDecisao;
    private String motivoRecusa;

    public SolicitacaoAdocao(Animal animal, Adotante adotante) {
        this.id = proximoId++;
        this.animal = animal;
        this.adotante = adotante;
        this.dataSolicitacao = LocalDate.now();
        this.status = StatusSolicitacao.pendente;
    }

    public int getId() {
        return id;
    }
    public Animal getAnimal() {
        return animal;
    }
    public Adotante getAdotante() {
        return adotante;
    }
    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }
    public StatusSolicitacao getStatus() {
        return status;
    }
    public LocalDate getDataDecisao() {
        return dataDecisao;
    }
    public String getMotivoRecusa() {
        return motivoRecusa;
    }

    public boolean estaPendente() {
        return status == StatusSolicitacao.pendente;
    }

    public void aprovar() {
        this.status = StatusSolicitacao.aprovada;
        this.dataDecisao = LocalDate.now();
    }

    public void recusar(String motivo) {
        this.status = StatusSolicitacao.recusada;
        this.dataDecisao = LocalDate.now();
        this.motivoRecusa = motivo;
    }

    @Override
    public String toString() {
        String texto = "[" + id + "] " + adotante.getNome() + " quer adotar " + animal.getNome()
                + " (animal " + animal.getId() + ") | " + dataSolicitacao.format(Constantes.FORMATO_DATA)
                + " | " + status;
        if (status == StatusSolicitacao.recusada && motivoRecusa != null) {
            texto += " (" + motivoRecusa + ")";
        }
        return texto;
    }
}
