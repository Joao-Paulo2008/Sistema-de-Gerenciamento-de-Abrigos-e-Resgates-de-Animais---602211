package modelo.usuario;

import java.util.ArrayList;
import java.util.List;
import modelo.animal.Animal;

public class Voluntario extends Usuario {
    private String disponibilidade;
    private final List<Animal> animaisSobResponsabilidade = new ArrayList<>();

    public Voluntario(String nome, String email, String telefone, String senha, String disponibilidade) {
        super(nome, email, telefone, senha);
        this.disponibilidade = disponibilidade;
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }
    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    public List<Animal> getAnimaisSobResponsabilidade() {
        return new ArrayList<>(animaisSobResponsabilidade);
    }

    public boolean temAnimal(Animal animal) {
        return animaisSobResponsabilidade.contains(animal);
    }

    public void adicionarAnimal(Animal animal) {
        if (!animaisSobResponsabilidade.contains(animal)) {
            animaisSobResponsabilidade.add(animal);
        }
    }

    public void removerAnimal(Animal animal) {
        animaisSobResponsabilidade.remove(animal);
    }

    @Override
    public String getPerfil() {
        return "Voluntário";
    }

    @Override
    public int exibirMenu() {
        String[] opcoes = {
                "Ver animais disponíveis",    // 0
                "Solicitar adoção",           // 1
                "Candidatar-se a atividade",  // 2
                "Meus animais",               // 3
                "Meu histórico",              // 4
                "Notificações",               // 5
                "Sair"                        // 6
        };
        return mostrarMenu(opcoes);
    }

    @Override
    public boolean podeAprovarAdocao() {
        return false;
    }

    @Override
    public boolean podeAlterarDadosMedicos() {
        return false;
    }

    @Override
    public boolean podeGerenciarSistema() {
        return false;
    }

    @Override
    public String toString() {
        return "[" + getId() + "] " + getNome() + " (" + getPerfil() + ")"
                + " | disponibilidade: " + disponibilidade
                + " | animais: " + animaisSobResponsabilidade.size()
                + (isAtivo() ? "" : " | INATIVO");
    }
}
