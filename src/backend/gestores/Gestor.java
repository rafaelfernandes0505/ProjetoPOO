package backend.gestores;

import java.util.ArrayList;

import backend.missoes.Missao;
import backend.Utilizadores.Utilizador;
import backend.colonias.Colonia;

public class Gestor extends Utilizador {
private static final long serialVersionUID = 1L;
    private ArrayList<Missao> missoes;
    private Colonia colonia;

    public Gestor(String nome, String email, String password,Colonia colonia) {
        super(nome, email, password);
        this.missoes = new ArrayList<>();
        this.colonia = colonia;
    }

    public void adicionarMissao(Missao m) {
        missoes.add(m);
    }

    public int getNumeroMissoes() {
        return missoes.size();
    }

    public ArrayList<Missao> getMissoes() {
        return missoes;
    }

    public Colonia getColonia(){
        return this.colonia;
    }
}