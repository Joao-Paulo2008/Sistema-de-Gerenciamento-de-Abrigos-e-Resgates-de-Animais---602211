package relatorio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import modelo.animal.Animal;

public class RelatorioAnimais implements Relatorio {
    private final List<Animal> animais;

    public RelatorioAnimais(List<Animal> animais) {
        this.animais = animais;
    }

    @Override
    public String getTitulo() {
        return "Animais resgatados";
    }

    @Override
    public String gerar() {
        StringBuilder texto = new StringBuilder();
        texto.append("Total de animais resgatados: ").append(animais.size()).append("\n\n");
        texto.append("Espécies mais resgatadas:\n");

        if (animais.isEmpty()) {
            return texto.append("  (nenhum animal cadastrado)").toString();
        }

        Map<String, Integer> contagem = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Animal a : animais) {
            Integer atual = contagem.get(a.getEspecie());
            contagem.put(a.getEspecie(), atual == null ? 1 : atual + 1);
        }

        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(contagem.entrySet());
        ranking.sort((x, y) -> y.getValue() - x.getValue());

        int posicao = 1;
        for (Map.Entry<String, Integer> e : ranking) {
            double percentual = 100.0 * e.getValue() / animais.size();
            texto.append(String.format("  %dº %s: %d (%.1f%%)%n", posicao++, e.getKey(), e.getValue(), percentual));
        }
        return texto.toString();
    }
}
