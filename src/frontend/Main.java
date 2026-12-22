package frontend;

import java.io.File;
import java.io.IOException;

import backend.Sistema.Sistema;
import backend.colonias.Colonia;
import backend.gestores.*;
import backend.habitantes.*;
import frontend.menus.*;

public class Main {

    private static final String FICHEIRO = "dados.dat";

    public static void main(String[] args) {
        Sistema sistema;

        if (new File(FICHEIRO).exists()) {
            // já há dados: carrega-os
            try {
                sistema = Sistema.carregar(FICHEIRO);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("ERRO ao carregar: " + e.getMessage());
                return; 
            }
        } else {
            // primeira vez: cria os dados iniciais
            sistema = new Sistema();
            sistema.adicionarUtilizador(new Administrador("Admin1", "Admin123@gmail.com", "admin123"));
            sistema.adicionarUtilizador(new Administrador("Admin2", "Admin2123@gmail.com", "admin123"));
            sistema.adicionarUtilizador(new Administrador("Leonel", "Leonel123@gmail.com", "Leonel123"));
            sistema.adicionarUtilizador(new Administrador("Joao", "Joao123@gmail.com", "Joao123"));
            carregarDadosTeste(sistema);
        }

        new MenuPrincipal(sistema).iniciarMenu();
    }

    private static void carregarDadosTeste(Sistema sistema) {
        Colonia ares = new Colonia("Ares", "Marte");
        sistema.adicionarColonia(ares);

        sistema.adicionarUtilizador(new Gestor("Gestor1", "gestor@teste.com", "123",ares));

        Cientista ana = new Cientista("Ana Silva", "ana@teste.com", "123", "Geologia");
        Engenheiro rui = new Engenheiro("Rui Costa", "rui@teste.com", "123", "Mecânica");
        Explorador eva = new Explorador("Eva Lopes", "eva@teste.com", "123");

        sistema.adicionarHabitante(ana);
        sistema.adicionarHabitante(rui);
        sistema.adicionarHabitante(eva);

        sistema.atribuirColonia(ana, ares);
        sistema.atribuirColonia(rui, ares);
        // a Eva fica sem colónia de propósito, para testar esse caso
    }
}