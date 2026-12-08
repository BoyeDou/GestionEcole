package com.mamadou.scolaire.web.rest.vm;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * View Model object for storing a user's credentials.
 */
public class LoginVM {

    @NotNull
    @Size(min = 1, max = 254)
    private String username;

    @NotNull
    @Size(min = 4, max = 100)
    private String password;

    /**
     * Code de l'etablissement. Facultatif : l'ecole par defaut est utilisee
     * lorsqu'il est absent (compatibilite avec les comptes existants).
     */
    @Size(max = 50)
    private String etablissementCode;

    private boolean rememberMe;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEtablissementCode() {
        return etablissementCode;
    }

    public void setEtablissementCode(String etablissementCode) {
        this.etablissementCode = etablissementCode;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LoginVM{" +
            "username='" + username + '\'' +
            ", rememberMe=" + rememberMe +
            '}';
    }
}
