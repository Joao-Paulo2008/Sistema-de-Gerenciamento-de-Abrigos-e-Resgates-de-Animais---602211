package ui;

import compatibilidade.ServicoCompatibilidade;
import notificacao.CentralNotificacoes;
import servico.AdocaoServico;
import servico.AnimalServico;
import servico.AtividadeServico;
import servico.SaudeServico;
import servico.UsuarioServico;

public class Contexto {
    private final UsuarioServico usuarios;
    private final AnimalServico animais;
    private final AdocaoServico adocoes;
    private final SaudeServico saude;
    private final AtividadeServico atividades;
    private final CentralNotificacoes central;
    private final ServicoCompatibilidade compatibilidade;

    public Contexto(UsuarioServico usuarios, AnimalServico animais, AdocaoServico adocoes,
                    SaudeServico saude, AtividadeServico atividades, CentralNotificacoes central,
                    ServicoCompatibilidade compatibilidade) {
        this.usuarios = usuarios;
        this.animais = animais;
        this.adocoes = adocoes;
        this.saude = saude;
        this.atividades = atividades;
        this.central = central;
        this.compatibilidade = compatibilidade;
    }

    public UsuarioServico usuarios() {
        return usuarios;
    }
    public AnimalServico animais() {
        return animais;
    }
    public AdocaoServico adocoes() {
        return adocoes;
    }
    public SaudeServico saude() {
        return saude;
    }
    public AtividadeServico atividades() {
        return atividades;
    }
    public CentralNotificacoes central() {
        return central;
    }
    public ServicoCompatibilidade compatibilidade() {
        return compatibilidade;
    }
}
