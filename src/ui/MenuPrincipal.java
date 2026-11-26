package ui;

import excecao.AbrigoException;
import modelo.usuario.Administrador;
import modelo.usuario.Usuario;
import modelo.usuario.Veterinario;
import modelo.usuario.Voluntario;
import util.Constantes;

public class MenuPrincipal {
    private final Contexto ctx;

    public MenuPrincipal(Contexto ctx) {
        this.ctx = ctx;
    }

    public void exibir() {
        String[] opcoes = {
                "Entrar",                          // 0
                "Cadastrar-se como voluntário",    // 1
                "Cadastrar-se como veterinário",   // 2
                "Sair"                             // 3
        };
        int escolha;
        do {
            escolha = Entrada.menu(Constantes.NOME_ABRIGO, "Bem-vindo! O que deseja fazer?", opcoes);
            switch (escolha) {
                case 0:
                    Entrada.executar(this::entrar);
                    break;
                case 1:
                    Entrada.executar(this::cadastrarVoluntario);
                    break;
                case 2:
                    Entrada.executar(this::cadastrarVeterinario);
                    break;
                default:
                    break;
            }
        } while (escolha != 3 && escolha != -1);
        Entrada.mostrar("Até logo!");
    }

    private void entrar() throws AbrigoException {
        String email = Entrada.lerTextoObrigatorio("E-mail:");
        String senha = Entrada.lerSenha("Senha:");
        Usuario usuario = ctx.usuarios().autenticar(email, senha);
        abrirMenuDo(usuario);
    }

    private void abrirMenuDo(Usuario usuario) {
        if (usuario instanceof Administrador) {
            new MenuAdministrador(ctx, (Administrador) usuario).exibir();
        } else if (usuario instanceof Veterinario) {
            new MenuVeterinario(ctx, (Veterinario) usuario).exibir();
        } else if (usuario instanceof Voluntario) {
            new MenuVoluntario(ctx, (Voluntario) usuario).exibir();
        }
    }

    private void cadastrarVoluntario() throws AbrigoException {
        String nome = Entrada.lerTextoObrigatorio("Nome:");
        String email = Entrada.lerTextoObrigatorio("E-mail:");
        String telefone = Entrada.lerTextoObrigatorio("Telefone:");
        String senha = Entrada.lerSenha("Senha (mínimo " + Constantes.TAMANHO_MINIMO_SENHA + " caracteres):");
        String disponibilidade = Entrada.lerTextoObrigatorio("Disponibilidade (ex.: finais de semana):");

        Voluntario v = ctx.usuarios().cadastrarVoluntario(nome, email, telefone, senha, disponibilidade);
        Entrada.mostrar("Cadastro realizado, " + v.getNome() + "! Já pode entrar com o seu e-mail e senha.");
    }

    private void cadastrarVeterinario() throws AbrigoException {
        String nome = Entrada.lerTextoObrigatorio("Nome:");
        String email = Entrada.lerTextoObrigatorio("E-mail:");
        String telefone = Entrada.lerTextoObrigatorio("Telefone:");
        String senha = Entrada.lerSenha("Senha (mínimo " + Constantes.TAMANHO_MINIMO_SENHA + " caracteres):");
        String crmv = Entrada.lerTextoObrigatorio("CRMV:");
        String especialidade = Entrada.lerTextoObrigatorio("Especialidade:");

        Veterinario v = ctx.usuarios().cadastrarVeterinario(nome, email, telefone, senha, crmv, especialidade);
        Entrada.mostrar("Cadastro realizado, " + v.getNome() + "! Já pode entrar com o seu e-mail e senha.");
    }
}
