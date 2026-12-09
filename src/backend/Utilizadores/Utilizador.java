package backend.Utilizadores;

import backend.excecoes.DadosInvalidosException;

public abstract class Utilizador {

    private static int proximoId = 1;

    private final int id;
    private String nome;
    private String email;
    private String password;

    protected Utilizador(String nome, String email, String password) {
        
        setNome(nome);
        setEmail(email);
        setPassword(password);
        this.id = proximoId++;
    }

    public int getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DadosInvalidosException("O email '" + email + "' não é válido.");
        }
        this.email = email.trim();
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new DadosInvalidosException("A password não pode ser vazia.");
        }
        this.password = password;
    }


    public String toString() {
    return "ID: " + id + " | Nome: " + nome + " | Email: " + email;
    }

    public boolean verificarPassword(String tentativa) {
        return password.equals(tentativa);
    }
}   