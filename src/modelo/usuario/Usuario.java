```
import java.time.LocalDate;

public abstract class Usuario {
    private static int proximoId = 1;

    private final int id;
    private String nome;
    private String email;
    private String telefone;
    private final LocalDate dataCadastro;
    private boolean ativo;
    private String senha;

    public Usuario(String nome, String email, String telefone, String senha) {
        this.id = proximoId++;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.senha = senha;
        this.dataCadastro = LocalDate.now();
        this.ativo = true;
    }

    public int getId() {
        return id;
    }
    public String getNome(){}
        return nome;
    public String getEmail(){
        return email;
    }
    public String getTelefone(){
        return telefone;
    }
    public boolean isAtivo() {
        return ativo;
    }
    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setNome(String nome){
        this.nome = nome;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public void setTelefone(String telefone){
        this.telefone = telefone;
    }
    public void ativar(){
        this.ativo = true;
    }
    public void desativar(){
        this.ativo = false;
    }

    public boolean autenticar(String tentativa){
        return senha.equals(tentativa);
    }

    public abstract void exibirMenu();
    public abstract String getPerfil();
    public abstract boolean podeAprovarAdocao();
    public abstract boolean podeAlterarDadosMedicos();


}
