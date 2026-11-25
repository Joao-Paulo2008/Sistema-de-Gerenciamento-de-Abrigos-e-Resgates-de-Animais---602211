package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;
import util.Constantes;

public class Medicamento extends RegistroSaude {
    private final String nome;
    private final String dosagem;
    private final LocalDate dataFim;

    public Medicamento(Animal animal, Veterinario veterinario, LocalDate data,
                       String nome, String dosagem, LocalDate dataFim) {
        super(animal, veterinario, data, nome);
        this.nome = nome;
        this.dosagem = dosagem;
        this.dataFim = dataFim;
    }

    public String getNome() {
        return nome;
    }
    public String getDosagem() {
        return dosagem;
    }
    public LocalDate getDataFim() {
        return dataFim;
    }

    public boolean emUso(LocalDate hoje) {
        return dataFim == null || !dataFim.isBefore(hoje);
    }

    @Override
    public String getTipo() {
        return "Medicamento";
    }

    @Override
    public String getDetalhes() {
        return "Dosagem: " + dosagem + (dataFim == null ? ""
                : " | até " + dataFim.format(Constantes.FORMATO_DATA));
    }
}
