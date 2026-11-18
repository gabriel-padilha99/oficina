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
import model.bean.Veiculo;
import model.bean.Cliente;

/**
 *
 * @author Aluno
 */
public class VeiculoDAO {
    public void create(Veiculo v) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            String query = "INSERT INTO veiculo(placa, marca, modelo, ano, id_cliente) VALUES(?,?,?,?,?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, v.getPlaca());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getModelo());
            stmt.setInt(4, v.getAno());
            stmt.setInt(5, v.getCliente().getId()); //Associação da classe Cliente
            

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(null, "Veicuo cadastrado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar Veiculo. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<Veiculo> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Veiculo> listaVeiculo = new ArrayList();

        try {
            String query = "SELECT * FROM veiculo";
            stmt = con.prepareStatement(query);

            rs = stmt.executeQuery();

            while (rs.next()) {
                Veiculo v = new Veiculo();
                v.setId(rs.getInt("id_veiculo"));
                v.setPlaca(rs.getString("placa"));
                v.setMarca(rs.getString("marca"));
                v.setModelo(rs.getString("modelo"));
                v.setAno(rs.getInt("ano"));
                //Definir o atributo da associação (fk)
                ClienteDAO daoCliente = new ClienteDAO();
                Cliente c = daoCliente.read(rs.getInt("id_cliente"));
                v.setCliente(c);

                listaVeiculo.add(v);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Veiculo. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }
        return listaVeiculo;
    }
    
    public Veiculo read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Veiculo v = null;
        
        try{
            stmt = con.prepareStatement("SELECT * FROM veiculo WHERE id_veiculo = ?");
            stmt.setInt(1, id);
            rs = stmt.executeQuery();
            
            if (rs.next()){
                v = new Veiculo();
                v.setId(rs.getInt("id_veiculo"));
                v.setPlaca(rs.getString("placa"));
                v.setMarca(rs.getString("marca"));
                v.setModelo(rs.getString("modelo"));
                v.setAno(rs.getInt("ano"));
                v.setCliente(new ClienteDAO().read(rs.getInt("id_cliente")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar veículo. Erro: " + ex.getMessage());
        }finally{
            Conexao.fecharConexao(con, stmt, rs);
        }
        return v;
    }
    
    public void update(Veiculo v) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try {
            String query = "UPDATE veiculo SET placa = ?, marca = ?, modelo = ?, ano = ?, id_cliente = ?"
                    + "Where id_veiculo = ?";
            stmt = con.prepareStatement(query);
            stmt.setString(1, v.getPlaca());
            stmt.setString(2, v.getMarca());
            stmt.setString(3, v.getModelo());
            stmt.setInt(4, v.getAno());
            stmt.setInt(5, v.getCliente().getId());
            stmt.setInt(6, v.getId());
            
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Veículo atualizado com sucesso!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao atualiazar veículo. Erro: " + ex.getMessage());
        }finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
    
    public void delete(Veiculo v) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        
        try{
            stmt = con.prepareStatement("DELETE FROM veiculo Where id_veiculo = ?");
            stmt.setInt(1, v.getId());
            
            stmt.executeUpdate();
        }catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Veículo excluído com sucesso!");
        }finally {
            Conexao.fecharConexao(con, stmt);
        }
    }
    
}
