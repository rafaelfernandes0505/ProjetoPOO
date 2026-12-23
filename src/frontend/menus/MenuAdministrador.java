package frontend.menus;

import java.util.ArrayList;

import backend.Sistema.Sistema;
import backend.Utilizadores.Utilizador;
import backend.colonias.Colonia;
import backend.gestores.*;
import backend.habitantes.*;
import backend.missoes.Missao;
import frontend.Leitor;
import backend.excecoes.DadosInvalidosException;

public class MenuAdministrador implements Menu {

    private final Sistema sistema;
    private final Administrador administrador;
    private static final String[] PLANETAS = { //Pedido a AI para verificar que tipo de planetas sao habitaveis segundo o solo rochoso e agua liquida
    "Marte",
    "Mercúrio",
    "Vénus",
    "Proxima Centauri b",
    "TRAPPIST-1e",
    "Kepler-186f",
    "Kepler-452b",
    "TOI-700 d",
    "Teegarden b"
    };

    public MenuAdministrador(Sistema sistema, Administrador administrador) {
        this.sistema = sistema;
        this.administrador = administrador;
    }

    public void iniciar() {
        boolean on = true;
        while (on) {
            System.out.println("\n=== Menu Administrador ===");
            System.out.println("1 - Criar colónia");
            System.out.println("2 - Listar colónias");
            System.out.println("3 - Adicionar habitante");
            System.out.println("4 - Remover habitante");
            System.out.println("5 - Adicionar gestor");
            System.out.println("6 - Remover gestor");
            System.out.println("7 - Listar utilizadores");
            System.out.println("8 - Estatísticas e progresso das missões");
            System.out.println("9 - Atribuir habitante a colónia");
            System.out.println("10 - Ver ranking de descobertas");
            System.out.println("11 - Editar nome de colónia");
            System.out.println("12 - Remover colónia");
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 12);
            switch (opcao) {
                case 1 -> criarColonia();
                case 2 -> listarColonias();
                case 3 -> adicionarHabitante();
                case 4 -> removerHabitante();
                case 5 -> adicionarGestor();
                case 6 -> removerGestor();
                case 7 -> listarUtilizadores();
                case 8 -> verEstatisticas();
                case 9 -> atribuirColonia();
                case 10 -> Ranking.mostrar(sistema);
                case 11 -> editarColonia();
                case 12 -> removerColonia();
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    // ---------- Colónias ----------

    private void criarColonia() {
    String nome = Leitor.LeitorString("Nome da colónia: ");

    System.out.println("\n--- Planetas disponíveis ---");
    for (int i = 0; i < PLANETAS.length; i++) {
        System.out.println((i + 1) + " - " + PLANETAS[i]);
    }
    System.out.println("0 - Cancelar");

    int opcao = Leitor.LeitorIntervalo("Planeta: ", 0, PLANETAS.length);
    if (opcao == 0) return;

    String planeta = PLANETAS[opcao - 1];

    if (sistema.adicionarColonia(new Colonia(nome, planeta))) {
        System.out.println("Colónia criada com sucesso.");
    } else {
        System.out.println("ERRO: Já existe uma colónia com esse nome.");
    }
}

private void editarColonia() {
    Colonia c = escolherColonia();
    if (c == null) return;

    String nome = Leitor.LeitorString("Novo nome: ");
    if (sistema.alterarNomeColonia(c, nome)) {
        System.out.println("Nome atualizado.");
    } else {
        System.out.println("ERRO: Já existe uma colónia com esse nome.");
    }
}

private void removerColonia() {
    Colonia c = escolherColonia();
    if (c == null) return;

    if (!Leitor.LeitorConfirmacao("Remover " + c.getNome() + "?")) return;

    if (sistema.removerColonia(c)) {
        System.out.println("Colónia removida.");
    } else {
        System.out.println("ERRO: A colónia ainda tem habitantes, gestores ou missões.");
    }
}

    private boolean listarColonias() {
        ArrayList<Colonia> colonias = sistema.getColonias();
        if (colonias.isEmpty()) {
            System.out.println("Não existem colónias registadas.");
            return false;
        }
        System.out.println("\n--- Colónias ---");
        for (Colonia c : colonias) {
            System.out.println("[" + c.getId() + "] " + c.getNome()
                    + " | Planeta: " + c.getPlaneta()
                    + " | Habitantes: " + c.getHabitantes().size()
                    + " | Missões concluídas: " + c.getMissoesConcluidas());
        }
        return true;
    }

    // devolve null se não houver colónias ou se o ID for inválido
    private Colonia escolherColonia() {
        if (!listarColonias()) return null;
        
        System.out.println("0 para cancelar");
        int id = Leitor.LeitorInt("ID da colónia: ");
        if(id == 0) return null;
        Colonia c = sistema.procurarColoniaPorId(id);
        if (c == null) {
            System.out.println("ERRO: Colónia não encontrada.");
        }
        return c;
    }

    // ---------- Habitantes ----------

    private void adicionarHabitante() {
        System.out.println("\n1 - Cientista");
        System.out.println("2 - Engenheiro");
        System.out.println("3 - Explorador");
        System.out.println("0 - Cancelar");
        int tipo = Leitor.LeitorIntervalo("Tipo de habitante: ", 0, 3);
        if (tipo == 0) return;

        String nome = Leitor.LeitorString("Nome completo: ");
        String email = Leitor.LeitorString("Email: ");
        if (sistema.procurarUtilizadorPorEmail(email) != null) {
            System.out.println("ERRO: Esse email já está em uso.");
            return;
        }
        String password = Leitor.LeitorString("Password: ");

       try {
    Habitante h = switch (tipo) {
        case 1 -> new Cientista(nome, email, password,
                Leitor.LeitorString("Área científica: "));
        case 2 -> new Engenheiro(nome, email, password,
                Leitor.LeitorString("Especialidade técnica: "));
        default -> new Explorador(nome, email, password);
    };

    if (sistema.adicionarHabitante(h)) {
        System.out.println("Habitante adicionado (ID " + h.getId()
                + "). Atribua-lhe uma colónia na opção 9.");
    } else {
        System.out.println("ERRO: Não foi possível adicionar o habitante.");
    }
    } catch (DadosInvalidosException e) {
    System.out.println("ERRO: " + e.getMessage());
        }


}
    private void listarUtilizadores() {
    for (Utilizador u : sistema.getUtilizadores()) {
        System.out.println(u);
    }
}
    private void removerHabitante() {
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

        int id = Leitor.LeitorInt("ID do habitante a remover (0 para cancelar): ");
        if (id == 0) return;

        Utilizador u = sistema.procurarUtilizadorPorId(id);
        if (!(u instanceof Habitante h)) {
            System.out.println("ERRO: Habitante não encontrado.");
            return;
        }

        if (Leitor.LeitorConfirmacao("Remover " + h.getNome() + "?")) {
            sistema.removerHabitante(h);
            System.out.println("Habitante removido.");
        }
    }

    private void atribuirColonia() {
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

        int id = Leitor.LeitorInt("ID do habitante (0 para cancelar): ");
        if (id == 0) return;

        Utilizador u = sistema.procurarUtilizadorPorId(id);
        if (!(u instanceof Habitante h)) {
            System.out.println("ERRO: Habitante não encontrado.");
            return;
        }

        Colonia colonia = escolherColonia();
        if (colonia == null) return;

        if (sistema.atribuirColonia(h, colonia)) {
            System.out.println(h.getNome() + " atribuído à colónia " + colonia.getNome() + ".");
        } else {
            System.out.println("ERRO: O habitante já pertence a essa colónia.");
        }
    }

    // ---------- Gestores ----------

    private void adicionarGestor() {
    Colonia colonia = escolherColonia();
    if (colonia == null) return; // sem colónia não há gestor

    String nome = Leitor.LeitorString("Nome completo: ");
    String email = Leitor.LeitorString("Email: ");
    if (sistema.procurarUtilizadorPorEmail(email) != null) {
        System.out.println("ERRO: Esse email já está em uso.");
        return;
    }
    String password = Leitor.LeitorString("Password: ");

    try {
        Gestor g = new Gestor(nome, email, password, colonia);
        sistema.adicionarUtilizador(g);
        System.out.println("Gestor adicionado com sucesso (ID " + g.getId() + ").");
    } catch (DadosInvalidosException e) {
        System.out.println("ERRO: " + e.getMessage());
    }
}

    private void removerGestor() {
        ArrayList<Gestor> gestores = sistema.getGestores();
        if (gestores.isEmpty()) {
            System.out.println("Não existem gestores registados.");
            return;
        }

        System.out.println("\n--- Gestores ---");
        for (Gestor g : gestores) {
            System.out.println(g + " | Missões: " + g.getNumeroMissoes());
        }

        int id = Leitor.LeitorInt("ID do gestor a remover (0 para cancelar): ");
        if (id == 0) return;

        Utilizador u = sistema.procurarUtilizadorPorId(id);
        if (!(u instanceof Gestor g)) {
            System.out.println("ERRO: Gestor não encontrado.");
            return;
        }

        if (!Leitor.LeitorConfirmacao("Remover " + g.getNome() + "?")) return;

        if (sistema.removerGestor(g)) {
            System.out.println("Gestor removido.");
        } else {
            System.out.println("ERRO: Este gestor ainda supervisiona missões e não pode ser removido.");
        }
    }

    // ---------- Estatísticas ----------

    private void verEstatisticas() {
        listarColonias();

        int planeadas = 0, emCurso = 0, concluidas = 0;
        System.out.println("\n--- Missões ---");
        if (sistema.getMissoes().isEmpty()) {
            System.out.println("Não existem missões registadas.");
        }
        for (Missao m : sistema.getMissoes()) {
            switch (m.getEstado()) {
                case PLANEADA -> planeadas++;
                case EM_CURSO -> emCurso++;
                case CONCLUIDA -> concluidas++;
            }
            System.out.println("[" + m.getId() + "] " + m.getDesignacao()
                    + " | Estado: " + m.getEstado()
                    + " | Gestor: " + m.getGestor().getNome()
                    + " | Equipa: " + m.getEquipa().size()
                    + " | Descobertas: " + sistema.getDescobertasDaMissao(m).size());
        }

        System.out.println("\n--- Resumo ---");
        System.out.println("Planeadas: " + planeadas + " | Em curso: " + emCurso
                + " | Concluídas: " + concluidas);
        System.out.println("Total de descobertas: " + sistema.getDescobertas().size());
    }
}