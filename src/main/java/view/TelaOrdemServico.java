/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.bean.ItemOrdem;
import model.bean.OrdemServico;
import java.util.regex.Pattern;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import model.bean.Servico;
import model.bean.Veiculo;
import model.dao.OrdemServicoDAO;
import model.dao.ServicoDAO;
import model.dao.VeiculoDAO;

/**
 *
 * @author gregory
 */
public class TelaOrdemServico extends javax.swing.JInternalFrame {

    private OrdemServico ordemAtual = new OrdemServico();
    
    private TableRowSorter<DefaultTableModel> sorter;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private boolean alteracoesPendentes = false;
    
    // perguta antes de descartar o que não foi salvo. Retorna true se pode continuar
    private boolean confirmarDescarte(){
        if (!alteracoesPendentes) {
            return true;
        }
        int opcao = JOptionPane.showConfirmDialog(this, "Há serviços adicionados ou removidos não salvos. \nDeseja descartar essas alterações?",
                "Alterções não salvas", JOptionPane.YES_NO_OPTION);
        return opcao == JOptionPane.YES_OPTION;
    }
    
    //Devolve a seleção da tabela para a ordem para que está aberta na tela
    private void voltarSelecaoParaOrdemAtual() {
        tblCadastrados.clearSelection();
        for (int i = 0; i < tblCadastrados.getRowCount(); i++) {
            if (Integer.parseInt(tblCadastrados.getValueAt(i, 0).toString()) == ordemAtual.getId()) {
               tblCadastrados.setRowSelectionInterval(i, i);
               return;
            }
        }
    }
    
    public TelaOrdemServico() {
        initComponents();
        
        sorter = new TableRowSorter<>((DefaultTableModel) tblCadastrados.getModel());
        tblCadastrados.setRowSorter(sorter);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[] { "aberta", "em_andamento", "concluida", "cancelada" }));
        
        preencherComboVeiculo();
        preencherComboServico();
        preencherTabela();
        limpar();
    }

    private void preencherComboVeiculo() {
        for (Veiculo v : new VeiculoDAO().read()) {
            cmbVeiculo.addItem(v);
        }
    }

    private void preencherComboServico() {
        for (Servico s : new ServicoDAO().read()) {
            cmbServico.addItem(s);
        }
    }
    
    private String formatarData(LocalDate data) {
        return data == null ? "" : data.format(FMT);
    }

    public void limpar() {
        ordemAtual = new OrdemServico();
        
        alteracoesPendentes = false;

        txtDataAbertura.setText(LocalDate.now().format(FMT));
        txtDataFechamento.setText("");
        if (cmbStatus.getItemCount() > 0) {
            cmbStatus.setSelectedIndex(0);
        }
        if (cmbVeiculo.getItemCount() > 0) {
            cmbVeiculo.setSelectedIndex(0);
        }
        if (cmbServico.getItemCount() > 0) {
            cmbServico.setSelectedIndex(0);
        }

        tblCadastrados.clearSelection();
        preencherItens();

        btnSalvar.setEnabled(true);
        btnEditar.setEnabled(false);
        btnExcluir.setEnabled(false);
        btnConcluir.setEnabled(false);
    }

    public void preencherTabela() {
        DefaultTableModel dtm = (DefaultTableModel) tblCadastrados.getModel();
        dtm.setRowCount(0);
        

        for (OrdemServico o : new OrdemServicoDAO().read()) {
            dtm.addRow(new Object[]{
                
                o.getId(),
                o.getVeiculo().getCliente(),
                o.getVeiculo().getModelo(),
                o.getVeiculo().getPlaca(),
                formatarData(o.getDataAbertura()),
                formatarData(o.getDataFechamento()),
                o.getStatus(),
                String.format("%.2f", o.calcularTotal())
            });
        }
    }

    private void preencherItens() {
        DefaultTableModel dtm = (DefaultTableModel) tblTotal.getModel();
        dtm.setRowCount(0);

        for (ItemOrdem i : ordemAtual.getItens()) {
            dtm.addRow(new Object[]{
                i.getServico().getDescricao(),
                String.format("%.2f", i.getValorCobrado())
            });
        }
        lblTotal.setText("Total: R$ " + String.format("%.2f", ordemAtual.calcularTotal()));
    }

    private void selecionarVeiculo(int id) {
        for (int i = 0; i < cmbVeiculo.getItemCount(); i++) {
            if (cmbVeiculo.getItemAt(i).getId() == id) {
                cmbVeiculo.setSelectedIndex(i);
                return;        
            }
        }
    }
    
    private boolean preencherOrdemDaTela() {
        Veiculo veiculo = (Veiculo) cmbVeiculo.getSelectedItem();
        if (veiculo == null) {
            JOptionPane.showMessageDialog(this, "Cadastre e selecione um veículo.");
            return false;
        }
        
        LocalDate abertura;
        try {
            abertura = LocalDate.parse(txtDataAbertura.getText().trim(), FMT);
        }catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Data de abertura inválida. Use dd/mm/aaaa.");
            return false;
        }
        
        LocalDate fechamento = null;
        String textoFechamento = txtDataFechamento.getText().trim();
        if (!textoFechamento.isEmpty()) {
            try {
                fechamento = LocalDate.parse(textoFechamento, FMT);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Data de fechamento inválida. Use dd/mm/aaaa.");
                return false;
            }
            if (fechamento.isBefore(abertura)) {
                JOptionPane.showMessageDialog(this, "O fechamento não pode ser anterior à abertura.");
                return false;
            }
        }
        
        ordemAtual.setVeiculo(veiculo);
        ordemAtual.setDataAbertura(abertura);
        ordemAtual.setDataFechamento(fechamento);
        ordemAtual.setStatus((String) cmbStatus.getSelectedItem());
        return true;
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnExcluir = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnSalvar = new javax.swing.JButton();
        btnLimpar = new javax.swing.JButton();
        cmbVeiculo = new javax.swing.JComboBox<>();
        cmbServico = new javax.swing.JComboBox<>();
        txtDataAbertura = new javax.swing.JTextField();
        txtDataFechamento = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        btnAdicionar = new javax.swing.JButton();
        btnRemover = new javax.swing.JButton();
        btnConcluir = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        txtBusca = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblCadastrados = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblTotal = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setTitle("Gerenciamento de Ordem de Serviço");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Formulário"));

        jLabel1.setText("Veículo");

        jLabel2.setText("data de abertura");

        jLabel3.setText("data de fechamento");

        jLabel4.setText("status");

        jLabel5.setText("serviço");

        btnExcluir.setText("Excluir");
        btnExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcluirActionPerformed(evt);
            }
        });

        btnEditar.setText("Editar");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnSalvar.setText("Salvar");
        btnSalvar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalvarActionPerformed(evt);
            }
        });

        btnLimpar.setText("Limpar");
        btnLimpar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnLimparMouseClicked(evt);
            }
        });
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });

        cmbVeiculo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbVeiculoActionPerformed(evt);
            }
        });

        cmbServico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbServicoActionPerformed(evt);
            }
        });

        txtDataAbertura.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDataAberturaActionPerformed(evt);
            }
        });

        txtDataFechamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDataFechamentoActionPerformed(evt);
            }
        });

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "aberta, em_andamento, concluida, cancelada", " " }));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });

        btnAdicionar.setText("Adicionar");
        btnAdicionar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAdicionarMouseClicked(evt);
            }
        });
        btnAdicionar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdicionarActionPerformed(evt);
            }
        });

        btnRemover.setText("Remover");
        btnRemover.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnRemoverMouseClicked(evt);
            }
        });
        btnRemover.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoverActionPerformed(evt);
            }
        });

        btnConcluir.setText("Conclúir");
        btnConcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConcluirActionPerformed(evt);
            }
        });

        jLabel6.setText("Buscar");

        txtBusca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscaActionPerformed(evt);
            }
        });
        txtBusca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscaKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDataFechamento))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbVeiculo, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbStatus, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDataAbertura, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(cmbServico, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnLimpar)
                                    .addComponent(btnAdicionar))
                                .addGap(31, 31, 31)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(btnSalvar)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 121, Short.MAX_VALUE)
                                        .addComponent(btnEditar)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnExcluir))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(btnRemover)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnConcluir))))
                            .addComponent(txtBusca))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbVeiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtDataAbertura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtDataFechamento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbServico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExcluir)
                    .addComponent(btnEditar)
                    .addComponent(btnSalvar)
                    .addComponent(btnLimpar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdicionar)
                    .addComponent(btnRemover)
                    .addComponent(btnConcluir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtBusca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        tblCadastrados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Cliente", "Veículo", "Placa", "Abertura", "Fechamento", "Status", "Total"
            }
        ));
        tblCadastrados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCadastradosMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblCadastrados);

        tblTotal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Serviço", "Valor cobrado"
            }
        ));
        tblTotal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTotalMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblTotal);

        lblTotal.setText("Total: R$ 0,00");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane3)
                    .addComponent(jScrollPane2))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotal)
                .addGap(63, 63, 63))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotal)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        if (confirmarDescarte()) {
        limpar();
        }
    }//GEN-LAST:event_btnLimparActionPerformed

    private void btnSalvarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalvarActionPerformed
        if (!preencherOrdemDaTela()){
            return;
        }
        
        new OrdemServicoDAO().create(ordemAtual);
        
        limpar();
        preencherTabela();
    }//GEN-LAST:event_btnSalvarActionPerformed

    private void tblTotalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTotalMouseClicked
    
    }//GEN-LAST:event_tblTotalMouseClicked

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        if(!preencherOrdemDaTela()) {
            return;
        }
        
        new OrdemServicoDAO().update(ordemAtual);
        
        limpar();
        preencherTabela();
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnExcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcluirActionPerformed
        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja excluir esta ordem de serviço?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcao == JOptionPane.YES_OPTION) {
            new OrdemServicoDAO().destroy(ordemAtual);
            limpar();
            preencherTabela();
        }
    }//GEN-LAST:event_btnExcluirActionPerformed

    private void cmbVeiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVeiculoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbVeiculoActionPerformed

    private void cmbServicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbServicoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbServicoActionPerformed

    private void txtDataAberturaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDataAberturaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDataAberturaActionPerformed

    private void txtDataFechamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDataFechamentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDataFechamentoActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnLimparMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnLimparMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLimparMouseClicked

    private void btnAdicionarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdicionarMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAdicionarMouseClicked

    private void btnAdicionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdicionarActionPerformed
    Servico s = (Servico) cmbServico.getSelectedItem();
    if (s == null) {
        JOptionPane.showMessageDialog(this, "Cadastre e selecione um serviço.");
        return;
    }

    for (ItemOrdem i : ordemAtual.getItens()) {
        if(i.getServico().getId() == s.getId()){
            JOptionPane.showMessageDialog(this, "Este serviço já foi adicionado à ordem.");
            return;
        }
    }

    ordemAtual.adicionarItem(s);
    alteracoesPendentes = true;
    preencherItens();
    }//GEN-LAST:event_btnAdicionarActionPerformed

    private void btnRemoverMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnRemoverMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRemoverMouseClicked

    private void btnRemoverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoverActionPerformed
        int linha = tblTotal.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço da lista para remover.");
            return;
        }

        ordemAtual.getItens().remove(linha);
        alteracoesPendentes = true;
        preencherItens();
    }//GEN-LAST:event_btnRemoverActionPerformed

    private void tblCadastradosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCadastradosMouseClicked
        int linha = tblCadastrados.getSelectedRow();

        if (linha != -1) {
            if (!confirmarDescarte()) {
                voltarSelecaoParaOrdemAtual();
                return;
            }
            int id = Integer.parseInt(tblCadastrados.getValueAt(linha, 0).toString());

            OrdemServico lida = new OrdemServicoDAO().read(id);
            if (lida == null) {
                return;
            }
            ordemAtual = lida;
            
            alteracoesPendentes = false;

            if(ordemAtual.getVeiculo() != null) {
                selecionarVeiculo(ordemAtual.getVeiculo().getId());
            }
            txtDataAbertura.setText(formatarData(ordemAtual.getDataAbertura()));
            txtDataFechamento.setText(formatarData(ordemAtual.getDataFechamento()));
            cmbStatus.setSelectedItem(ordemAtual.getStatus());
            preencherItens();

            btnSalvar.setEnabled(false);
            btnEditar.setEnabled(true);
            btnExcluir.setEnabled(true);
            
            String st = ordemAtual.getStatus();
            btnConcluir.setEnabled("aberta".equals(st) || "em_andamento".equals(st));
        }
    }//GEN-LAST:event_tblCadastradosMouseClicked

    private void btnConcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConcluirActionPerformed
        // TODO add your handling code here:
        int opcao = JOptionPane.showConfirmDialog(this,
                "Concluir esta ordem de serviço?\nO status passa a 'concluida' e o fechamento será a data de hoje.",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if(opcao != JOptionPane.YES_OPTION) {
            return;
        }
        
        cmbStatus.setSelectedItem("concluida");
        txtDataFechamento.setText(LocalDate.now().format(FMT));
        
        if (!preencherOrdemDaTela()) {
            return;
        }
        
        new OrdemServicoDAO().update(ordemAtual);
        
        limpar();
        preencherTabela();
    }//GEN-LAST:event_btnConcluirActionPerformed

    private void txtBuscaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscaActionPerformed

    private void txtBuscaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscaKeyReleased
        // TODO add your handling code here:
        String texto = txtBusca.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(texto), 1, 2, 3, 6));
        }
    }//GEN-LAST:event_txtBuscaKeyReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdicionar;
    private javax.swing.JButton btnConcluir;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnRemover;
    private javax.swing.JButton btnSalvar;
    private javax.swing.JComboBox<model.bean.Servico> cmbServico;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<model.bean.Veiculo> cmbVeiculo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblCadastrados;
    private javax.swing.JTable tblTotal;
    private javax.swing.JTextField txtBusca;
    private javax.swing.JTextField txtDataAbertura;
    private javax.swing.JTextField txtDataFechamento;
    // End of variables declaration//GEN-END:variables
}