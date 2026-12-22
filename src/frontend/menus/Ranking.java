package frontend.menus;

import java.util.ArrayList;

import backend.Sistema.Sistema;
import backend.habitantes.Habitante;

public class Ranking {

    public static void mostrar(Sistema sistema) {
        ArrayList<Habitante> ranking = sistema.getRankingHabitantes();

        System.out.println("\n--- Ranking de descobertas ---");
        if (ranking.isEmpty()) {
            System.out.println("Não existem habitantes registados.");
            return;
        }
        for (int i = 0; i < ranking.size(); i++) {
            Habitante h = ranking.get(i);
            System.out.println((i + 1) + "º " + h.getNome()
                    + " (" + h.getProfissao() + ") - "
                    + sistema.contarDescobertas(h) + " descoberta(s)");
        }
    }
}