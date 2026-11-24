/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.Servico;

/**
 *
 * @author Usuario
 */
public class ServicoDAO {

    public void create(Servico s) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "INSERT INTO servico (descricao, valor) VALUES (?,?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, s.getDescricao());
            stmt.setDouble(2, s.getValor());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Serviço cadastrado com sucesso!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar srviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Servico> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Servico> listaServicos = new ArrayList();

        try {
            String query = "SELECT * FROM servico";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Servico s = new Servico();
                s.setId(rs.getInt("id_servico"));
                s.setDescricao(rs.getString("descricao"));
                s.setValor(rs.getDouble("valor"));

                listaServicos.add(s);
            }

        }
        catch(SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Serviços. Erro: " + ex.getMessage());
        }
        finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        
        return listaServicos;        
    }
    
    public Servico read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try{
            String query = "SELECT * FROM servico WHERE id_servico=?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, id);
            
            rs = stmt.executeQuery();
            
            if(rs.next()) {
                Servico s = new Servico();
                s.setId(rs.getInt("id_servico"));
                s.setDescricao(rs.getString("descricao"));
                s.setValor(rs.getDouble("valor"));
                
                return s;
            }
        }
        catch(SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar Serviço. Erro: " + ex.getMessage());
        }
        finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        
        return null;
    }
    
    public void update(Servico s) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try{
            String query = "UPDATE servico "
                    + "SET descricao = ?, valor = ? "
                    + "WHERE id_servico = ? ";
            stmt = con.prepareStatement(query);
            stmt.setString(1, s.getDescricao());
            stmt.setDouble(2, s.getValor());
            stmt.setInt(3, s.getId());
            
            stmt.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "Serviço atualizado com sucesso!");
        }
        catch(SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao editar Serviço. Erro: " + ex.getMessage());
        }
        finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public void destroy(Servico s) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try {
            String query = "DELETE FROM servico WHERE id_servico = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, s.getId());

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Serviço excluído com sucesso!");
        }
        catch(SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                JOptionPane.showMessageDialog(null,
                        "Não é possível excluir: este serviço já foi usado em ordem de serviço.");
            } else {
                JOptionPane.showMessageDialog(null, "Falha ao excluir Serviço. Erro: " + ex.getMessage());
            }
        }
        finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
}
