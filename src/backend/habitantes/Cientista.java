package backend.habitantes;

public class Cientista extends Habitante {
    private static final long serialVersionUID = 1L;
    private String areaCientifica;

    public Cientista(String nome, String email, String password,
                  String areaCientifica) {
    super(nome, email, password,"Cientista");
    this.areaCientifica = areaCientifica;
}

    public String getAreaCientifica() { return areaCientifica; }
}