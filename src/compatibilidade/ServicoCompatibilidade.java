package compatibilidade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.adocao.Adotante;
import modelo.adocao.TipoMoradia;
import modelo.animal.Animal;
import modelo.animal.Porte;


public class ServicoCompatibilidade {
    private final List<CriterioCompatibilidade> criterios = new ArrayList<>();

    public ServicoCompatibilidade() {
        criterios.add(new CriterioMoradia());
        criterios.add(new CriterioPreferencias());
        criterios.add(new CriterioHistorico());
    }

    public List<Sugestao> sugerirAdotantes(Animal animal, List<Adotante> adotantes) {
        List<Sugestao> sugestoes = new ArrayList<>();
        for (Adotante adotante : adotantes) {
            Sugestao sugestao = new Sugestao(adotante);
            for (CriterioCompatibilidade criterio : criterios) {
                sugestao.somar(criterio.getNome(), criterio.pontuar(adotante, animal));
            }
            sugestoes.add(sugestao);
        }
        sugestoes.sort((a, b) -> {
            if (a.getPontos() != b.getPontos()) {
                return b.getPontos() - a.getPontos();
            }
            return a.getAdotante().getNome().compareToIgnoreCase(b.getAdotante().getNome());
        });
        return sugestoes;
    }

    //  resultado
    public static class Sugestao {
        private final Adotante adotante;
        private final Map<String, Integer> detalhes = new LinkedHashMap<>();
        private int pontos;

        public Sugestao(Adotante adotante) {
            this.adotante = adotante;
        }

        void somar(String criterio, int valor) {
            detalhes.put(criterio, valor);
            pontos += valor;
        }

        public Adotante getAdotante() {
            return adotante;
        }
        public int getPontos() {
            return pontos;
        }

        @Override
        public String toString() {
            StringBuilder texto = new StringBuilder();
            texto.append(adotante.getNome()).append(" - ").append(pontos).append(" ponto(s)  (");
            boolean primeiro = true;
            for (Map.Entry<String, Integer> e : detalhes.entrySet()) {
                if (!primeiro) {
                    texto.append(", ");
                }
                texto.append(e.getKey()).append(": ").append(e.getValue() > 0 ? "+" : "").append(e.getValue());
                primeiro = false;
            }
            return texto.append(")").toString();
        }
    }

    //  critérios
    private static class CriterioMoradia implements CriterioCompatibilidade {
        @Override
        public String getNome() {
            return "moradia";
        }

        @Override
        public int pontuar(Adotante adotante, Animal animal) {
            TipoMoradia moradia = adotante.getTipoMoradia();
            Porte porte = animal.getPorte();
            if (moradia == TipoMoradia.casa_com_quintal) {
                return porte == Porte.grande ? 20 : 10;
            }
            if (moradia == TipoMoradia.casa_sem_quintal) {
                return porte == Porte.grande ? -5 : 5;
            }
            // apartamento
            if (porte == Porte.pequeno) {
                return 10;
            }
            return porte == Porte.medio ? 0 : -20;
        }
    }

    private static class CriterioPreferencias implements CriterioCompatibilidade {
        @Override
        public String getNome() {
            return "preferências";
        }

        @Override
        public int pontuar(Adotante adotante, Animal animal) {
            int pontos = 0;
            String especie = adotante.getPreferenciaEspecie();
            if (!especie.isEmpty()) {
                pontos += especie.equalsIgnoreCase(animal.getEspecie()) ? 30 : -30;
            }
            Porte porte = adotante.getPreferenciaPorte();
            if (porte != null) {
                pontos += porte == animal.getPorte() ? 20 : -10;
            }
            return pontos;
        }
    }

    private static class CriterioHistorico implements CriterioCompatibilidade {
        @Override
        public String getNome() {
            return "histórico";
        }

        @Override
        public int pontuar(Adotante adotante, Animal animal) {
            int bonus = Math.min(adotante.getAdocoesAnteriores() * 5, 15);
            return bonus - adotante.getDevolucoes() * 15;
        }
    }
}
