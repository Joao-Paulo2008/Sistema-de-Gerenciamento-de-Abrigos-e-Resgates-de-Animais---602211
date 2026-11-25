package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;

public class Consulta extends RegistroSaude {
    private final String diagnostico;

    public Consulta(Animal animal, Veterinario veterinario, LocalDate data, String descricao, String diagnostico) {
        super(animal, veterinario, data, descricao);
        this.diagnostico = diagnostico;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    @Override
    public String getTipo() {
        return "Consulta";
    }

    @Override
    public String getDetalhes() {
        return "Diagnóstico: " + diagnostico;
    }
}
