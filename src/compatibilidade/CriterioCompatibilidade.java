package compatibilidade;

import modelo.adocao.Adotante;
import modelo.animal.Animal;

public interface CriterioCompatibilidade {
    String getNome();

    int pontuar(Adotante adotante, Animal animal);
}
