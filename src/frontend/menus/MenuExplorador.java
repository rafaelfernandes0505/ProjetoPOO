package frontend.menus;

import backend.Sistema.Sistema;
import backend.habitantes.Explorador;

public class MenuExplorador extends MenuHabitante {

    public MenuExplorador(Sistema sistema, Explorador explorador) {
        super(sistema, explorador);
    }

    @Override
    protected String getTipo() { return "Explorador"; }
}