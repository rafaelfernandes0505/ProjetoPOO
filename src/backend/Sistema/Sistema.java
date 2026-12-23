package backend.Sistema;

import java.util.ArrayList;

import backend.Utilizadores.Utilizador;
import backend.colonias.Colonia;
import backend.gestores.Gestor;
import backend.habitantes.Habitante;
import backend.missoes.Descoberta;
import backend.missoes.EstadoMissao;
import backend.missoes.Missao;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.Comparator;




public class Sistema implements Serializable{

    private static final long serialVersionUID = 1L;

    private ArrayList<Utilizador> utilizadores = new ArrayList<>();
    private ArrayList<Colonia> colonias = new ArrayList<>();
    private ArrayList<Missao> missoes = new ArrayList<>();
    private ArrayList<Descoberta> descobertas = new ArrayList<>();

    // ---------- Persistência ----------

    public void guardar(String ficheiro) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ficheiro))) {
        out.writeObject(this);
        }
    }

    public static Sistema carregar(String ficheiro) throws IOException, ClassNotFoundException {
    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ficheiro))) {
        return (Sistema) in.readObject();
        }
    }

    // ---------- Utilizadores ----------

    public Utilizador autenticar(String email, String password) {
        for (Utilizador u : utilizadores) {
            if (u.getEmail().equalsIgnoreCase(email) && u.verificarPassword(password)) {
                return u;
            }
        }
        return null; // login falhou
    }

    public Utilizador procurarUtilizadorPorEmail(String email) {
        for (Utilizador u : utilizadores) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    public Utilizador procurarUtilizadorPorId(int id) {
        for (Utilizador u : utilizadores) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    

    // devolve false se o email já existir (evita duplicados)
    public boolean adicionarUtilizador(Utilizador u) {
        if (procurarUtilizadorPorEmail(u.getEmail()) != null) {
            return false;
        }
        utilizadores.add(u);
        return true;
    }

    public ArrayList<Utilizador> getUtilizadores() {
        return utilizadores;
    }

    public ArrayList<Habitante> getHabitantes() {
        ArrayList<Habitante> lista = new ArrayList<>();
        for (Utilizador u : utilizadores) {
            if (u instanceof Habitante h) lista.add(h);
        }
        return lista;
    }

    public ArrayList<Gestor> getGestores() {
        ArrayList<Gestor> lista = new ArrayList<>();
        for (Utilizador u : utilizadores) {
            if (u instanceof Gestor g) lista.add(g);
        }
        return lista;
    }

    // ---------- Habitantes ----------

    // regista o habitante no sistema (ainda sem colónia)
    public boolean adicionarHabitante(Habitante h) {
        return adicionarUtilizador(h);
    }
    // habitantes ordenados por descobertas (mais primeiro) e depois por nome
    public ArrayList<Habitante> getRankingHabitantes() {
     ArrayList<Habitante> ranking = getHabitantes(); // é uma lista nova, posso ordená-la
        ranking.sort(Comparator
            .comparingInt((Habitante h) -> contarDescobertas(h))
            .reversed()
            .thenComparing(Habitante::getNome));
        return ranking;
    }

    // atribui (ou muda) a colónia do habitante, mantendo os dois lados sincronizados
public boolean atribuirColonia(Habitante h, Colonia nova) {
    if (nova == null) return false;

    Colonia atual = h.getColonia();
    if (atual == nova) return false;

    if (atual != null) {
        atual.removerHabitante(h.getId());

        // sai das missões da colónia antiga que ainda não terminaram
        for (Missao m : missoes) {
            if (m.getEstado() != EstadoMissao.CONCLUIDA) {
                m.removerParticipante(h);
            }
        }
    }

    nova.adicionarHabitante(h);
    h.setColonia(nova);
    return true;
}

    // remove da colónia (se tiver), de todas as equipas e do sistema
    public boolean removerHabitante(Habitante h) {
        if (h.getColonia() != null) {
            h.getColonia().removerHabitante(h.getId());
        }
        for (Missao m : missoes) {
         if (m.getEstado() != EstadoMissao.CONCLUIDA) {
            m.removerParticipante(h);
         }
        }
        return utilizadores.remove(h);
    }

    // não deixa remover gestores que ainda têm missões associadas
    public boolean removerGestor(Gestor g) {
        if (g.getNumeroMissoes() > 0) return false;
        return utilizadores.remove(g);
    }

    // ---------- Colónias ----------

    public boolean adicionarColonia(Colonia c) {
        for (Colonia existente : colonias) {
            if (existente.getNome().equalsIgnoreCase(c.getNome())) {
                return false;
            }
        }
        colonias.add(c);
        return true;
    }

    public Colonia procurarColoniaPorId(int id) {
        for (Colonia c : colonias) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public ArrayList<Colonia> getColonias() {
        return colonias;
    }

    // ---------- Missões ----------

    public void adicionarMissao(Missao m) {
        missoes.add(m);
        m.getGestor().adicionarMissao(m);
    }

    public Missao procurarMissaoPorId(int id) {
        for (Missao m : missoes) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public ArrayList<Missao> getMissoes() {
        return missoes;
    }

    // só permite avançar: PLANEADA -> EM_CURSO -> CONCLUIDA
public boolean alterarEstadoMissao(Missao m, EstadoMissao novo) {
    EstadoMissao atual = m.getEstado();
    if (novo.ordinal() != atual.ordinal() + 1) return false;

    m.setEstado(novo);

    if (novo == EstadoMissao.CONCLUIDA) {
        m.getColonia().incrementarMissoesConcluidas();
    }
    return true;
}

    // ---------- Descobertas ----------

    public void adicionarDescoberta(Descoberta d) {
        descobertas.add(d);
    }

    public ArrayList<Descoberta> getDescobertas() {
        return descobertas;
    }

    public ArrayList<Descoberta> getDescobertasDaMissao(Missao m) {
        ArrayList<Descoberta> lista = new ArrayList<>();
        for (Descoberta d : descobertas) {
            if (d.getMissao() == m) {
                lista.add(d);
            }
        }
        return lista;
    }

    // ---------- Estatísticas ----------

    // missões em que o habitante participa (qualquer estado)
    public int contarMissoesParticipadas(Habitante h) {
        int n = 0;
        for (Missao m : missoes) {
            if (m.getEquipa().contains(h)) n++;
        }
        return n;
    }

    // missões em que participou e que já estão concluídas
    public int contarMissoesRealizadas(Habitante h) {
        int n = 0;
        for (Missao m : missoes) {
            if (m.getEstado() == EstadoMissao.CONCLUIDA && m.getEquipa().contains(h)) n++;
        }
        return n;
    }

    public int contarDescobertas(Habitante h) {
        int n = 0;
        for (Descoberta d : descobertas) {
            if (d.getResponsavel() == h) n++;
        }
        return n;
    }

    // devolve false se já existir outra colónia com esse nome
public boolean alterarNomeColonia(Colonia c, String novoNome) {
    for (Colonia existente : colonias) {
        if (existente != c && existente.getNome().equalsIgnoreCase(novoNome.trim())) {
            return false;
        }
    }
    c.setNome(novoNome);
    return true;
}

// só remove colónias sem habitantes, gestores e missões
public boolean removerColonia(Colonia c) {
    if (!c.getHabitantes().isEmpty()) return false;

    for (Gestor g : getGestores()) {
        if (g.getColonia() == c) return false;
    }
    for (Missao m : missoes) {
        if (m.getColonia() == c) return false;
    }
    return colonias.remove(c);
}
}