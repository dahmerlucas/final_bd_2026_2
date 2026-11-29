package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Conta {

    private int id_conta;
    private String username;
    private String email;
    private String senha;
    private LocalDate data_nascimento; //Nos DAOs, grave com setString(i, data.toString()) e leia com LocalDate.parse(rs.getString(...)).
    private String pais;
    private BigDecimal saldo = BigDecimal.ZERO;

    public Conta() {

    }

    //sem id, para inserções, onde o banco cria o id
    public Conta(String username, String email, String senha,
            LocalDate data_nascimento, String pais, BigDecimal saldo) {
        this.username = username;
        this.email = email;
        this.senha = senha;
        this.data_nascimento = data_nascimento;
        this.pais = pais;
        this.saldo = saldo;
    }

    public Conta(int id_conta, String username, String email, String senha,
            LocalDate data_nascimento, String pais, BigDecimal saldo) {
        this.id_conta = id_conta;
        this.username = username;
        this.email = email;
        this.senha = senha;
        this.data_nascimento = data_nascimento;
        this.pais = pais;
        this.saldo = saldo;
    }

    public int getIDConta() {
        return id_conta;
    }

    public void setIDConta(int idc) {
        this.id_conta = idc;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public LocalDate getDataNascimento() {
        return data_nascimento;
    }

    public void setDataNascimento(LocalDate data_nascimento) {
        this.data_nascimento = data_nascimento;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }
}
