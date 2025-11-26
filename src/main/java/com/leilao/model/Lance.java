package com.leilao.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Lance {
    private int id;
    private Comprador comprador;
    private BigDecimal valor;
    private LocalDateTime dataHora;

    public Lance(Comprador comprador, BigDecimal valor) {
        this.comprador = comprador;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Comprador getComprador() { return comprador; }
    public void setComprador(Comprador comprador) { this.comprador = comprador; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}