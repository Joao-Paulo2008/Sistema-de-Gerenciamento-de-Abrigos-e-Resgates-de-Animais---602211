package modelo.usuario;

public class Administrador extends Usuario {
    private String cargo;

    public Administrador(String nome, String email, String telefone, String senha, String cargo) {
        super(nome, email, telefone, senha);
        this.cargo = cargo;
    }

    public String getCargo() {
        return cargo;
    }
    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    @Override
    public String getPerfil() {
        return "Administrador";
    }

    @Override
    public int exibirMenu() {
        String[] opcoes = {
                "Gerenciar animais",   // 0
                "Adoções",             // 1
                "Atividades",          // 2
                "Usuários",            // 3
                "Relatórios",          // 4
                "Notificações",        // 5
                "Sair"                 // 6
        };
        return mostrarMenu(opcoes);
    }

    @Override
    public boolean podeAprovarAdocao() {
        return true;
    }

    @Override
    public boolean podeAlterarDadosMedicos() {
        return false;
    }

    @Override
    public boolean podeGerenciarSistema() {
        return true;
    }

    @Override
    public String toString() {
        return "[" + getId() + "] " + getNome() + " (" + getPerfil() + ")"
                + " | cargo: " + cargo + (isAtivo() ? "" : " | INATIVO");
    }
}
