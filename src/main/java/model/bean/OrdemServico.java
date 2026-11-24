/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.bean;

import java.time.LocalDate;
import java.util.ArrayList;
/**
 *
 * @author Usuario
 */

public class OrdemServico {
    private int id;
    private LocalDate dataAbertura;
    private LocalDate dataFechamento;
    private String status;
    private Veiculo veiculo;
    private ArrayList<ItemOrdem> itens = new ArrayList();

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }
    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public LocalDate getDataFechamento() {
        return dataFechamento;
    }
    public void setDataFechamento(LocalDate dataFechamento) {
        this.dataFechamento = dataFechamento;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }
    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public ArrayList<ItemOrdem> getItens() {
        return itens;
    }
    public void setItens(ArrayList<ItemOrdem> itens) {
        this.itens = itens;
    }
    
    // adiciona um serviço copiado o valor atual do catálogo
    public void adicionarItem(Servico s) {
        itens.add(new ItemOrdem(s, s.getValor()));
    }
    
    // soma dos valores cobrados dos serviços da ordem
    public double calcularTotal() {
        double total = 0;
        for (ItemOrdem i : itens) {
            total += i.getValorCobrado();
        }
        return total;
    }
    
}
