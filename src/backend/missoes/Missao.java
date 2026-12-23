package backend.missoes;

import java.util.ArrayList;

import backend.gestores.Gestor;
import backend.habitantes.Habitante;
import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;
import backend.colonias.Colonia;

public class Missao implements Serializable{
    private static final long serialVersionUID = 1L;
    private static int proximoId = 1;

    private final int id;
    private String designacao;
    private String objetivo;
    private ArrayList<Habitante> equipa;
    private Gestor gestor;
    private EstadoMissao estado;

    public Missao(String designacao, String objetivo, Gestor gestor) {
        this.id = proximoId++;
        this.designacao = designacao;
        this.objetivo = objetivo;
        this.gestor = gestor;
        this.equipa = new ArrayList<>();
        this.estado = EstadoMissao.PLANEADA;
        this.colonia = gestor.getColonia();
    }

    private final Colonia colonia;

    public Colonia getColonia() { return colonia; }

    public int getId() { return id; }

    public String getDesignacao() { return designacao; }
    public void setDesignacao(String designacao) { this.designacao = designacao; }

    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }

    public Gestor getGestor() { return gestor; }

    public ArrayList<Habitante> getEquipa() { return equipa; }

    public EstadoMissao getEstado() { return estado; }
    public void setEstado(EstadoMissao estado) { this.estado = estado; }

    public boolean adicionarParticipante(Habitante h) {
    if (h.getColonia() != colonia || equipa.contains(h)) {
        return false;
    }
    equipa.add(h);
    return true;
}

    public boolean removerParticipante(Habitante h) {
        return equipa.remove(h);
    }

    // chamado automaticamente pelo Java ao carregar cada missão
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();      // lê os atributos normalmente
            if (id >= proximoId) {
                proximoId = id + 1;      // o próximo ID fica acima deste
            }
}
}