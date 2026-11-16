package modelo.atividade;
import java.time.LocalDate;

public class CampanhaVacinacao extends Atividade{
    private String vacina;
    private String especieAlvo;

    public CampanhaVacinacao(String titulo, String descricao, LocalDate data, String local, int vagas, String vacina, String especieAlvo){
        super(titulo, descricao, data, local, vagas);
        this.vacina = vacina;
        this.especieAlvo = especieAlvo;
    }
    public String getVacina(){
        return vacina;
    }
    public String getEspecieAlvo() {
        return especieAlvo;
    }

    public void setVacina(String vacina) {
        this.vacina = vacina;
    }
    public void setEspecieAlvo(String especieAlvo) {
        this.especieAlvo = especieAlvo;
    }

    @Override
    public String getTipo() {
        return "Campanha de vacinação";
    }

    @Override
    public String getDetalhes() {
        return "Vacina: " + vacina + " | Espécie alvo: " + especieAlvo;
    }

}

