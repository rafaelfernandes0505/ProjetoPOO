package backend.habitantes;

public class Engenheiro extends Habitante{
    String especialidadeTecnica;
    private static final long serialVersionUID = 1L;
    public Engenheiro(String nome, String email, String password,
                   String especialidadeTecnica) {
    super(nome, email, password,"Engenheiro");
    this.especialidadeTecnica = especialidadeTecnica;
}

    public String getspecialidadeTenica(){
        return this.especialidadeTecnica;
    }
}