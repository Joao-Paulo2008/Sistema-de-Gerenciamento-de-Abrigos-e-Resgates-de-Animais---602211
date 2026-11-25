package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;
import util.Constantes;

public class Vacina extends RegistroSaude {
    private final String nomeVacina;
    private final LocalDate proximaDose;

    public Vacina(Animal animal, Veterinario veterinario, LocalDate data, String nomeVacina, LocalDate proximaDose) {
        super(animal, veterinario, data, nomeVacina);
        this.nomeVacina = nomeVacina;
        this.proximaDose = proximaDose;
    }

    public String getNomeVacina() {
        return nomeVacina;
    }
    public LocalDate getProximaDose() {
        return proximaDose;
    }

    public boolean venceAte(int dias, LocalDate hoje) {
        return proximaDose != null && !proximaDose.isAfter(hoje.plusDays(dias));
    }

    public boolean estaAtrasada(LocalDate hoje) {
        return proximaDose != null && proximaDose.isBefore(hoje);
    }

    @Override
    public String getTipo() {
        return "Vacina";
    }

    @Override
    public String getDetalhes() {
        return proximaDose == null ? "sem reforço"
                : "próxima dose: " + proximaDose.format(Constantes.FORMATO_DATA);
    }
}
