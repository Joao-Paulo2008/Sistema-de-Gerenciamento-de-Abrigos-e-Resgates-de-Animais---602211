package relatorio;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import modelo.animal.Animal;
import modelo.saude.HistoricoMedico;
import modelo.saude.Medicamento;
import modelo.saude.RegistroSaude;
import modelo.saude.Vacina;

public class RelatorioSaudeAnimal implements Relatorio {
    private final Animal animal;
    private final HistoricoMedico historico;

    public RelatorioSaudeAnimal(Animal animal, HistoricoMedico historico) {
        this.animal = animal;
        this.historico = historico;
    }

    @Override
    public String getTitulo() {
        return "Relatório de saúde - " + animal.getNome();
    }

    @Override
    public String gerar() {
        StringBuilder texto = new StringBuilder();
        texto.append(animal).append("\n\n");

        List<RegistroSaude> registros = historico.getRegistros();
        texto.append("Histórico médico (").append(registros.size()).append(" registro(s)):\n");
        if (registros.isEmpty()) {
            texto.append("  (sem registros)\n");
        }
        for (RegistroSaude r : registros) {
            texto.append("  - ").append(r).append("\n");
        }

        LocalDate hoje = LocalDate.now();
        texto.append("\nMedicamentos em uso:\n");
        boolean algum = false;
        for (Medicamento m : historico.getMedicamentos()) {
            if (m.emUso(hoje)) {
                texto.append("  - ").append(m.getNome()).append(" (").append(m.getDosagem()).append(")\n");
                algum = true;
            }
        }
        if (!algum) {
            texto.append("  (nenhum)\n");
        }

        // só a aplicação mais recente de cada vacina conta para o reforço pendente
        Map<String, Vacina> ultimaPorVacina = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Vacina v : historico.getVacinas()) {
            Vacina atual = ultimaPorVacina.get(v.getNomeVacina());
            if (atual == null || !v.getData().isBefore(atual.getData())) {
                ultimaPorVacina.put(v.getNomeVacina(), v);
            }
        }

        texto.append("\nVacinas com reforço pendente:\n");
        algum = false;
        for (Vacina v : ultimaPorVacina.values()) {
            if (v.getProximaDose() != null && !v.getProximaDose().isBefore(hoje)) {
                texto.append("  - ").append(v.getNomeVacina()).append(": ").append(v.getDetalhes()).append("\n");
                algum = true;
            }
        }
        if (!algum) {
            texto.append("  (nenhuma)\n");
        }
        return texto.toString();
    }
}
