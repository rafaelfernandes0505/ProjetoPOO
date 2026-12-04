package frontend.menus;

import backend.Sistema.Sistema;
import backend.Utilizadores.Utilizador;
import backend.colonias.Colonia;
import backend.gestores.*;
import backend.habitantes.*;
import backend.missoes.*;
import frontend.Leitor;

public class MenuAdministrador {

    private final Sistema sistema;
    private final Administrador administrador;

    public MenuAdministrador(Sistema sistema, Administrador administrador) {
        this.sistema = sistema;
        this.administrador = administrador;
    }

    public void iniciar() {
        boolean on = true;
        while (on) {
            System.out.println("\n=== Menu Administrador (" + administrador.getNome() + ") ===");
            System.out.println("1 - Adicionar habitante");
            System.out.println("2 - Remover habitante");
            System.out.println("3 - Adicionar gestor");
            System.out.println("4 - Remover gestor");
            System.out.println("5 - Criar colónia");
            System.out.println("6 - Listar colónias");
            System.out.println("7 - Ver habitantes de uma colónia");
            System.out.println("8 - Estatísticas globais");
            System.out.println("9 - Acompanhar missões");
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 9);
            switch (opcao) {
                case 1 -> adicionarHabitante();
                case 2 -> removerUtilizador(true);
                case 3 -> adicionarGestor();
                case 4 -> removerUtilizador(false);
                case 5 -> criarColonia();
                case 6 -> listarColonias();
                case 7 -> verHabitantesColonia();
                case 8 -> estatisticasGlobais();
                case 9 -> acompanharMissoes();
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    // ---------- Habitantes e Gestores ----------

    private void adicionarHabitante() {
        if (sistema.getColonias().isEmpty()) {
            System.out.println("ERRO: Crie primeiro uma colónia.");
            return;
        }

        System.out.println("\n1 - Cientista");
        System.out.println("2 - Engenheiro");
        System.out.println("3 - Explorador");
        System.out.println("0 - Cancelar");
        int tipo = Leitor.LeitorIntervalo("Tipo de habitante: ", 0, 3);
        if (tipo == 0) return;

        String nome = Leitor.LeitorString("Nome completo: ");
        String email = Leitor.LeitorString("Email institucional: ");
        if (sistema.procurarUtilizadorPorEmail(email) != null) {
            System.out.println("ERRO: Esse email já está em uso.");
            return;
        }
        String password = Leitor.LeitorString("Password: ");
        String profissao = Leitor.LeitorString("Profissão: ");

        Colonia colonia = escolherColonia();
        if (colonia == null) return;

        Habitante h = switch (tipo) {
            case 1 -> new Cientista(nome, email, password, profissao, colonia,
                    Leitor.LeitorString("Área científica principal: "));
            case 2 -> new Engenheiro(nome, email, password, profissao, colonia,
                    Leitor.LeitorString("Especialidade técnica: "));
            default -> new Explorador(nome, email, password, profissao, colonia);
        };

        if (sistema.adicionarUtilizador(h)) {
            colonia.adicionarHabitante(h);
            System.out.println("Habitante registado com o ID " + h.getId() + ".");
        } else {
            System.out.println("ERRO: Não foi possível registar o habitante.");
        }
    }

    private void adicionarGestor() {
        String nome = Leitor.LeitorString("Nome completo: ");
        String email = Leitor.LeitorString("Email: ");
        if (sistema.procurarUtilizadorPorEmail(email) != null) {
            System.out.println("ERRO: Esse email já está em uso.");
            return;
        }
        String password = Leitor.LeitorString("Password: ");

        Gestor g = new Gestor(nome, email, password);
        if (sistema.adicionarUtilizador(g)) {
            System.out.println("Gestor registado com o ID " + g.getId() + ".");
        }
    }

    // habitantes = true remove habitantes, false remove gestores
    private void removerUtilizador(boolean habitantes) {
        String tipo = habitantes ? "habitantes" : "gestores";

        System.out.println("\n--- Lista de " + tipo + " ---");
        boolean existe = false;
        for (Utilizador u : sistema.getUtilizadores()) {
            if ((habitantes && u instanceof Habitante) || (!habitantes && u instanceof Gestor)) {
                System.out.println(u);
                existe = true;
            }
        }
        if (!existe) {
            System.out.println("Não existem " + tipo + " registados.");
            return;
        }

        int id = Leitor.LeitorInt("ID a remover (0 para cancelar): ");
        if (id == 0) return;

        Utilizador u = sistema.procurarUtilizadorPorId(id);
        boolean tipoCerto = habitantes ? u instanceof Habitante : u instanceof Gestor;
        if (u == null || !tipoCerto) {
            System.out.println("ERRO: ID inválido.");
            return;
        }

        if (sistema.removerUtilizador(u)) {
            System.out.println("Removido com sucesso.");
        } else {
            System.out.println("ERRO: Este gestor ainda supervisiona missões e não pode ser removido.");
        }
    }

    // ---------- Colónias ----------

    private void criarColonia() {
        String nome = Leitor.LeitorString("Nome da colónia: ");
        String planeta = Leitor.LeitorString("Planeta: ");

        Colonia c = new Colonia(nome, planeta);
        if (sistema.adicionarColonia(c)) {
            System.out.println("Colónia criada com o ID " + c.getId() + ".");
        } else {
            System.out.println("ERRO: Já existe uma colónia com esse nome.");
        }
    }

    private void listarColonias() {
        if (sistema.getColonias().isEmpty()) {
            System.out.println("Não existem colónias registadas.");
            return;
        }
        System.out.println("\n--- Colónias ---");
        for (Colonia c : sistema.getColonias()) {
            System.out.println("[" + c.getId() + "] " + c.getNome()
                    + " | Planeta: " + c.getPlaneta()
                    + " | Habitantes: " + c.getHabitantes().size()
                    + " | Missões concluídas: " + c.getMissoesConcluidas());
        }
    }

    private void verHabitantesColonia() {
        Colonia c = escolherColonia();
        if (c == null) return;

        if (c.getHabitantes().isEmpty()) {
            System.out.println("Esta colónia não tem habitantes.");
            return;
        }
        System.out.println("\n--- Habitantes de " + c.getNome() + " ---");
        for (Habitante h : c.getHabitantes()) {
            System.out.println(h + " | " + h.getProfissao());
        }
    }

    // ---------- Estatísticas e missões ----------

    private void estatisticasGlobais() {
        int planeadas = 0, emCurso = 0, concluidas = 0;
        for (Missao m : sistema.getMissoes()) {
            switch (m.getEstado()) {
                case PLANEADA -> planeadas++;
                case EM_CURSO -> emCurso++;
                case CONCLUIDA -> concluidas++;
            }
        }

        int gestores = 0;
        for (Utilizador u : sistema.getUtilizadores()) {
            if (u instanceof Gestor) gestores++;
        }

        System.out.println("\n--- Estatísticas globais ---");
        System.out.println("Colónias: " + sistema.getColonias().size());
        System.out.println("Habitantes: " + sistema.getHabitantes().size());
        System.out.println("Gestores: " + gestores);
        System.out.println("Missões: " + sistema.getMissoes().size()
                + " (planeadas: " + planeadas + ", em curso: " + emCurso
                + ", concluídas: " + concluidas + ")");
        System.out.println("Descobertas registadas: " + sistema.getDescobertas().size());

        if (!sistema.getMissoes().isEmpty()) {
            double taxa = 100.0 * concluidas / sistema.getMissoes().size();
            System.out.printf("Taxa de conclusão das missões: %.1f%%%n", taxa);
        }

        System.out.println("\nPor colónia:");
        for (Colonia c : sistema.getColonias()) {
            System.out.println(" - " + c.getNome() + ": " + c.getHabitantes().size()
                    + " habitante(s), " + c.getMissoesConcluidas() + " missão(ões) concluída(s)");
        }
    }

    private void acompanharMissoes() {
        if (sistema.getMissoes().isEmpty()) {
            System.out.println("Não existem missões registadas.");
            return;
        }
        System.out.println("\n--- Missões ---");
        for (Missao m : sistema.getMissoes()) {
            System.out.println("[" + m.getId() + "] " + m.getDesignacao()
                    + " | Estado: " + m.getEstado()
                    + " | Gestor: " + m.getGestor().getNome()
                    + " | Equipa: " + m.getEquipa().size()
                    + " | Descobertas: " + sistema.contarDescobertas(m));
        }
    }

    // ---------- Auxiliares ----------

    private Colonia escolherColonia() {
        if (sistema.getColonias().isEmpty()) {
            System.out.println("Não existem colónias registadas.");
            return null;
        }
        listarColonias();
        int id = Leitor.LeitorInt("ID da colónia (0 para cancelar): ");
        if (id == 0) return null;

        Colonia c = sistema.procurarColoniaPorId(id);
        if (c == null) {
            System.out.println("ERRO: Colónia não encontrada.");
        }
        return c;
    }
}