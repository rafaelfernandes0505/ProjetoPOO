package backend.habitantes;

public class Cientista extends Habitante {

    private String areaCientifica;

    public Cientista(String nome, String email, String password,
                  String areaCientifica) {
    super(nome, email, password,"Cientista");
    this.areaCientifica = areaCientifica;
}

    public String getAreaCientifica() { return areaCientifica; }
}