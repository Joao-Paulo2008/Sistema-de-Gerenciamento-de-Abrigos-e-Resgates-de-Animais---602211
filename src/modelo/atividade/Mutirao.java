package modelo.atividade;

import java.time.LocalDate;
import java.util.ArrayList;
public class Mutirao extends Atividade{
    private String areaLimpeza;
    private final ArrayList<String> materiaisNecessarios = new ArrayList<>();


    public Mutirao(String titulo, String descricao, LocalDate data, String local, int vagas, String areaLimpeza){
        super(titulo, descricao, data,local, vagas);
        this.areaLimpeza = areaLimpeza;
    }

    public String getAreaLimpeza(){
        return areaLimpeza;
    }
    public void setAreaLimpeza(String areaLimpeza){
        this.areaLimpeza = areaLimpeza;
    }

    public ArrayList<String> getMateriaisNecessarios() {
        return new ArrayList<>(materiaisNecessarios);
    }
    public void adicionarMaterial(String material){
        if (material != null && !material.isBlank()
                && !materiaisNecessarios.contains(material)) {
            materiaisNecessarios.add(material);
        }
    }
    public void removerMaterial(String material) {
        materiaisNecessarios.remove(material);
    }

    @Override
    public String getTipo() {
        return "Mutirão de limpeza";
    }
    @Override
    public String getDetalhes() {
        return "Área: " + areaLimpeza + " | Materiais: " + String.join(", ", materiaisNecessarios);
    }

}