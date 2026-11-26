package repositorio;

import java.util.List;

public interface Repositorio<T> {
    void salvar(T item);

    T buscarPorId(int id);

    List<T> listarTodos();

    boolean remover(int id);
}
