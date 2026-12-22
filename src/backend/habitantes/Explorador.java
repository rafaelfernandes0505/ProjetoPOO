package backend.habitantes;

import backend.colonias.Colonia;

public class Explorador extends Habitante {
    private static final long serialVersionUID = 1L;
    public Explorador(String nome, String email, String password) {
        super(nome, email, password, "Explorador");
    }
}