package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;
import util.Constantes;

public abstract class RegistroSaude {
    private static int proximoId = 1;

    private final int id;
    private final Animal animal;
    private final Veterinario veterinario;
    private final LocalDate data;
    private final String descricao;

    public RegistroSaude(Animal animal, Veterinario veterinario, LocalDate data, String descricao) {
        this.id = proximoId++;
        this.animal = animal;
        this.veterinario = veterinario;
        this.data = data;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }
    public Animal getAnimal() {
        return animal;
    }
    public Veterinario getVeterinario() {
        return veterinario;
    }
    public LocalDate getData() {
        return data;
    }
    public String getDescricao() {
        return descricao;
    }

    public abstract String getTipo();
    public abstract String getDetalhes();

    @Override
    public String toString() {
        String texto = data.format(Constantes.FORMATO_DATA) + " | " + getTipo() + " | " + descricao;
        String detalhes = getDetalhes();
        if (detalhes != null && !detalhes.isEmpty()) {
            texto += " | " + detalhes;
        }
        return texto + " | Dr(a). " + veterinario.getNome();
    }
}
