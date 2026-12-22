package frontend.menus;

import java.util.ArrayList;

import backend.Sistema.Sistema;
import backend.gestores.Gestor;
import backend.habitantes.Habitante;
import backend.missoes.*;
import frontend.Leitor;

public class MenuGestor implements Menu {

    private final Sistema sistema;
    private final Gestor gestor;

    public MenuGestor(Sistema sistema, Gestor gestor) {
        this.sistema = sistema;
        this.gestor = gestor;
    }

    public void iniciar() {
        boolean on = true;
        while (on) {
            System.out.println("\n=== Menu Gestor ===");
            System.out.println("1 - Criar missão");
            System.out.println("2 - Acompanhar as minhas missões");
            System.out.println("3 - Ver detalhes de uma missão");
            System.out.println("4 - Adicionar participante");
            System.out.println("5 - Remover participante");
            System.out.println("6 - Alterar estado de uma missão");
            System.out.println("7 - Registar descoberta");
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 7);
            switch (opcao) {
                case 1 -> criarMissao();
                case 2 -> listarMissoes();
                case 3 -> verDetalhes();
                case 4 -> adicionarParticipante();
                case 5 -> removerParticipante();
                case 6 -> alterarEstado();
                case 7 -> registarDescoberta();
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    // ---------- Auxiliares ----------

    private boolean listarMissoes() {
        if (gestor.getMissoes().isEmpty()) {
            System.out.println("Ainda não tem missões.");
            return false;
        }
        System.out.println("\n--- As minhas missões ---");
        for (Missao m : gestor.getMissoes()) {
            System.out.println("[" + m.getId() + "] " + m.getDesignacao()
                    + " | Estado: " + m.getEstado()
                    + " | Equipa: " + m.getEquipa().size()
                    + " | Descobertas: " + sistema.getDescobertasDaMissao(m).size());
        }
        return true;
    }

    // só deixa escolher missões do próprio gestor
    private Missao escolherMissao() {
        if (!listarMissoes()) return null;

        int id = Leitor.LeitorInt("ID da missão: ");
        for (Missao m : gestor.getMissoes()) {
            if (m.getId() == id) return m;
        }
        System.out.println("ERRO: Missão não encontrada.");
        return null;
    }

    // ---------- Missões ----------

    private void criarMissao() {
        String designacao = Leitor.LeitorString("Designação: ");
        String objetivo = Leitor.LeitorString("Objetivo: ");

        Missao m = new Missao(designacao, objetivo, gestor);
        sistema.adicionarMissao(m);
        System.out.println("Missão criada (ID " + m.getId() + ", estado PLANEADA).");
    }

    private void verDetalhes() {
        Missao m = escolherMissao();
        if (m == null) return;

        System.out.println("\n--- Missão [" + m.getId() + "] " + m.getDesignacao() + " ---");
        System.out.println("Objetivo: " + m.getObjetivo());
        System.out.println("Estado: " + m.getEstado());

        System.out.println("Equipa:");
        if (m.getEquipa().isEmpty()) {
            System.out.println("  (sem participantes)");
        }
        for (Habitante h : m.getEquipa()) {
            System.out.println("  " + h + " | " + h.getClass().getSimpleName());
        }

        System.out.println("Descobertas:");
        ArrayList<Descoberta> descobertas = sistema.getDescobertasDaMissao(m);
        if (descobertas.isEmpty()) {
            System.out.println("  (nenhuma registada)");
        }
        for (Descoberta d : descobertas) {
            System.out.println("  " + d);
        }
    }

    private void alterarEstado() {
        Missao m = escolherMissao();
        if (m == null) return;

        System.out.println("Estado atual: " + m.getEstado());
        System.out.println("1 - EM_CURSO");
        System.out.println("2 - CONCLUIDA");
        System.out.println("0 - Cancelar");
        int opcao = Leitor.LeitorIntervalo("Novo estado: ", 0, 2);
        if (opcao == 0) return;

        EstadoMissao novo = (opcao == 1) ? EstadoMissao.EM_CURSO : EstadoMissao.CONCLUIDA;

        if (m.getEquipa().isEmpty()) {
            System.out.println("ERRO: A missão não tem participantes.");
            return;
        }

        if (sistema.alterarEstadoMissao(m, novo)) {
            System.out.println("Estado atualizado para " + novo + ".");
        } else {
            System.out.println("ERRO: O estado só pode avançar (PLANEADA -> EM_CURSO -> CONCLUIDA).");
        }
    }

    // ---------- Participantes ----------

    private void adicionarParticipante() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEstado() == EstadoMissao.CONCLUIDA) {
            System.out.println("ERRO: Não é possível alterar a equipa de uma missão concluída.");
            return;
        }

        ArrayList<Habitante> habitantes = sistema.getHabitantes();
        if (habitantes.isEmpty()) {
            System.out.println("Não existem habitantes registados.");
            return;
        }

        System.out.println("\n--- Habitantes ---");
        for (Habitante h : habitantes) {
            System.out.println(h + " | " + h.getClass().getSimpleName()
                    + " | Colónia: " + h.getNomeColonia());
        }

        int id = Leitor.LeitorInt("ID do habitante a adicionar (0 para cancelar): ");
        if (id == 0) return;

        for (Habitante h : habitantes) {
            if (h.getId() == id) {
                if (!h.temColonia()) {
                    System.out.println("ERRO: Este habitante ainda não tem colónia atribuída.");
                    return;
                }
                if (m.adicionarParticipante(h)) {
                    System.out.println(h.getNome() + " adicionado à missão.");
                } else {
                    System.out.println("ERRO: Esse habitante já faz parte da equipa.");
                }
                return;
            }
        }
        System.out.println("ERRO: Habitante não encontrado.");
    }

    private void removerParticipante() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEstado() == EstadoMissao.CONCLUIDA) {
            System.out.println("ERRO: Não é possível alterar a equipa de uma missão concluída.");
            return;
        }
        if (m.getEquipa().isEmpty()) {
            System.out.println("A equipa está vazia.");
            return;
        }

        System.out.println("\n--- Equipa ---");
        for (Habitante h : m.getEquipa()) {
            System.out.println(h);
        }

        int id = Leitor.LeitorInt("ID do participante a remover (0 para cancelar): ");
        if (id == 0) return;

        for (Habitante h : m.getEquipa()) {
            if (h.getId() == id) {
                m.removerParticipante(h);
                System.out.println(h.getNome() + " removido da missão.");
                return;
            }
        }
        System.out.println("ERRO: Esse habitante não faz parte da equipa.");
    }

    // ---------- Descobertas ----------

    private void registarDescoberta() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEstado() != EstadoMissao.EM_CURSO) {
            System.out.println("ERRO: Só é possível registar descobertas em missões EM_CURSO.");
            return;
        }

        System.out.println("\n--- Equipa ---");
        for (Habitante h : m.getEquipa()) {
            System.out.println(h);
        }

        int id = Leitor.LeitorInt("ID do habitante responsável (0 para cancelar): ");
        if (id == 0) return;

        Habitante responsavel = null;
        for (Habitante h : m.getEquipa()) {
            if (h.getId() == id) responsavel = h;
        }
        if (responsavel == null) {
            System.out.println("ERRO: Esse habitante não faz parte da equipa.");
            return;
        }

        String tipo = Leitor.LeitorString("Tipo de descoberta: ");
        var data = Leitor.LeitorData("Data (dd/MM/aaaa): ");
        String descricao = Leitor.LeitorString("Descrição: ");

        Descoberta d = new Descoberta(m, responsavel, tipo, data, descricao);
        sistema.adicionarDescoberta(d);
        System.out.println("Descoberta registada (ID " + d.getId() + ").");
    }
}