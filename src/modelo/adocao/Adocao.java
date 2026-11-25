package modelo.adocao;

import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.usuario.Usuario;
import util.Constantes;

public class Adocao {
    private static int proximoId = 1;

    private final int id;
    private final Animal animal;
    private final Adotante adotante;
    private final Usuario aprovadoPor;
    private final LocalDate dataAdocao;
    private Devolucao devolucao;

    public Adocao(Animal animal, Adotante adotante, Usuario aprovadoPor) {
        this.id = proximoId++;
        this.animal = animal;
        this.adotante = adotante;
        this.aprovadoPor = aprovadoPor;
        this.dataAdocao = LocalDate.now();
    }

    public int getId() {
        return id;
    }
    public Animal getAnimal() {
        return animal;
    }
    public Adotante getAdotante() {
        return adotante;
    }
    public Usuario getAprovadoPor() {
        return aprovadoPor;
    }
    public LocalDate getDataAdocao() {
        return dataAdocao;
    }
    public Devolucao getDevolucao() {
        return devolucao;
    }

    public boolean estaAtiva() {
        return devolucao == null;
    }

    public void registrarDevolucao(String motivo) {
        this.devolucao = new Devolucao(motivo);
    }

    @Override
    public String toString() {
        String texto = "[" + id + "] " + animal.getNome() + " -> " + adotante.getNome()
                + " | adotado em " + dataAdocao.format(Constantes.FORMATO_DATA)
                + " | aprovado por " + aprovadoPor.getNome();
        if (devolucao != null) {
            texto += " | DEVOLVIDO em " + devolucao.getData().format(Constantes.FORMATO_DATA)
                    + " (" + devolucao.getMotivo() + ")";
        }
        return texto;
    }
}
