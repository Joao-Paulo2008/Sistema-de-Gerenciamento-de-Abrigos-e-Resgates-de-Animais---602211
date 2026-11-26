package relatorio;

import java.util.List;
import modelo.usuario.Voluntario;

public class RelatorioVoluntarios implements Relatorio {
    private final List<Voluntario> voluntarios;

    public RelatorioVoluntarios(List<Voluntario> voluntarios) {
        this.voluntarios = voluntarios;
    }

    @Override
    public String getTitulo() {
        return "Voluntários ativos";
    }

    @Override
    public String gerar() {
        StringBuilder lista = new StringBuilder();
        int ativos = 0;
        for (Voluntario v : voluntarios) {
            if (v.isAtivo()) {
                ativos++;
                lista.append("  - ").append(v.getNome())
                        .append(" (animais: ").append(v.getAnimaisSobResponsabilidade().size()).append(")\n");
            }
        }
        String cabecalho = "Voluntários ativos: " + ativos + " de " + voluntarios.size() + " cadastrados\n\n";
        return cabecalho + (ativos == 0 ? "  (nenhum voluntário ativo)" : lista.toString());
    }
}
