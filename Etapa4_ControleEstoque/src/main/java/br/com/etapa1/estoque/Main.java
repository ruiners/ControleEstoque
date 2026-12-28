
package br.com.etapa1.estoque;
import br.com.etapa1.estoque.service.EstoqueService; import br.com.etapa1.estoque.ui.TelaPrincipal; import javax.swing.*;
public class Main { public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());EstoqueService service=new EstoqueService();new TelaPrincipal(service).setVisible(true);}catch(Exception e){JOptionPane.showMessageDialog(null,"Não foi possível iniciar o Controle de Estoque.\n\n"+e.getMessage()+"\n\nConfira o MySQL e as instruções do README.md.","Falha na inicialização",JOptionPane.ERROR_MESSAGE);}});}}
