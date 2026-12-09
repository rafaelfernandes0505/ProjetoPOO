package backend.excecoes;

public class DadosInvalidosException extends IllegalArgumentException {
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}   