package service;

import dao.UsuarioDAO;
import model.Usuario;

public class UsuarioService {
    private UsuarioDAO dao;

    // A dependência é injetada via construtor para facilitar os testes
    public UsuarioService(UsuarioDAO dao) {
        this.dao = dao;
    }

    public Usuario realizarLogin(String email, String senha) {
        Usuario usuario = dao.buscarPorEmail(email);
        
        // Verifica se o usuário existe e se a senha/email batem com a lógica interna do model
        if (usuario != null && usuario.autenticar(senha, email)) {
            return usuario;
        }
        
        throw new IllegalArgumentException("Credenciais inválidas.");
    }
}