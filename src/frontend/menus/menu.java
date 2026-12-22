package frontend.menus;

import frontend.Leitor;
import backend.Sistema.Sistema;
import backend.Utilizadores.Utilizador;
import backend.gestores.*;
import backend.habitantes.*;
import java.io.IOException;

public class menu {

    private static final int MAX_TENTATIVAS = 3;

    // Variáveis
    private final Sistema sistema;

    // Construtor
    public menu(Sistema sistema) {
        this.sistema = sistema;
    }

    public void iniciarMenu() {
        boolean on = true;
        while (on) {
            System.out.println("\n=== Bem-vindo ===");
            System.out.println("1 - Fazer login");
            System.out.println("0 - Sair");

            int opcao = Leitor.LeitorIntervalo("Selecione uma opção: ", 0, 1);
            switch (opcao) {
                case 1:
                    fazerlogin();
                    break;
                case 0:
                    try {
                        sistema.guardar("dados.dat");
                        System.out.println("Dados guardados.");
                        }
                    catch (IOException e) {
                            System.out.println("ERRO ao guardar: " + e.getMessage());
                        }
                    System.out.println("A sair...");
                    on = false;
                    break;
            }
        }
    }

    private void fazerlogin() {
        for (int t = 1; t <= MAX_TENTATIVAS; t++) {
            String email = Leitor.LeitorString("Email: ");
            String password = Leitor.LeitorString("Password: ");

            Utilizador u = sistema.autenticar(email, password);
            if (u != null) {
                System.out.println("Bem-vindo, " + u.getNome() + "!");
                encaminhar(u);
                return;
            }
            System.out.println("Credenciais inválidas (" + t + "/" + MAX_TENTATIVAS + ").");
        }
        System.out.println("Número de tentativas excedido.");
    }

    // Encaminha o utilizador autenticado para o menu correspondente ao seu tipo
    private void encaminhar(Utilizador u) {
        if (u instanceof Administrador a) {
            new MenuAdministrador(sistema, a).iniciar();
        } else if (u instanceof Gestor g) {
            new MenuGestor(sistema, g).iniciar();
        } else if (u instanceof Cientista c) {
            new MenuCientista(sistema, c).iniciar();
        } else if (u instanceof Engenheiro e) {
            new MenuEngenheiro(sistema, e).iniciar();
        } else if (u instanceof Explorador x) {
            new MenuExplorador(sistema, x).iniciar();
        }
    }
}