package modelo.saude;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Veterinario;
import util.Constantes;

public class Tratamento extends RegistroSaude {
    private final LocalDate dataFimPrevista;

    public Tratamento(Animal animal, Veterinario veterinario, LocalDate data,
                      String descricao, LocalDate dataFimPrevista) {
        super(animal, veterinario, data, descricao);
        this.dataFimPrevista = dataFimPrevista;
    }

    public LocalDate getDataFimPrevista() {
        return dataFimPrevista;
    }

    @Override
    public String getTipo() {
        return "Tratamento";
    }

    @Override
    public String getDetalhes() {
        return dataFimPrevista == null ? "sem previsão de término"
                : "término previsto: " + dataFimPrevista.format(Constantes.FORMATO_DATA);
    }
}
