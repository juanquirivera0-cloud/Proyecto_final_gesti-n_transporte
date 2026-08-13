package com.transporte.controller;

import com.transporte.dao.UsuarioDAO;
import com.transporte.model.Usuario;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.IOException;
import java.io.Serializable;

@Named
@ViewScoped
public class LoginBean implements Serializable {

    private String username;
    private String password;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public void login() {
        Usuario usuario = usuarioDAO.autenticar(username, password);
        FacesContext contexto = FacesContext.getCurrentInstance();
        if (usuario != null) {
            contexto.getExternalContext().getSessionMap().put("usuario", usuario);
            try {
                contexto.getExternalContext().redirect(
                        contexto.getExternalContext().getRequestContextPath() + "/dashboard.xhtml");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Credenciales invalidas", "Usuario o contrasena incorrectos"));
        }
    }

    public String logout() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        contexto.getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }
}
