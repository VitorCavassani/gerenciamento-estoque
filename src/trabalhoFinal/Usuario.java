package trabalhoFinal;

public class Usuario {

    private String login;
    private String senha;
    private String tipo; // ADMINISTRADOR, FUNCIONARIO, VISUALIZADOR

    public Usuario(String login, String senha, String tipo) {
        this.login = login;
        this.senha = senha;
        setTipo(tipo);
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }
    
    public void setSenha(String senha) {
        this.senha = senha;
    }
    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo == null) {
            this.tipo = "VISUALIZADOR";
            return;
        }

        tipo = tipo.trim().toUpperCase();

        switch (tipo) {
            case "ADMINISTRADOR":
            case "FUNCIONARIO":
            case "VISUALIZADOR":
                this.tipo = tipo;
                break;
            default:
                this.tipo = "VISUALIZADOR";
                break;
        }
    }

    @Override
    public String toString() {
        return login + ";" + senha + ";" + tipo;
    }
}
