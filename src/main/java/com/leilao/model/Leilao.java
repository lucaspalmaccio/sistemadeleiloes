package com.leilao.model;

import com.leilao.exception.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Leilao {
    private int id;
    private Item item;
    private BigDecimal valorInicial;
    private StatusLeilao status;
    private LocalDateTime dataFim;
    private List<Lance> lances = new ArrayList<>();

    public Leilao() {}

    // --- REGRA DE NEGÓCIO PRINCIPAL ---
    public void darLance(Lance lance) throws RegraNegocioException {
        if (this.status != StatusLeilao.ABERTO) {
            throw new RegraNegocioException("Este leilão não está aberto para novos lances.");
        }
        if (LocalDateTime.now().isAfter(dataFim)) {
            throw new RegraNegocioException("O tempo do leilão já acabou.");
        }

        // Regra 1: Primeiro lance deve ser maior que o valor inicial
        if (lances.isEmpty()) {
            if (lance.getValor().compareTo(valorInicial) <= 0) {
                throw new RegraNegocioException("O lance deve ser maior que o valor inicial: R$ " + valorInicial);
            }
        } else {
            // Regra 2: Lance deve ser maior que o último lance registrado
            BigDecimal maiorValorAtual = lances.get(lances.size() - 1).getValor();
            if (lance.getValor().compareTo(maiorValorAtual) <= 0) {
                throw new RegraNegocioException("Seu lance deve superar o atual: R$ " + maiorValorAtual);
            }
        }
        this.lances.add(lance);
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }
    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal valorInicial) { this.valorInicial = valorInicial; }
    public StatusLeilao getStatus() { return status; }
    public void setStatus(StatusLeilao status) { this.status = status; }
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
    public List<Lance> getLances() { return lances; }
    public void setLances(List<Lance> lances) { this.lances = lances; }
}