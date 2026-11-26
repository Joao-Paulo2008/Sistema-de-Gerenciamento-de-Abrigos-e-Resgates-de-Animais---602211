package ui;

import excecao.AbrigoException;
import java.time.LocalDate;
import modelo.animal.Animal;
import modelo.animal.EstadoSaude;
import modelo.saude.HistoricoMedico;
import modelo.usuario.Veterinario;

public class MenuVeterinario {
    private final Contexto ctx;
    private final Veterinario vet;

    public MenuVeterinario(Contexto ctx, Veterinario vet) {
        this.ctx = ctx;
        this.vet = vet;
    }

    public void exibir() {
        int escolha;
        do {
            escolha = vet.exibirMenu();
            switch (escolha) {
                case 0:
                    Entrada.executar(this::registrarConsulta);
                    break;
                case 1:
                    Entrada.executar(this::registrarVacina);
                    break;
                case 2:
                    Entrada.executar(this::registrarMedicamento);
                    break;
                case 3:
                    Entrada.executar(this::registrarCirurgia);
                    break;
                case 4:
                    Entrada.executar(this::registrarTratamento);
                    break;
                case 5:
                    Entrada.executar(this::atualizarEstadoSaude);
                    break;
                case 6:
                    Entrada.executar(this::verHistorico);
                    break;
                case 7:
                    Entrada.executar(this::emitirRelatorio);
                    break;
                case 8:
                    Entrada.executar(() -> TelasComuns.verNotificacoes(ctx));
                    break;
                default:
                    break;
            }
        } while (escolha != 9 && escolha != -1);
    }

    private Animal escolherAnimal() throws AbrigoException {
        return Entrada.lerItem("Animal:", ctx.animais().listarTodos());
    }

    private void registrarConsulta() throws AbrigoException {
        Animal animal = escolherAnimal();
        LocalDate data = Entrada.lerDataOpcional("Data da consulta");
        String motivo = Entrada.lerTextoObrigatorio("Motivo da consulta:");
        String diagnostico = Entrada.lerTextoObrigatorio("Diagnóstico:");
        ctx.saude().registrarConsulta(vet, animal.getId(), data, motivo, diagnostico);
        Entrada.mostrar("Consulta registrada para " + animal.getNome() + ".");
    }

    private void registrarVacina() throws AbrigoException {
        Animal animal = escolherAnimal();
        LocalDate data = Entrada.lerDataOpcional("Data da aplicação");
        String vacina = Entrada.lerTextoObrigatorio("Nome da vacina:");
        LocalDate proxima = Entrada.lerDataOpcional("Data da próxima dose");
        ctx.saude().registrarVacina(vet, animal.getId(), data, vacina, proxima);
        Entrada.mostrar("Vacina registrada para " + animal.getNome() + ".");
    }

    private void registrarMedicamento() throws AbrigoException {
        Animal animal = escolherAnimal();
        LocalDate data = Entrada.lerDataOpcional("Data de início");
        String nome = Entrada.lerTextoObrigatorio("Medicamento:");
        String dosagem = Entrada.lerTextoObrigatorio("Dosagem:");
        LocalDate fim = Entrada.lerDataOpcional("Data de término");
        ctx.saude().registrarMedicamento(vet, animal.getId(), data, nome, dosagem, fim);
        Entrada.mostrar("Medicamento registrado para " + animal.getNome() + ".");
    }

    private void registrarCirurgia() throws AbrigoException {
        Animal animal = escolherAnimal();
        LocalDate data = Entrada.lerDataOpcional("Data da cirurgia");
        String procedimento = Entrada.lerTextoObrigatorio("Procedimento realizado:");
        String observacoes = Entrada.lerTexto("Observações (opcional):");
        ctx.saude().registrarCirurgia(vet, animal.getId(), data, procedimento, observacoes);
        Entrada.mostrar("Cirurgia registrada para " + animal.getNome() + ".");
    }

    private void registrarTratamento() throws AbrigoException {
        Animal animal = escolherAnimal();
        LocalDate data = Entrada.lerDataOpcional("Data de início");
        String descricao = Entrada.lerTextoObrigatorio("Descrição do tratamento:");
        LocalDate fim = Entrada.lerDataOpcional("Término previsto");
        ctx.saude().registrarTratamento(vet, animal.getId(), data, descricao, fim);
        Entrada.mostrar("Tratamento registrado para " + animal.getNome() + ".");
    }

    private void atualizarEstadoSaude() throws AbrigoException {
        Animal animal = escolherAnimal();
        EstadoSaude novo = Entrada.lerOpcao("Novo estado de saúde de " + animal.getNome() + ":",
                EstadoSaude.values());
        ctx.saude().atualizarEstadoSaude(vet, animal.getId(), novo);
        Entrada.mostrar("Estado de saúde atualizado: " + animal);
    }

    private void verHistorico() throws AbrigoException {
        Animal animal = escolherAnimal();
        HistoricoMedico historico = ctx.saude().consultarHistorico(vet, animal.getId());
        Entrada.mostrarLista("Histórico médico de " + animal.getNome(), historico.getRegistros(),
                "Nenhum registro médico para " + animal.getNome() + ".");
    }

    private void emitirRelatorio() throws AbrigoException {
        Animal animal = escolherAnimal();
        String relatorio = ctx.saude().emitirRelatorioSaude(vet, animal.getId());
        Entrada.mostrarTexto("Relatório de saúde - " + animal.getNome(), relatorio);
    }
}
