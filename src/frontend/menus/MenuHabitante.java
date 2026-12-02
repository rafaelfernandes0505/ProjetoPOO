package frontend.menus;

import backend.Sistema.Sistema;
import backend.habitantes.Habitante;
import backend.missoes.EstadoMissao;
import backend.missoes.Missao;
import frontend.Leitor;

public abstract class MenuHabitante {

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
            System.out.println("0 - Logout");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 4);
            switch (opcao) {
                case 1 -> verDados();
                case 2 -> editarDados();
                case 3 -> verMissoes();
                case 4 -> verEstatisticas();
                case 0 -> { System.out.println("Sessão terminada."); on = false; }
            }
        }
    }

    private void verDados() {
        System.out.println("\n" + habitante);
        System.out.println("Profissão: " + habitante.getProfissao());
        System.out.println("Colónia: " + habitante.getColonia().getNome()
                + " (" + habitante.getColonia().getPlaneta() + ")");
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
                String novo = Leitor.LeitorString("Novo email: ");
                // evita duplicados: só aceita se ninguém (a não ser o próprio) usar este email
                Object existente = sistema.procurarUtilizadorPorEmail(novo);
                if (existente != null && existente != habitante) {
                    System.out.println("ERRO: Esse email já está em uso.");
                } else {
                    habitante.setEmail(novo);
                    System.out.println("Email atualizado.");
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

    private void verEstatisticas() {
        int participa = 0;
        int concluidas = 0;
        for (Missao m : sistema.getMissoes()) {
            if (m.getEquipa().contains(habitante)) {
                participa++;
                if (m.getEstado() == EstadoMissao.CONCLUIDA) {
                    concluidas++;
                }
            }
        }
        System.out.println("\n--- Estatísticas pessoais ---");
        System.out.println("Missões em que participa: " + participa);
        System.out.println("Missões realizadas (concluídas): " + concluidas);
        System.out.println("Descobertas registadas: (a implementar)");
    }
}