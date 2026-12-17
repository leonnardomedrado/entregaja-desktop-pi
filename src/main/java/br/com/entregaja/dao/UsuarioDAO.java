package br.com.entregaja.dao;

import br.com.entregaja.infra.ConexaoMySQL;
import br.com.entregaja.model.TipoUsuario;
import br.com.entregaja.model.Usuario;
import br.com.entregaja.security.SenhaUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    public Usuario autenticar(String login, char[] senha) throws SQLException {
        String sql = "SELECT id_usuario, nome, login, senha_hash, salt, iteracoes_hash, tipo "
                + "FROM usuario WHERE login = ? AND ativo = 1";
        try (Connection conn = ConexaoMySQL.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                boolean valida = SenhaUtil.verificar(senha, rs.getString("salt"),
                        rs.getString("senha_hash"), rs.getInt("iteracoes_hash"));
                if (!valida) return null;
                return new Usuario(rs.getInt("id_usuario"), rs.getString("nome"), rs.getString("login"),
                        rs.getString("senha_hash"), TipoUsuario.valueOf(rs.getString("tipo").toUpperCase()));
            }
        }
    }
}
