package frontend;

import backend.Sistema.Sistema;
import backend.colonias.Colonia;
import backend.gestores.*;
import backend.habitantes.*;
import frontend.menus.*;

public class Main {
    public static void main(String[] args) {

        // 1. Cria o Sistema: guarda todos os dados do programa
        Sistema sistema = new Sistema();

        // 2. Administradores por defeito, para o primeiro login
        sistema.adicionarUtilizador(new Administrador("Admin1", "Admin123@gmail.com", "admin123"));
        sistema.adicionarUtilizador(new Administrador("Admin2", "Admin2123@gmail.com", "admin123"));
        sistema.adicionarUtilizador(new Administrador("Leonel", "Leonel123@gmail.com", "Leonel123"));
        sistema.adicionarUtilizador(new Administrador("Joao", "Joao123@gmail.com", "Joao123"));

        // 3. DADOS DE TESTE (apagar quando houver persistência)
        carregarDadosTeste(sistema);

        // 4. Cria o Menu e entrega-lhe o Sistema
        menu menu = new menu(sistema);

        // 5. Arranca o programa
        menu.iniciarMenu();
    }

    private static void carregarDadosTeste(Sistema sistema) {
        Colonia ares = new Colonia("Ares", "Marte");
        sistema.adicionarColonia(ares);

        sistema.adicionarUtilizador(new Gestor("Gestor1", "gestor@teste.com", "123"));

        Cientista ana = new Cientista("Ana Silva", "ana@teste.com", "123", "Geologia");
        Engenheiro rui = new Engenheiro("Rui Costa", "rui@teste.com", "123",  "Mecânica");
        Explorador eva = new Explorador("Eva Lopes", "eva@teste.com", "123");

        sistema.adicionarHabitante(ana);
        sistema.adicionarHabitante(rui);
        sistema.adicionarHabitante(eva);

        sistema.atribuirColonia(ana, ares);
        sistema.atribuirColonia(rui, ares);
        // a Eva fica sem colónia de propósito, para testares esse caso
    }
}