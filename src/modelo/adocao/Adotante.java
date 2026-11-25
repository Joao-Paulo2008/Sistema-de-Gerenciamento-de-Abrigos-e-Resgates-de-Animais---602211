package modelo.adocao;

import modelo.animal.Porte;


public class Adotante {
    private static int proximoId = 1;

    private final int id;
    private String nome;
    private String telefone;
    private TipoMoradia tipoMoradia;
    private String preferenciaEspecie;
    private Porte preferenciaPorte;
    private int adocoesAnteriores;
    private int devolucoes;

    public Adotante(String nome, String telefone, TipoMoradia tipoMoradia,
                    String preferenciaEspecie, Porte preferenciaPorte) {
        this.id = proximoId++;
        this.nome = nome;
        this.telefone = telefone;
        this.tipoMoradia = tipoMoradia;
        this.preferenciaEspecie = preferenciaEspecie == null ? "" : preferenciaEspecie;
        this.preferenciaPorte = preferenciaPorte;
        this.adocoesAnteriores = 0;
        this.devolucoes = 0;
    }

    public int getId() {
        return id;
    }
    public String getNome() {
        return nome;
    }
    public String getTelefone() {
        return telefone;
    }
    public TipoMoradia getTipoMoradia() {
        return tipoMoradia;
    }
    public String getPreferenciaEspecie() {
        return preferenciaEspecie;
    }
    public Porte getPreferenciaPorte() {
        return preferenciaPorte;
    }
    public int getAdocoesAnteriores() {
        return adocoesAnteriores;
    }
    public int getDevolucoes() {
        return devolucoes;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    public void setTipoMoradia(TipoMoradia tipoMoradia) {
        this.tipoMoradia = tipoMoradia;
    }
    public void setPreferenciaEspecie(String preferenciaEspecie) {
        this.preferenciaEspecie = preferenciaEspecie == null ? "" : preferenciaEspecie;
    }
    public void setPreferenciaPorte(Porte preferenciaPorte) {
        this.preferenciaPorte = preferenciaPorte;
    }

    public void registrarAdocao() {
        adocoesAnteriores++;
    }

    public void registrarDevolucao() {
        devolucoes++;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + nome + " | moradia: " + tipoMoradia
                + " | prefere: " + (preferenciaEspecie.isEmpty() ? "qualquer espécie" : preferenciaEspecie)
                + ", " + (preferenciaPorte == null ? "qualquer porte" : "porte " + preferenciaPorte)
                + " | adoções: " + adocoesAnteriores + ", devoluções: " + devolucoes;
    }
}
