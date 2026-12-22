package frontend.menus;

import backend.Sistema.Sistema;
import backend.Utilizadores.Utilizador;
import backend.excecoes.DadosInvalidosException;
import backend.habitantes.Habitante;
import backend.missoes.Missao;
import frontend.Leitor;

public abstract class MenuHabitante implements Menu{

    protected final Sistema sistema;
    protected final Habitante habitante;

    protected MenuHabitante(Sistema sistema, Habitante habitante) {
        this.sistema = sistema;
        this.habitante = habitante;
    }

    // Cada subclasse indica o seu tipo (usado no título do menu)
    protected abstract String getTipo();

    // Cada subclasse pode acrescentar os seus dados específicos
    protected void mostrarDadosEspecificos() { }

    public void iniciar() {
        boolean on = true;
        while (on) {
            System.out.println("\n=== Menu " + getTipo() + " ===");
            System.out.println("1 - Ver os meus dados");
            System.out.println("2 - Editar os meus dados");
            System.out.println("3 - Ver as minhas missões");
            System.out.println("4 - Consultar estatísticas pessoais");
            System.out.println("5 - Ver ranking de descobertas");
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 5);
            switch (opcao) {
                case 1 -> verDados();
                case 2 -> editarDados();
                case 3 -> verMissoes();
                case 4 -> verEstatisticas();
                case 5 -> Ranking.mostrar(sistema);
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    private void verDados() {
        System.out.println("\n" + habitante);
        System.out.println("Profissão: " + habitante.getProfissao());

        if (habitante.temColonia()) {
            System.out.println("Colónia: " + habitante.getColonia().getNome()
                    + " (" + habitante.getColonia().getPlaneta() + ")");
        } else {
            System.out.println("Colónia: ainda sem colónia atribuída");
        }

        mostrarDadosEspecificos();
    }

    private void editarDados() {
        System.out.println("\n1 - Nome");
        System.out.println("2 - Email");
        System.out.println("3 - Password");
        System.out.println("0 - Cancelar");

        int opcao = Leitor.LeitorIntervalo("O que deseja alterar? ", 0, 3);
        switch (opcao) {
        case 1 -> {
            habitante.setNome(Leitor.LeitorString("Novo nome: "));
            System.out.println("Nome atualizado.");
            }
        case 2 -> {
            while(true){
                String novo = Leitor.LeitorString("Novo email: ");
                // evita duplicados: só aceita se ninguém (a não ser o próprio) usar este email
                Utilizador existente = sistema.procurarUtilizadorPorEmail(novo);
            if (existente != null && existente != habitante) {
                System.out.println("ERRO: Esse email já está em uso.");
            } else {
                try {
                    habitante.setEmail(novo);
                    System.out.println("Email atualizado.");
                    break;
                } catch (DadosInvalidosException e) {
                    System.out.println("ERRO: " + e.getMessage());
                }
            }
        }
    }
    case 3 -> {
        habitante.setPassword(Leitor.LeitorString("Nova password: "));
        System.out.println("Password atualizada.");
    }
    case 0 -> { }
}
    }

    private void verMissoes() {
        System.out.println("\n--- As minhas missões ---");
        boolean encontrou = false;
        for (Missao m : sistema.getMissoes()) {
            if (m.getEquipa().contains(habitante)) {
                System.out.println("[" + m.getId() + "] " + m.getDesignacao()
                        + " | Estado: " + m.getEstado());
                encontrou = true;
            }
        }
        if (!encontrou) {
            System.out.println("Não participa em nenhuma missão.");
        }
    }

    // o cálculo está no Sistema (back-end); o menu só mostra os valores
    private void verEstatisticas() {
        System.out.println("\n--- Estatísticas pessoais ---");
        System.out.println("Missões em que participa: " + sistema.contarMissoesParticipadas(habitante));
        System.out.println("Missões realizadas (concluídas): " + sistema.contarMissoesRealizadas(habitante));
        System.out.println("Descobertas registadas: " + sistema.contarDescobertas(habitante));
    }
}