package backend.habitantes;

import backend.colonias.Colonia;
import backend.Utilizadores.Utilizador;

public abstract class Habitante extends Utilizador {

    private static final long serialVersionUID = 1L;

    private String profissao;
    private Colonia colonia; // null enquanto não for atribuído a nenhuma colónia

    public Habitante(String nome, String email, String password, String profissao) {
        super(nome, email, password);
        this.profissao = profissao;
        this.colonia = null;
    }

    public String getProfissao() { return profissao; }
    public void setProfissao(String profissao) { this.profissao = profissao; }

    public Colonia getColonia() { return colonia; }
    public boolean temColonia() { return colonia != null; }

    // Usar através de Sistema.atribuirColonia(), que mantém colónia e habitante sincronizados
    public void setColonia(Colonia colonia) { this.colonia = colonia; }

    public String getNomeColonia() {
        return colonia != null ? colonia.getNome() : "Sem colónia";
    }
}