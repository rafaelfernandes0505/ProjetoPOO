package frontend.menus;

import backend.Sistema.Sistema;
import backend.habitantes.Cientista;

public class MenuCientista extends MenuHabitante {

    private final Cientista cientista;

    public MenuCientista(Sistema sistema, Cientista cientista) {
        super(sistema, cientista);
        this.cientista = cientista;
    }

    @Override
    protected String getTipo() { return "Cientista"; }

    @Override
    protected void mostrarDadosEspecificos() {
        System.out.println("Área científica: " + cientista.getAreaCientifica());
    }
}