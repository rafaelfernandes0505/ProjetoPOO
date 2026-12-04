package frontend.menus;

import java.time.LocalDate;

import backend.Sistema.Sistema;
import backend.gestores.Gestor;
import backend.habitantes.Habitante;
import backend.missoes.Descoberta;
import backend.missoes.EstadoMissao;
import backend.missoes.Missao;
import frontend.Leitor;

public class MenuGestor {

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
            System.out.println("2 - Adicionar participante a missão");
            System.out.println("3 - Remover participante de missão");
            System.out.println("4 - Alterar estado de missão");
            System.out.println("5 - Registar descoberta");
            System.out.println("6 - Acompanhar missões");
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 6);
            switch (opcao) {
                case 1 -> criarMissao();
                case 2 -> adicionarParticipante();
                case 3 -> removerParticipante();
                case 4 -> alterarEstado();
                case 5 -> registarDescoberta();
                case 6 -> acompanharMissoes();
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    // ---------- Criar / gerir missões ----------

    private void criarMissao() {
        String designacao = Leitor.LeitorString("Designação: ");
        String objetivo = Leitor.LeitorString("Objetivo: ");

        Missao m = new Missao(designacao, objetivo, gestor);
        sistema.adicionarMissao(m);
        System.out.println("Missão criada com o ID " + m.getId() + " (estado: PLANEADA).");
    }

    private void adicionarParticipante() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEstado() == EstadoMissao.CONCLUIDA) {
            System.out.println("ERRO: Não é possível alterar a equipa de uma missão concluída.");
            return;
        }

        System.out.println("\n--- Habitantes disponíveis ---");
        boolean existe = false;
        for (Habitante h : sistema.getHabitantes()) {
            if (!m.getEquipa().contains(h)) {
                System.out.println(h + " | Colónia: " + h.getColonia().getNome());
                existe = true;
            }
        }
        if (!existe) {
            System.out.println("Não há habitantes disponíveis para adicionar.");
            return;
        }

        int id = Leitor.LeitorInt("ID do habitante a adicionar (0 para cancelar): ");
        if (id == 0) return;

        Habitante h = procurarHabitante(id);
        if (h == null) {
            System.out.println("ERRO: Habitante não encontrado.");
        } else if (m.adicionarParticipante(h)) {
            System.out.println(h.getNome() + " adicionado à missão.");
        } else {
            System.out.println("ERRO: Esse habitante já faz parte da equipa.");
        }
    }

    private void removerParticipante() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEquipa().isEmpty()) {
            System.out.println("A equipa desta missão está vazia.");
            return;
        }

        System.out.println("\n--- Equipa ---");
        for (Habitante h : m.getEquipa()) {
            System.out.println(h);
        }

        int id = Leitor.LeitorInt("ID do habitante a remover (0 para cancelar): ");
        if (id == 0) return;

        Habitante h = procurarHabitante(id);
        if (h != null && m.removerParticipante(h)) {
            System.out.println(h.getNome() + " removido da missão.");
        } else {
            System.out.println("ERRO: Esse habitante não faz parte da equipa.");
        }
    }

    private void alterarEstado() {
        Missao m = escolherMissao();
        if (m == null) return;

        System.out.println("Estado atual: " + m.getEstado());
        System.out.println("1 - PLANEADA");
        System.out.println("2 - EM_CURSO");
        System.out.println("3 - CONCLUIDA");
        System.out.println("0 - Cancelar");

        int opcao = Leitor.LeitorIntervalo("Novo estado: ", 0, 3);
        EstadoMissao novo = switch (opcao) {
            case 1 -> EstadoMissao.PLANEADA;
            case 2 -> EstadoMissao.EM_CURSO;
            case 3 -> EstadoMissao.CONCLUIDA;
            default -> null;
        };
        if (novo == null) return;

        if (m.getEstado() == EstadoMissao.CONCLUIDA) {
            System.out.println("ERRO: Uma missão concluída não pode mudar de estado.");
            return;
        }
        if (novo == EstadoMissao.CONCLUIDA && m.getEquipa().isEmpty()) {
            System.out.println("ERRO: Não é possível concluir uma missão sem equipa.");
            return;
        }

        sistema.alterarEstadoMissao(m, novo);
        System.out.println("Estado atualizado para " + novo + ".");
    }

    // ---------- Descobertas ----------

    private void registarDescoberta() {
        Missao m = escolherMissao();
        if (m == null) return;

        if (m.getEstado() != EstadoMissao.EM_CURSO) {
            System.out.println("ERRO: Só se podem registar descobertas em missões EM_CURSO.");
            return;
        }
        if (m.getEquipa().isEmpty()) {
            System.out.println("ERRO: A missão não tem equipa.");
            return;
        }

        System.out.println("\n--- Equipa ---");
        for (Habitante h : m.getEquipa()) {
            System.out.println(h);
        }

        int id = Leitor.LeitorInt("ID do habitante responsável (0 para cancelar): ");
        if (id == 0) return;

        Habitante responsavel = procurarHabitante(id);
        if (responsavel == null || !m.getEquipa().contains(responsavel)) {
            System.out.println("ERRO: Esse habitante não faz parte da equipa.");
            return;
        }

        String tipo = Leitor.LeitorString("Tipo de descoberta: ");
        LocalDate data = Leitor.LeitorData("Data ");
        String descricao = Leitor.LeitorString("Descrição: ");

        Descoberta d = new Descoberta(m, responsavel, tipo, data, descricao);
        sistema.adicionarDescoberta(d);
        System.out.println("Descoberta registada com o ID " + d.getId() + ".");
    }

    // ---------- Acompanhamento ----------

    private void acompanharMissoes() {
        if (gestor.getMissoes().isEmpty()) {
            System.out.println("Ainda não supervisiona nenhuma missão.");
            return;
        }

        System.out.println("\n--- Estado das minhas missões ---");
        for (Missao m : gestor.getMissoes()) {
            System.out.println("[" + m.getId() + "] " + m.getDesignacao()
                    + " | Estado: " + m.getEstado()
                    + " | Equipa: " + m.getEquipa().size() + " elemento(s)"
                    + " | Descobertas: " + sistema.contarDescobertas(m));
            System.out.println("     Objetivo: " + m.getObjetivo());
        }
        System.out.println("Total de missões supervisionadas: " + gestor.getNumeroMissoes());
    }

    // ---------- Auxiliares ----------

    // Mostra as missões do gestor e devolve a escolhida (null se cancelar/inválida)
    private Missao escolherMissao() {
        if (gestor.getMissoes().isEmpty()) {
            System.out.println("Ainda não tem missões.");
            return null;
        }

        System.out.println("\n--- As minhas missões ---");
        for (Missao m : gestor.getMissoes()) {
            System.out.println("[" + m.getId() + "] " + m.getDesignacao() + " | " + m.getEstado());
        }

        int id = Leitor.LeitorInt("ID da missão (0 para cancelar): ");
        if (id == 0) return null;

        for (Missao m : gestor.getMissoes()) {
            if (m.getId() == id) return m;
        }
        System.out.println("ERRO: Missão não encontrada (ou não é sua).");
        return null;
    }

    private Habitante procurarHabitante(int id) {
        for (Habitante h : sistema.getHabitantes()) {
            if (h.getId() == id) return h;
        }
        return null;
    }
}