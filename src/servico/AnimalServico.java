package servico;

import excecao.AbrigoException;
import excecao.AnimalIndisponivelException;
import excecao.DadosInvalidosException;
import excecao.EntidadeNaoEncontradaException;
import excecao.RemocaoNaoPermitidaException;
import excecao.TratamentoCriticoException;
import java.util.ArrayList;
import java.util.List;
import modelo.adocao.Adocao;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.animal.Porte;
import modelo.animal.StatusAdocao;
import modelo.usuario.Usuario;
import modelo.usuario.Voluntario;
import notificacao.CentralNotificacoes;
import notificacao.TipoNotificacao;
import repositorio.Repositorio;
import util.Validador;

public class AnimalServico {
    private final Repositorio<Animal> animais;
    private final Repositorio<Adocao> adocoes;
    private final UsuarioServico usuarios;
    private final CentralNotificacoes central;

    public AnimalServico(Repositorio<Animal> animais, Repositorio<Adocao> adocoes,
                         UsuarioServico usuarios, CentralNotificacoes central) {
        this.animais = animais;
        this.adocoes = adocoes;
        this.usuarios = usuarios;
        this.central = central;
    }

    public Animal cadastrar(Usuario autor, String nome, String especie, String raca, int idade,
                            Porte porte, EstadoSaude estadoSaude) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "cadastrar animais");
        validar(nome, especie, raca, idade);

        Animal animal = new Animal(nome.trim(), especie.trim(), raca.trim(), idade, porte, estadoSaude);

        if (estadoSaude == EstadoSaude.critico) {
            animal.marcarComoIndisponivel();
        }
        animais.salvar(animal);
        central.publicar(TipoNotificacao.novo_animal,
                "Novo animal cadastrado: " + animal.getNome() + " (" + animal.getEspecie() + ").");
        return animal;
    }

    public void editar(Usuario autor, int id, String nome, String especie, String raca, int idade,
                       Porte porte) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "editar animais");
        validar(nome, especie, raca, idade);
        Animal animal = buscarPorId(id);
        animal.setNome(nome.trim());
        animal.setEspecie(especie.trim());
        animal.setRaca(raca.trim());
        animal.setIdade(idade);
        animal.setPorte(porte);
    }

    public void remover(Usuario autor, int id) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "remover animais");
        Animal animal = buscarPorId(id);


        boolean temHistoricoDeAdocao = animal.foiAdotado();
        for (Adocao adocao : adocoes.listarTodos()) {
            if (adocao.getAnimal() == animal) {
                temHistoricoDeAdocao = true;
            }
        }
        if (temHistoricoDeAdocao) {
            throw new RemocaoNaoPermitidaException("O animal " + animal.getNome()
                    + " tem adoção no histórico e não pode ser removido.");
        }

        for (Voluntario v : usuarios.listarVoluntarios()) {
            v.removerAnimal(animal);
        }
        animais.remover(id);
    }

    private void validar(String nome, String especie, String raca, int idade) throws DadosInvalidosException {
        Validador.exigirTexto(nome, "nome");
        Validador.exigirTexto(especie, "espécie");
        Validador.exigirTexto(raca, "raça");
        Validador.exigirIdade(idade);
    }

    // consultas
    public Animal buscarPorId(int id) throws EntidadeNaoEncontradaException {
        Animal animal = animais.buscarPorId(id);
        if (animal == null) {
            throw new EntidadeNaoEncontradaException("Animal " + id + " não encontrado.");
        }
        return animal;
    }

    public List<Animal> listarTodos() {
        return animais.listarTodos();
    }

    public List<Animal> listarDisponiveis() {
        List<Animal> disponiveis = new ArrayList<>();
        for (Animal a : animais.listarTodos()) {
            if (a.estaDisponivel()) {
                disponiveis.add(a);
            }
        }
        return disponiveis;
    }

    public List<Animal> buscar(String nome, String especie, Porte porte, StatusAdocao status) {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : animais.listarTodos()) {
            boolean combina = true;
            if (Validador.textoPreenchido(nome)
                    && !a.getNome().toLowerCase().contains(nome.trim().toLowerCase())) {
                combina = false;
            }
            if (Validador.textoPreenchido(especie) && !a.getEspecie().equalsIgnoreCase(especie.trim())) {
                combina = false;
            }
            if (porte != null && a.getPorte() != porte) {
                combina = false;
            }
            if (status != null && a.getStatusAdocao() != status) {
                combina = false;
            }
            if (combina) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    // status de adoção
    public void disponibilizar(Usuario autor, int id) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "disponibilizar animais para adoção");
        Animal animal = buscarPorId(id);
        // Regra 6: animal em tratamento crítico não pode ser disponibilizado
        if (animal.getEstadoSaude() == EstadoSaude.critico) {
            throw new TratamentoCriticoException("O animal " + animal.getNome()
                    + " está em tratamento crítico e não pode ser disponibilizado para adoção.");
        }
        if (animal.foiAdotado()) {
            throw new AnimalIndisponivelException("O animal " + animal.getNome() + " já foi adotado.");
        }
        animal.marcarComoDisponivel();
    }

    public void indisponibilizar(Usuario autor, int id) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "tornar animais indisponíveis");
        Animal animal = buscarPorId(id);
        if (animal.foiAdotado()) {
            throw new AnimalIndisponivelException("O animal " + animal.getNome() + " já foi adotado.");
        }
        animal.marcarComoIndisponivel();
    }

    // responsável (voluntário)
    public void atribuirResponsavel(Usuario autor, int idVoluntario, int idAnimal) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "atribuir responsáveis");
        Animal animal = buscarPorId(idAnimal);
        Voluntario voluntario = usuarios.buscarVoluntarioPorId(idVoluntario);

        if (!voluntario.isAtivo()) {
            throw new DadosInvalidosException("O voluntário " + voluntario.getNome() + " está inativo.");
        }
        if (animal.foiAdotado()) {
            throw new AnimalIndisponivelException("O animal " + animal.getNome() + " já foi adotado.");
        }
        // um animal tem só um responsável: tira dos demais antes de atribuir
        for (Voluntario v : usuarios.listarVoluntarios()) {
            v.removerAnimal(animal);
        }
        voluntario.adicionarAnimal(animal);
    }

    public void removerResponsavel(Usuario autor, int idAnimal) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "remover responsáveis");
        Animal animal = buscarPorId(idAnimal);
        for (Voluntario v : usuarios.listarVoluntarios()) {
            v.removerAnimal(animal);
        }
    }
}
