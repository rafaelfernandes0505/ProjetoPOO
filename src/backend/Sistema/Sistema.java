package backend.Sistema;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import backend.colonias.Colonia;
import backend.gestores.Gestor;
import backend.habitantes.Habitante;
import backend.missoes.Descoberta;
import backend.missoes.EstadoMissao;
import backend.missoes.Missao;
import backend.Utilizadores.Utilizador;

public class Sistema {

    private ArrayList<Utilizador> utilizadores = new ArrayList<>();
    private ArrayList<Colonia> colonias = new ArrayList<>();
    private ArrayList<Missao> missoes = new ArrayList<>();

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

    public void listarUtilizadores() {
    if (utilizadores.isEmpty()) {
        System.out.println("Não existem utilizadores registados.");
        return;
    }

    for (int i = 0; i < utilizadores.size(); i++) {
        System.out.println((i + 1) + ". " + utilizadores.get(i));
    }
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
        Gestor g = m.getGestor();
        g.adicionarMissao(m);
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

    private ArrayList<Descoberta> descobertas = new ArrayList<>();

public ArrayList<Habitante> getHabitantes() {
    ArrayList<Habitante> lista = new ArrayList<>();
    for (Utilizador u : utilizadores) {
        if (u instanceof Habitante h) lista.add(h);
    }
    return lista;
}

public Utilizador procurarUtilizadorPorId(int id) {
    for (Utilizador u : utilizadores) {
        if (u.getId() == id) return u;
    }
    return null;
}

// false se for um gestor com missões (mantém a integridade dos dados)
public boolean removerUtilizador(Utilizador u) {
    if (u instanceof Gestor g && !g.getMissoes().isEmpty()) return false;
    if (u instanceof Habitante h) {
        h.getColonia().removerHabitante(h.getId());
        for (Missao m : missoes) m.removerParticipante(h);
    }
    return utilizadores.remove(u);
}

public void alterarEstadoMissao(Missao m, EstadoMissao novo) {
    boolean passaAConcluida = novo == EstadoMissao.CONCLUIDA
                              && m.getEstado() != EstadoMissao.CONCLUIDA;
    m.setEstado(novo);
    if (passaAConcluida) {
        Set<Colonia> envolvidas = new HashSet<>();
        for (Habitante h : m.getEquipa()) envolvidas.add(h.getColonia());
        for (Colonia c : envolvidas) c.incrementarMissoesConcluidas();
    }
}

public void adicionarDescoberta(Descoberta d) { descobertas.add(d); }
public ArrayList<Descoberta> getDescobertas() { return descobertas; }

public int contarDescobertas(Missao m) {
    int n = 0;
    for (Descoberta d : descobertas) if (d.getMissao() == m) n++;
    return n;
}

public int contarDescobertas(Habitante h) {
    int n = 0;
    for (Descoberta d : descobertas) if (d.getResponsavel() == h) n++;
    return n;
}
}