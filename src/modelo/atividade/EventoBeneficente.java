package modelo.atividade;

import java.time.LocalDate;

public class EventoBeneficente extends Atividade{
    private double metaArrecadacao;
    private double valorArrecadado;

    public EventoBeneficente(String titulo, String descricao, LocalDate data, String local, int vagas, double metaArrecadacao){
        super(titulo, descricao, data, local, vagas);
        this.metaArrecadacao = metaArrecadacao;
        this.valorArrecadado = 0;
    }

    public double getMetaArrecadacao() {
        return metaArrecadacao;
    }
    public double getValorArrecadado() {
        return valorArrecadado;
    }

    public void setMetaArrecadacao(double metaArrecadacao) {
        this.metaArrecadacao = metaArrecadacao;
    }
    public void setValorArrecadado(double valorArrecadado) {
        this.valorArrecadado = valorArrecadado;
    }
    public void registrarDoacao(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da doação deve ser maior que zero.");
        }
        this.valorArrecadado += valor;
    }

    public boolean metaAtingida() {
        return valorArrecadado >= metaArrecadacao;
    }

    @Override
    public String getTipo() {
        return "Evento beneficente";
    }

    @Override
    public String getDetalhes() {
        return String.format("Meta: R$ %.2f | Arrecadado: R$ %.2f", metaArrecadacao, valorArrecadado);
    }
}