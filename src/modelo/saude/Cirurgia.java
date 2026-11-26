package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;

public class Cirurgia extends RegistroSaude {
    private final String observacoes;

    public Cirurgia(Animal animal, Veterinario veterinario, LocalDate data, String descricao, String observacoes) {
        super(animal, veterinario, data, descricao);
        this.observacoes = observacoes;
    }

    public String getObservacoes() {
        return observacoes;
    }

    @Override
    public String getTipo() {
        return "Cirurgia";
    }

    @Override
    public String getDetalhes() {
        return "Obs.: " + observacoes;
    }
}
