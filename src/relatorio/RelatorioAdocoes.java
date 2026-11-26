package relatorio;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import modelo.adocao.Adocao;
import modelo.animal.Animal;

public class RelatorioAdocoes implements Relatorio {
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private final List<Adocao> adocoes;
    private final List<Animal> animais;

    public RelatorioAdocoes(List<Adocao> adocoes, List<Animal> animais) {
        this.adocoes = adocoes;
        this.animais = animais;
    }

    @Override
    public String getTitulo() {
        return "Adoções";
    }

    @Override
    public String gerar() {
        int devolvidas = 0;
        for (Adocao a : adocoes) {
            if (!a.estaAtiva()) {
                devolvidas++;
            }
        }

        StringBuilder texto = new StringBuilder();
        texto.append("Adoções realizadas: ").append(adocoes.size()).append("\n");
        texto.append("  ainda ativas: ").append(adocoes.size() - devolvidas).append("\n");
        texto.append("  devolvidas: ").append(devolvidas).append("\n\n");
        texto.append("Taxa de adoção mensal:\n");

        if (adocoes.isEmpty()) {
            return texto.append("  (nenhuma adoção registrada)").toString();
        }

        Map<YearMonth, Integer> porMes = new TreeMap<>();
        for (Adocao a : adocoes) {
            YearMonth mes = YearMonth.from(a.getDataAdocao());
            Integer atual = porMes.get(mes);
            porMes.put(mes, atual == null ? 1 : atual + 1);
        }

        for (Map.Entry<YearMonth, Integer> e : porMes.entrySet()) {
            LocalDate fimDoMes = e.getKey().atEndOfMonth();
            int resgatadosAteLa = 0;
            for (Animal animal : animais) {
                if (!animal.getDataResgate().isAfter(fimDoMes)) {
                    resgatadosAteLa++;
                }
            }
            double taxa = resgatadosAteLa == 0 ? 0 : 100.0 * e.getValue() / resgatadosAteLa;
            texto.append(String.format("  %s: %d adoção(ões) de %d animais resgatados = %.1f%%%n",
                    e.getKey().format(MES), e.getValue(), resgatadosAteLa, taxa));
        }
        return texto.toString();
    }
}
