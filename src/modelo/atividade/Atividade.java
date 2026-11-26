
package modelo.atividade;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.usuario.Voluntario;
public abstract class Atividade{
    private static int proximoId = 1;

    private final int id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private String local;
    private int vagas;
    private final List<Voluntario> inscritos = new ArrayList<>();

    public Atividade(String titulo, String descricao, LocalDate data, String local, int vagas){
        this.id = proximoId++;
        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.local = local;
        this.vagas = vagas;
    }

    //getters
    public int getId(){
        return id;
    }
    public String getTitulo(){
        return titulo;
    }
    public String getDescricao(){
        return descricao;
    }
    public LocalDate getData() {
        return data;
    }
    public String getLocal() {
        return local;
    }
    public int getVagas() {
        return vagas;
    }
    public List<Voluntario> getInscritos(){
        return new ArrayList<>(inscritos);
    }

    //Setters
    public void setTitulo(String titulo){
       this.titulo = titulo;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public void setData(LocalDate data) {
        this.data = data;
    }
    public void setLocal(String local) {
        this.local = local;
    }
    public void setVagas(int vagas) {
        this.vagas = vagas;
    }

    //metodos
    public int getQuantidadeInscritos() {
        return inscritos.size();
    }

    public int getVagasRestantes() {
        return vagas - inscritos.size();
    }

    public boolean temVaga() {
        return inscritos.size() < vagas;
    }

    public boolean estaInscrito(Voluntario voluntario) {
        return inscritos.contains(voluntario);
    }

    public void inscrever(Voluntario voluntario) {
        inscritos.add(voluntario);
    }

    public void cancelarInscricao(Voluntario voluntario) {
        inscritos.remove(voluntario);
    }

    public abstract String getTipo();
    public abstract String getDetalhes();



}