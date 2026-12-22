package frontend.menus;

import java.io.IOException;

import backend.Sistema.Sistema;
import backend.Utilizadores.Utilizador;
import backend.gestores.*;
import backend.habitantes.*;
import frontend.Leitor;

public class MenuPrincipal {

    private static final int MAX_TENTATIVAS = 3;

    private final Sistema sistema;

    public MenuPrincipal(Sistema sistema) {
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
                case 1 -> fazerLogin();
                case 0 -> {
                    guardarDados();
                    System.out.println("A sair...");
                    on = false;
                }
            }
        }
    }

    private void guardarDados() {
        try {
            sistema.guardar("dados.dat");
            System.out.println("Dados guardados.");
        } catch (IOException e) {
            System.out.println("ERRO ao guardar: " + e.getMessage());
        }
    }

    private void fazerLogin() {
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

    // interfaace utilizada, assim o iniciar depenede de qual menu foi criado   
    private void encaminhar(Utilizador u) {
        Menu escolhido = criarMenu(u);
        if (escolhido != null) {
            escolhido.iniciar();
        }
    }

    // escolhe o menu de acordo com o tipo de utilizador
    private Menu criarMenu(Utilizador u) {
        if (u instanceof Administrador a) return new MenuAdministrador(sistema, a);
        if (u instanceof Gestor g) return new MenuGestor(sistema, g);
        if (u instanceof Cientista c) return new MenuCientista(sistema, c);
        if (u instanceof Engenheiro e) return new MenuEngenheiro(sistema, e);
        if (u instanceof Explorador x) return new MenuExplorador(sistema, x);
        return null;
    }
}