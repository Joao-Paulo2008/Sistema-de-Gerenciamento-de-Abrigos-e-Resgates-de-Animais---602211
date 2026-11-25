package servico;

import excecao.AbrigoException;
import excecao.AcessoNegadoException;
import excecao.AutenticacaoException;
import excecao.DadosInvalidosException;
import excecao.EntidadeNaoEncontradaException;
import java.util.ArrayList;
import java.util.List;
import modelo.usuario.Administrador;
import modelo.usuario.Usuario;
import modelo.usuario.Veterinario;
import modelo.usuario.Voluntario;
import repositorio.Repositorio;
import util.Validador;

public class UsuarioServico {
    private final Repositorio<Usuario> repositorio;

    public UsuarioServico(Repositorio<Usuario> repositorio) {
        this.repositorio = repositorio;
    }

    //  cadastro
    public Voluntario cadastrarVoluntario(String nome, String email, String telefone, String senha,
                                          String disponibilidade) throws DadosInvalidosException {
        validarBasico(nome, email, senha);
        Validador.exigirTexto(disponibilidade, "disponibilidade");
        Voluntario voluntario = new Voluntario(nome.trim(), email.trim(), telefone, senha, disponibilidade.trim());
        repositorio.salvar(voluntario);
        return voluntario;
    }

    public Veterinario cadastrarVeterinario(String nome, String email, String telefone, String senha,
                                            String crmv, String especialidade) throws DadosInvalidosException {
        validarBasico(nome, email, senha);
        Validador.exigirTexto(crmv, "CRMV");
        Validador.exigirTexto(especialidade, "especialidade");
        Veterinario veterinario = new Veterinario(nome.trim(), email.trim(), telefone, senha,
                crmv.trim(), especialidade.trim());
        repositorio.salvar(veterinario);
        return veterinario;
    }


    public Administrador cadastrarAdministrador(Usuario autor, String nome, String email, String telefone,
                                                String senha, String cargo) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "cadastrar administradores");
        return criarAdministrador(nome, email, telefone, senha, cargo);
    }


    public Administrador cadastrarAdministradorInicial(String nome, String email, String telefone,
                                                       String senha, String cargo) throws AbrigoException {
        for (Usuario u : repositorio.listarTodos()) {
            if (u instanceof Administrador) {
                throw new AcessoNegadoException("Já existe um administrador cadastrado.");
            }
        }
        return criarAdministrador(nome, email, telefone, senha, cargo);
    }

    private Administrador criarAdministrador(String nome, String email, String telefone, String senha,
                                             String cargo) throws DadosInvalidosException {
        validarBasico(nome, email, senha);
        Validador.exigirTexto(cargo, "cargo");
        Administrador admin = new Administrador(nome.trim(), email.trim(), telefone, senha, cargo.trim());
        repositorio.salvar(admin);
        return admin;
    }

    private void validarBasico(String nome, String email, String senha) throws DadosInvalidosException {
        Validador.exigirTexto(nome, "nome");
        Validador.exigirEmail(email);
        Validador.exigirSenha(senha);
        if (buscarPorEmail(email) != null) {
            throw new DadosInvalidosException("Já existe um usuário cadastrado com este e-mail.");
        }
    }

    //  login
    public Usuario autenticar(String email, String senha) throws AutenticacaoException {
        Usuario usuario = buscarPorEmail(email);
        if (usuario == null || !usuario.autenticar(senha)) {
            throw new AutenticacaoException("E-mail ou senha incorretos.");
        }
        if (!usuario.isAtivo()) {
            throw new AutenticacaoException("Este usuário está desativado. Procure um administrador.");
        }
        return usuario;
    }

    private Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Usuario u : repositorio.listarTodos()) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    //  consultas
    public Usuario buscarPorId(int id) throws EntidadeNaoEncontradaException {
        Usuario usuario = repositorio.buscarPorId(id);
        if (usuario == null) {
            throw new EntidadeNaoEncontradaException("Usuário " + id + " não encontrado.");
        }
        return usuario;
    }

    public Voluntario buscarVoluntarioPorId(int id) throws EntidadeNaoEncontradaException {
        Usuario usuario = buscarPorId(id);
        if (!(usuario instanceof Voluntario)) {
            throw new EntidadeNaoEncontradaException("O usuário " + id + " não é um voluntário.");
        }
        return (Voluntario) usuario;
    }

    public List<Usuario> listarTodos() {
        return repositorio.listarTodos();
    }

    public List<Voluntario> listarVoluntarios() {
        List<Voluntario> voluntarios = new ArrayList<>();
        for (Usuario u : repositorio.listarTodos()) {
            if (u instanceof Voluntario) {
                voluntarios.add((Voluntario) u);
            }
        }
        return voluntarios;
    }

    //  gerenciamento
    public void desativar(Usuario autor, int idUsuario) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "gerenciar usuários");
        Usuario alvo = buscarPorId(idUsuario);
        if (alvo == autor) {
            throw new AcessoNegadoException("Você não pode desativar a sua própria conta.");
        }
        alvo.desativar();
    }

    public void ativar(Usuario autor, int idUsuario) throws AbrigoException {
        Permissoes.exigirGerenciamento(autor, "gerenciar usuários");
        buscarPorId(idUsuario).ativar();
    }
}
