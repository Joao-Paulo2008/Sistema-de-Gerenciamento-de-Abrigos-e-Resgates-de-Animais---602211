package  modelo.atividade;

import java.util.ArryaList;
import modelo.animal.Animal;
import java.time.LocalDate;

public class FeiraAdocao extends Atividade{
    private final ArrayList<Animal> animaisParticipantes = new ArrayList<>();

    public FeiraAdocao(String titulo, String descricao, LocalDate data, String local, int vagas){
        super(titulo, descricao, data, local, vagas);
    }

    public ArrayList<Animal> getAnimaisParticipantes() {
        return new ArrayList<>(animaisParticipantes);
    }
    public void adicionarAnimal(Animal animal) {
        if (!animaisParticipantes.contains(animal)) {
            animaisParticipantes.add(animal);
        }
    }

    public void removerAnimal(Animal animal) {
        animaisParticipantes.remove(animal);
    }

    @Override
    public String getTipo() {
        return "Feira de adoção";
    }

    @Override
    public String getDetalhes() {
        return "Animais na feira: " + animaisParticipantes.size();
    }
}