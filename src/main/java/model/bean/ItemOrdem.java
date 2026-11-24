/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.bean;

/**
 *
 * @author Usuario
 */
public class ItemOrdem {
    private Servico servico;
    private double valorCobrado;
    
    public ItemOrdem() {
        
    }
    
    public ItemOrdem(Servico servico, double valorCobrado) {
        this.servico = servico;
        this.valorCobrado = this.valorCobrado;
    }
    
    public Servico getServico() {
        return servico;
    }
    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public double getValorCobrado() {
        return valorCobrado;
    }
    public void setValorCobrado(double valorCobrado) {
        this.valorCobrado = valorCobrado;
    }
    
}