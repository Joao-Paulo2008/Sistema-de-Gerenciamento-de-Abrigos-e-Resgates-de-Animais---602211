package servico;

import excecao.AcessoNegadoException;
import modelo.usuario.Usuario;
import modelo.usuario.Veterinario;


public final class Permissoes {

    private Permissoes() { }

    public static void exigirGerenciamento(Usuario usuario, String acao) throws AcessoNegadoException {
        if (usuario == null || !usuario.podeGerenciarSistema()) {
            throw new AcessoNegadoException("Apenas administradores podem " + acao + ".");
        }
    }

    public static void exigirAprovacaoAdocao(Usuario usuario, String acao) throws AcessoNegadoException {
        if (usuario == null || !usuario.podeAprovarAdocao()) {
            throw new AcessoNegadoException("Apenas administradores podem " + acao + ".");
        }
    }

    public static Veterinario exigirVeterinario(Usuario usuario) throws AcessoNegadoException {
        if (usuario == null || !usuario.podeAlterarDadosMedicos() || !(usuario instanceof Veterinario)) {
            throw new AcessoNegadoException("Apenas veterinários podem alterar informações médicas.");
        }
        return (Veterinario) usuario;
    }

    public static void exigirAcessoMedico(Usuario usuario) throws AcessoNegadoException {
        if (usuario == null || !(usuario.podeAlterarDadosMedicos() || usuario.podeGerenciarSistema())) {
            throw new AcessoNegadoException("Apenas veterinários e administradores podem acessar dados médicos.");
        }
    }
}
