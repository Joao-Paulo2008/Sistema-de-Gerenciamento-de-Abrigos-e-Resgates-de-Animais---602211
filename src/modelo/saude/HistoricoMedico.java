package modelo.saude;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.animal.Animal;

public class HistoricoMedico {
    private final Animal animal;
    private final List<RegistroSaude> registros = new ArrayList<>();

    public HistoricoMedico(Animal animal) {
        this.animal = animal;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void adicionar(RegistroSaude registro) {
        registros.add(registro);
    }

    public List<RegistroSaude> getRegistros() {
        return new ArrayList<>(registros);
    }

    public List<Vacina> getVacinas() {
        List<Vacina> vacinas = new ArrayList<>();
        for (RegistroSaude r : registros) {
            if (r instanceof Vacina) {
                vacinas.add((Vacina) r);
            }
        }
        return vacinas;
    }

    public List<Medicamento> getMedicamentos() {
        List<Medicamento> medicamentos = new ArrayList<>();
        for (RegistroSaude r : registros) {
            if (r instanceof Medicamento) {
                medicamentos.add((Medicamento) r);
            }
        }
        return medicamentos;
    }

    public boolean existeVacina(String nomeVacina, LocalDate data) {
        for (Vacina v : getVacinas()) {
            if (v.getNomeVacina().equalsIgnoreCase(nomeVacina) && v.getData().equals(data)) {
                return true;
            }
        }
        return false;
    }
}
