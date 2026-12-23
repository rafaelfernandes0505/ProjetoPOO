package backend.Utilizadores;
import java.io.Serializable;

import backend.excecoes.DadosInvalidosException;
import backend.colonias.Colonia;
import java.io.IOException;
import java.io.ObjectInputStream;

public abstract class Utilizador implements Serializable{

    private static int proximoId = 1;
    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private String email;
    private String password;

    // chamado automaticamente pelo Java ao carregar cada objeto
private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
            if (id >= proximoId) {
                proximoId = id + 1;
            }
}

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
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) { //ajuda de inteligencia artificial (formato do email)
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