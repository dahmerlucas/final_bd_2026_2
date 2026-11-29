package controller;

import model.Usuario;
import service.UsuarioService;

public class ControleAutenticador {
    private UsuarioService usuarioService;

    // A dependência é injetada para manter o baixo acoplamento
    public ControleAutenticador(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    public Usuario processarLogin(String email, String senha) {
        // O controlador apenas delega a ação para a camada de serviço
        return usuarioService.realizarLogin(email, senha);
    }
}