package com.leilao.model;

public class Item {
    private int id;
    private String nome;
    private String descricao;
    private Vendedor vendedor;

    public Item(String nome) { this.nome = nome; }
    public Item() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Vendedor getVendedor() { return vendedor; }
    public void setVendedor(Vendedor vendedor) { this.vendedor = vendedor; }
}