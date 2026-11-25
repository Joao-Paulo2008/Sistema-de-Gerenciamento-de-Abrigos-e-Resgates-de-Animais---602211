package modelo.adocao;

import java.time.LocalDate;

public class Devolucao {
    private final LocalDate data;
    private final String motivo;

    public Devolucao(String motivo) {
        this.data = LocalDate.now();
        this.motivo = motivo;
    }

    public LocalDate getData() {
        return data;
    }
    public String getMotivo() {
        return motivo;
    }
}
