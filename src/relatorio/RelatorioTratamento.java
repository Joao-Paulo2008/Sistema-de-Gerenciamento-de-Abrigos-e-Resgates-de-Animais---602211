package relatorio;

import java.util.List;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;

public class RelatorioTratamento implements Relatorio {
    private final List<Animal> animais;

    public RelatorioTratamento(List<Animal> animais) {
        this.animais = animais;
    }

    @Override
    public String getTitulo() {
        return "Animais em tratamento";
    }

    @Override
    public String gerar() {
        StringBuilder lista = new StringBuilder();
        int total = 0;
        for (Animal a : animais) {
            if (a.getEstadoSaude() != EstadoSaude.saudavel) {
                total++;
                lista.append("  ").append(a).append("\n");
            }
        }
        return "Animais em tratamento: " + total + "\n\n"
                + (total == 0 ? "  (nenhum animal em tratamento)" : lista.toString());
    }
}
