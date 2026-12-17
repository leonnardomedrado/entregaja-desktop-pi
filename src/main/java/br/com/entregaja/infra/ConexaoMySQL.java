package br.com.entregaja.infra;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoMySQL {
    private static final Properties PROPERTIES = carregarConfiguracao();

    private ConexaoMySQL() { }

    private static Properties carregarConfiguracao() {
        Properties properties = new Properties();
        try (InputStream input = ConexaoMySQL.class.getResourceAsStream("/db.properties")) {
            if (input != null) properties.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Nao foi possivel ler src/main/resources/db.properties.", ex);
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("ENTREGAJA_DB_URL",
                PROPERTIES.getProperty("db.url", "jdbc:mysql://localhost:3306/entregaja_etapa4?serverTimezone=America/Sao_Paulo"));
        String user = System.getenv().getOrDefault("ENTREGAJA_DB_USER", PROPERTIES.getProperty("db.user", "root"));
        String password = System.getenv().getOrDefault("ENTREGAJA_DB_PASSWORD", PROPERTIES.getProperty("db.password", "587916"));
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL Connector/J nao encontrado. Atualize as dependencias Maven.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void testarConexao() throws SQLException {
        try (Connection connection = getConnection()) {
            if (!connection.isValid(5)) throw new SQLException("O MySQL nao respondeu ao teste de conexao.");
        }
    }
}
