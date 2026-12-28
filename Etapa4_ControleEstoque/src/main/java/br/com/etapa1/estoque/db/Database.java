
package br.com.etapa1.estoque.db;
import java.sql.*;
/** Conexão JDBC e criação inicial do banco de dados. */
public final class Database {
 private static final String HOST=System.getenv().getOrDefault("DB_HOST","localhost"), PORT=System.getenv().getOrDefault("DB_PORT","3306"), NAME=System.getenv().getOrDefault("DB_NAME","controle_estoque"), USER=System.getenv().getOrDefault("DB_USER","root"), PASSWORD=System.getenv().getOrDefault("DB_PASSWORD","");
 private static final String OPT="?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8";
 private Database(){}
 public static Connection conectar() throws Exception {
  Class.forName("com.mysql.cj.jdbc.Driver");
  try(Connection c=DriverManager.getConnection("jdbc:mysql://"+HOST+":"+PORT+"/"+OPT,USER,PASSWORD); Statement s=c.createStatement()) { s.executeUpdate("CREATE DATABASE IF NOT EXISTS `"+NAME+"` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"); }
  return DriverManager.getConnection("jdbc:mysql://"+HOST+":"+PORT+"/"+NAME+OPT,USER,PASSWORD);
 }
 public static void inicializar() throws Exception {
  try(Connection c=conectar(); Statement s=c.createStatement()) {
   s.executeUpdate("CREATE TABLE IF NOT EXISTS categorias(id INT AUTO_INCREMENT PRIMARY KEY,nome VARCHAR(100) NOT NULL UNIQUE) ENGINE=InnoDB");
   s.executeUpdate("CREATE TABLE IF NOT EXISTS fornecedores(id INT AUTO_INCREMENT PRIMARY KEY,nome VARCHAR(150) NOT NULL UNIQUE) ENGINE=InnoDB");
   s.executeUpdate("CREATE TABLE IF NOT EXISTS produtos(id INT AUTO_INCREMENT PRIMARY KEY,nome VARCHAR(150) NOT NULL,descricao VARCHAR(500),preco DECIMAL(12,2) NOT NULL DEFAULT 0,quantidade INT NOT NULL DEFAULT 0,categoria_id INT,fornecedor_id INT,criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,CONSTRAINT fk_prod_categoria FOREIGN KEY(categoria_id) REFERENCES categorias(id) ON DELETE SET NULL,CONSTRAINT fk_prod_fornecedor FOREIGN KEY(fornecedor_id) REFERENCES fornecedores(id) ON DELETE SET NULL) ENGINE=InnoDB");
   s.executeUpdate("CREATE TABLE IF NOT EXISTS movimentacoes(id INT AUTO_INCREMENT PRIMARY KEY,produto_id INT NULL,produto_nome VARCHAR(150) NOT NULL,tipo ENUM('Entrada','Saída') NOT NULL,quantidade INT NOT NULL,observacao VARCHAR(500),data_movimentacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,CONSTRAINT fk_mov_produto FOREIGN KEY(produto_id) REFERENCES produtos(id) ON DELETE SET NULL) ENGINE=InnoDB");
   s.executeUpdate("INSERT IGNORE INTO categorias(nome) VALUES('Papelaria'),('Escritório'),('Informática'),('Geral')");
   s.executeUpdate("INSERT IGNORE INTO fornecedores(nome) VALUES('Fornecedor padrão'),('Distribuidora Central')");
   try(ResultSet r=s.executeQuery("SELECT COUNT(*) FROM produtos")){r.next();if(r.getInt(1)==0){
    s.executeUpdate("INSERT INTO produtos(nome,descricao,preco,quantidade,categoria_id,fornecedor_id) SELECT 'Caderno universitário','Caderno 10 matérias',19.90,12,(SELECT id FROM categorias WHERE nome='Papelaria'),(SELECT id FROM fornecedores WHERE nome='Distribuidora Central')");
    s.executeUpdate("INSERT INTO produtos(nome,descricao,preco,quantidade,categoria_id,fornecedor_id) SELECT 'Caneta azul','Caneta esferográfica',2.50,4,(SELECT id FROM categorias WHERE nome='Papelaria'),(SELECT id FROM fornecedores WHERE nome='Fornecedor padrão')");
    s.executeUpdate("INSERT INTO produtos(nome,descricao,preco,quantidade,categoria_id,fornecedor_id) SELECT 'Mouse USB','Mouse óptico',35.00,8,(SELECT id FROM categorias WHERE nome='Informática'),(SELECT id FROM fornecedores WHERE nome='Distribuidora Central')");
   }}
  }
 }
}
