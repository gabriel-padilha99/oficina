/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.bean.ItemOrdem;
import model.bean.OrdemServico;
import model.bean.Servico;

/**
 *
 * @author Usuario
 */
public class OrdemServicoDAO {

    public void create(OrdemServico o) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            con.setAutoCommit(false);

            String query = "INSERT INTO ordemservico "
                    + "(data_abertura, data_fechamento, status, valor_total, id_veiculo) "
                    + "VALUES (?,?,?,?,?)";

            stmt = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            setData(stmt, 1, o.getDataAbertura());
            setData(stmt, 2, o.getDataFechamento());
            stmt.setString(3, o.getStatus());
            stmt.setDouble(4, o.calcularTotal());
            stmt.setInt(5, o.getVeiculo().getId());

            stmt.executeUpdate();

            // Recupera o id gerado pelo auto incremento
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    o.setId(rs.getInt(1));
                }
            }

            inserirItens(con, o);
            con.commit();

            JOptionPane.showMessageDialog(null, "Ordem de serviço cadastrada com sucesso!");
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao cadastrar Ordem de Serviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public ArrayList<OrdemServico> read() {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<OrdemServico> lista = new ArrayList();

        try {
            stmt = con.prepareStatement("SELECT * FROM ordemservico");
            rs = stmt.executeQuery();

            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar Ordem de Serviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return lista;
    }

    public OrdemServico read(int id) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = con.prepareStatement("SELECT * FROM ordemservico WHERE id_ordemservico = ?");
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return montar(rs);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao buscar Ordem de Serviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return null;
    }

    public void update(OrdemServico o) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            con.setAutoCommit(false);

            String query = "UPDATE ordemservico "
                    + "SET data_abertura = ?, data_fechamento = ?, status = ?, "
                    + "valor_total = ?, id_veiculo = ? "
                    + "WHERE id_ordemservico = ? ";
            stmt = con.prepareStatement(query);
            setData(stmt, 1, o.getDataAbertura());
            setData(stmt, 2, o.getDataFechamento());
            stmt.setString(3, o.getStatus());
            stmt.setDouble(4, o.calcularTotal());
            stmt.setInt(5, o.getVeiculo().getId());
            stmt.setInt(6, o.getId());

            stmt.executeUpdate();

            // Os serviços são regravados: apaga os antigos e insere a list atual
            apagarItens(con, o.getId());
            inserirItens(con, o);
            con.commit();

            JOptionPane.showMessageDialog(null, "Ordem de serviço atualizada com sucesso!");
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao editar Ordem de Serviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    public void destroy(OrdemServico o) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;

        try {
            con.setAutoCommit(false);

            // Primeiro os itens (tabela filha), depois a ordem
            apagarItens(con, o.getId());

            stmt = con.prepareStatement("DELETE FROM ordemservico WHERE id_ordemservico = ?");
            stmt.setInt(1, o.getId());
            stmt.executeUpdate();

            con.commit();

            JOptionPane.showMessageDialog(null, "Ordem de serviço excluída com sucesso!");
        } catch (SQLException ex) {
            desfazer(con);
            JOptionPane.showMessageDialog(null, "Falha ao excluir Ordem de Serviço. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt);
        }
    }

    // Monta uma OrdemServico a partir da linha atual do Resultset
    private OrdemServico montar(ResultSet rs) throws SQLException {
        OrdemServico o = new OrdemServico();
        o.setId(rs.getInt("id_ordemservico"));

        Date abertura = rs.getDate("data_abertura");
        if (abertura != null) {
            o.setDataAbertura(abertura.toLocalDate());
        }
        Date fechamento = rs.getDate("data_fechamento");
        if (fechamento != null) {
            o.setDataFechamento(fechamento.toLocalDate());
        }

        o.setStatus(rs.getString("status"));
        o.setVeiculo(new VeiculoDAO().read(rs.getInt("id_veiculo")));
        o.setItens(lerItens(o.getId()));
        return o;
    }

    // Busca os serviços da ordem, já trazendo a descrição do catálogo
    private ArrayList<ItemOrdem> lerItens(int idOrdem) {
        Connection con = Conexao.getConexao();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<ItemOrdem> itens = new ArrayList();

        try {
            String query = "SELECT s.id_servico, s.descricao, s.valor, os.valor_cobrado "
                    + "FROM ordemservico_has_servico os "
                    + "JOIN servico s ON s.id_servico = os.id_servico "
                    + "WHERE os.id_ordemservico = ?";
            stmt = con.prepareStatement(query);
            stmt.setInt(1, idOrdem);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Servico s = new Servico();
                s.setId(rs.getInt("id_servico"));
                s.setDescricao(rs.getString("descricao"));
                s.setValor(rs.getDouble("valor"));

                itens.add(new ItemOrdem(s, rs.getDouble("valor_cobrado")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Falha ao consultar serviços da ordem. Erro: " + ex.getMessage());
        } finally {
            Conexao.fecharConexao(con, stmt, rs);
        }

        return itens;

    }

    // Usa a mesma conexão da transação em andamento
    private void inserirItens(Connection con, OrdemServico o) throws SQLException {
        String query = "INSERT INTO ordemservico_has_servico "
                + "(id_ordemservico, id_servico, valor_cobrado) VALUES (?,?,?)";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            for (ItemOrdem i : o.getItens()) {
                stmt.setInt(1, o.getId());
                stmt.setInt(2, i.getServico().getId());
                stmt.setDouble(3, i.getValorCobrado());
                stmt.executeUpdate();
            }
        }
    }

    private void apagarItens(Connection con, int idOrdem) throws SQLException {
        String query = "DELETE FROM ordemservico_has_servico WHERE id_ordemservico = ?";

        try (PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idOrdem);
            stmt.executeUpdate();
        }
    }

    // Grava a data ou null, quandi não houver data
    private void setData(PreparedStatement stmt, int posicao, LocalDate data) throws SQLException {
        if (data != null) {
            stmt.setDate(posicao, Date.valueOf(data));
        } else {
            stmt.setNull(posicao, Types.DATE);
        }
    }

    private void desfazer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {

        }
    }
}