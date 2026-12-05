package frontend.menus;

import backend.Sistema.Sistema;
import backend.habitantes.*;

public class MenuEngenheiro extends MenuHabitante {

    private final Engenheiro engenheiro;

    public MenuEngenheiro(Sistema sistema, Engenheiro engenheiro) {
        super(sistema, engenheiro);
        this.engenheiro = engenheiro;
    }

    @Override
    protected String getTipo() { return "Engenheiro"; }

    @Override
    protected void mostrarDadosEspecificos() {
        System.out.println("Especialidade técnica: " + engenheiro.getspecialidadeTenica());
    }
}