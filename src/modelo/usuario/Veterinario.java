package modelo.usuario;

public class Veterinario extends Usuario {
    private String crmv;
    private String especialidade;

    public Veterinario(String nome, String email, String telefone, String senha,
                       String crmv, String especialidade) {
        super(nome, email, telefone, senha);
        this.crmv = crmv;
        this.especialidade = especialidade;
    }

    public String getCrmv() {
        return crmv;
    }
    public String getEspecialidade() {
        return especialidade;
    }
    public void setCrmv(String crmv) {
        this.crmv = crmv;
    }
    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    @Override
    public String getPerfil() {
        return "Veterinário";
    }

    @Override
    public int exibirMenu() {
        String[] opcoes = {
                "Registrar consulta",            // 0
                "Registrar vacina",              // 1
                "Registrar medicamento",         // 2
                "Registrar cirurgia",            // 3
                "Registrar tratamento",          // 4
                "Atualizar estado de saúde",     // 5
                "Ver histórico médico",          // 6
                "Emitir relatório de saúde",     // 7
                "Notificações",                  // 8
                "Sair"                           // 9
        };
        return mostrarMenu(opcoes);
    }

    @Override
    public boolean podeAprovarAdocao() {
        return false;
    }

    @Override
    public boolean podeAlterarDadosMedicos() {
        return true;
    }

    @Override
    public boolean podeGerenciarSistema() {
        return false;
    }

    @Override
    public String toString() {
        return "[" + getId() + "] " + getNome() + " (" + getPerfil() + ")"
                + " | CRMV: " + crmv + " | " + especialidade
                + (isAtivo() ? "" : " | INATIVO");
    }
}
