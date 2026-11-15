package modelo.animal;

import java.time.LocalDate;
public class Animal{
    private static int proximoId = 1;

    private final int id;
    private String nome;
    private String especie;
    private String raca;
    private int idade;
    private Porte porte;
    private EstadoSaude estadoSaude;
    private LocalDate dataResgate;
    private StatusAdocao statusAdocao;

    public Animal(String nome, String especie, String raca, int idade, Porte porte, EstadoSaude estadoSaude){
        this.id = proximoId++;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.idade = idade;
        this.dataResgate = LocalDate.now();
        this.porte = porte;
        this.estadoSaude = estadoSaude;
        this.statusAdocao = StatusAdocao.disponivel;
    }

    //getters
    public String getNome(){
        return nome;
    }
    public String getEspecie(){
        return especie;
    }
    public String getRaca(){
        return raca;
    }
    public int getIdade(){
        return idade;
    }
    public Porte getPorte() {
        return porte;
    }
    public EstadoSaude getEstadoSaude() {
       return estadoSaude;
    }
    public StatusAdocao getStatusAdocao() {
        return statusAdocao;
    }
    public int getId() {
        return id;
    }
    public LocalDate getDataResgate() {
        return dataResgate;
    }

    //Setters
    public void setNome(String nome){
        this.nome = nome;
    }
    public void setEspecie(String especie) {
        this.especie = especie;
    }
    public void setRaca(String raca){
        this.raca = raca;
    }
    public void setIdade(int idade){
        this.idade = idade;
    }
    public void setPorte(Porte porte) {
        this.porte = porte;
    }

    public void setEstadoSaude(EstadoSaude estadoSaude) {
        this.estadoSaude = estadoSaude;
    }


    //status da adocao
    public boolean estaDisponivel() {
        return statusAdocao == StatusAdocao.disponivel;
    }

    public boolean foiAdotado() {
        return statusAdocao == StatusAdocao.adotado;
    }

    public void marcarComoAdotado() {
        this.statusAdocao = StatusAdocao.adotado;
    }

    public void marcarComoDisponivel() {
        this.statusAdocao = StatusAdocao.disponivel;
    }

    public void marcarComoIndisponivel() {
        this.statusAdocao = StatusAdocao.indisponivel;
    }

}

