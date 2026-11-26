package repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class RepositorioEmMemoria<T> implements Repositorio<T> {
    private final Map<Integer, T> itens = new LinkedHashMap<>();
    private final Function<T, Integer> extratorId;

    public RepositorioEmMemoria(Function<T, Integer> extratorId) {
        this.extratorId = extratorId;
    }

    @Override
    public void salvar(T item) {
        itens.put(extratorId.apply(item), item);
    }

    @Override
    public T buscarPorId(int id) {
        return itens.get(id);
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(itens.values());
    }

    @Override
    public boolean remover(int id) {
        return itens.remove(id) != null;
    }
}
