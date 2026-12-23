package backend.missoes;

import java.time.LocalDate;

import backend.habitantes.Habitante;
import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;

public class Descoberta implements Serializable{
    private static final long serialVersionUID = 1L;
    private static int proximoId = 1;

    private final int id;
    private final Missao missao;
    private final Habitante responsavel;
    private String tipo;
    private LocalDate data;
    private String descricao;

    public Descoberta(Missao missao, Habitante responsavel,
                      String tipo, LocalDate data, String descricao) {
        this.id = proximoId++;
        this.missao = missao;
        this.responsavel = responsavel;
        this.tipo = tipo;
        this.data = data;
        this.descricao = descricao;
    }
    // chamado automaticamente pelo Java ao carregar cada objeto
private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
            if (id >= proximoId) {
                proximoId = id + 1;
            }
}

    public int getId() { return id; }
    public Missao getMissao() { return missao; }
    public Habitante getResponsavel() { return responsavel; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    @Override
    public String toString() {
        return "[" + id + "] " + tipo + " | " + data + " | Missão: " + missao.getDesignacao()
                + " | Responsável: " + responsavel.getNome() + "\n     " + descricao;
    }
}