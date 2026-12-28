package br.com.etapa1.estoque.ui;

import br.com.etapa1.estoque.model.*;
import br.com.etapa1.estoque.service.EstoqueService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class TelaPrincipal extends JFrame {
    private final EstoqueService service;
    private final CardLayout cards=new CardLayout();
    private final JPanel area=new JPanel(cards);
    private final JLabel status=new JLabel("Sistema pronto para uso.");
    private final ProdutosPanel produtosPanel;
    private final MovimentacoesPanel movimentosPanel;
    private final DashboardPanel dashboard;

    public TelaPrincipal(EstoqueService service){
        this.service=service;
        setTitle("Controle de Estoque");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000,650));setSize(1180,760);setLocationRelativeTo(null);
        getContentPane().setBackground(Estilo.FUNDO);setLayout(new BorderLayout());
        JPanel menu=new JPanel();menu.setBackground(new Color(241,244,248));menu.setPreferredSize(new Dimension(215,0));
        menu.setBorder(new EmptyBorder(22,14,18,14));menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        JLabel marca=new JLabel("CONTROLE DE ESTOQUE");marca.setFont(new Font("SansSerif",Font.BOLD,15));marca.setForeground(Estilo.MARINHO);
        marca.setBorder(new EmptyBorder(0,5,25,0));menu.add(marca);
        adicionarMenu(menu,"Visão geral","dashboard");adicionarMenu(menu,"Produtos","produtos");
        adicionarMenu(menu,"Movimentações","movimentos");adicionarMenu(menu,"Categorias","categorias");
        adicionarMenu(menu,"Fornecedores","fornecedores");menu.add(Box.createVerticalGlue());
        JLabel versao=new JLabel("Projeto Integrador • Etapa 4");versao.setForeground(Estilo.CINZA);menu.add(versao);
        dashboard=new DashboardPanel();produtosPanel=new ProdutosPanel();movimentosPanel=new MovimentacoesPanel();
        area.add(dashboard,"dashboard");area.add(produtosPanel,"produtos");area.add(movimentosPanel,"movimentos");
        area.add(painelCadastros("Categorias",true),"categorias");area.add(painelCadastros("Fornecedores",false),"fornecedores");
        add(menu,BorderLayout.WEST);add(area,BorderLayout.CENTER);
        status.setBorder(new EmptyBorder(8,14,8,14));status.setForeground(Estilo.CINZA);add(status,BorderLayout.SOUTH);
        mostrar("dashboard");
    }
    private void adicionarMenu(JPanel menu,String nome,String chave){
        JButton b=Estilo.botao(nome,false);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(190,44));
        b.addActionListener(e->mostrar(chave));menu.add(b);menu.add(Box.createVerticalStrut(8));
    }
    private void mostrar(String chave){
        cards.show(area,chave);
        if(chave.equals("dashboard"))dashboard.atualizar();
        if(chave.equals("produtos"))produtosPanel.atualizar();
        if(chave.equals("movimentos"))movimentosPanel.atualizar();
        status.setText("Seção: "+chave.substring(0,1).toUpperCase()+chave.substring(1));
    }
    private JPanel painelCadastros(String titulo,boolean categoria){
        JPanel p=base(titulo,"Cadastre e consulte "+(categoria?"categorias.":"fornecedores.") );
        DefaultListModel<String> model=new DefaultListModel<>();JList<String> lista=new JList<>(model);
        Runnable atualizar=()->{model.clear();for(String s:(categoria?service.getCategorias():service.getFornecedores()))model.addElement(s);};
        JTextField nome=new JTextField(24);Estilo.campo(nome);
        JButton adicionar=Estilo.botao("Adicionar",true);
        adicionar.addActionListener(e->{String v=nome.getText().trim();if(v.isEmpty()){erro("Informe um nome.");return;}
            if(categoria)service.adicionarCategoria(v);else service.adicionarFornecedor(v);
            nome.setText("");atualizar.run();status.setText("Cadastro atualizado.");});
        JPanel linha=new JPanel(new FlowLayout(FlowLayout.LEFT));linha.setBackground(Color.WHITE);
        linha.add(new JLabel(categoria?"Nome da categoria:":"Nome do fornecedor:"));linha.add(nome);linha.add(adicionar);
        p.add(linha,BorderLayout.NORTH);p.add(new JScrollPane(lista),BorderLayout.CENTER);atualizar.run();return p;
    }
    private JPanel base(String titulo,String subtitulo){
        JPanel p=new JPanel(new BorderLayout(12,18));p.setBackground(Estilo.FUNDO);p.setBorder(new EmptyBorder(28,30,25,30));
        JPanel cab=new JPanel();cab.setOpaque(false);cab.setLayout(new BoxLayout(cab,BoxLayout.Y_AXIS));
        cab.add(Estilo.titulo(titulo));JLabel sub=new JLabel(subtitulo);sub.setForeground(Estilo.CINZA);sub.setBorder(new EmptyBorder(6,0,0,0));cab.add(sub);
        p.add(cab,BorderLayout.NORTH);return p;
    }
    private JPanel superficie(){JPanel p=new JPanel(new BorderLayout(10,10));p.setBackground(Color.WHITE);p.setBorder(new CompoundBorder(new LineBorder(Estilo.BORDA),new EmptyBorder(16,16,16,16)));return p;}
    private void erro(String msg){JOptionPane.showMessageDialog(this,msg,"Atenção",JOptionPane.WARNING_MESSAGE);}
    private void sucesso(String msg){JOptionPane.showMessageDialog(this,msg,"Concluído",JOptionPane.INFORMATION_MESSAGE);}

    private class DashboardPanel extends JPanel{
        private final JLabel total=new JLabel(),baixo=new JLabel(),unidades=new JLabel(),movs=new JLabel();
        private final DefaultTableModel model=modelo("Produto","Categoria","Quantidade","Situação");
        DashboardPanel(){setLayout(new BorderLayout(15,18));setBackground(Estilo.FUNDO);setBorder(new EmptyBorder(28,30,25,30));
            JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);head.add(Estilo.titulo("Visão geral"),BorderLayout.NORTH);
            JLabel s=new JLabel("Resumo do estoque e alertas importantes.");s.setForeground(Estilo.CINZA);head.add(s,BorderLayout.SOUTH);add(head,BorderLayout.NORTH);
            JPanel corpo=new JPanel(new BorderLayout(12,16));corpo.setOpaque(false);JPanel metricas=new JPanel(new GridLayout(1,3,12,12));metricas.setOpaque(false);
            metricas.add(cartao("Produtos cadastrados",total));metricas.add(cartao("Estoque baixo (≤ 5)",baixo));metricas.add(cartao("Unidades em estoque",unidades));
            corpo.add(metricas,BorderLayout.NORTH);JTable t=new JTable(model);configTabela(t);JPanel tabela=superficie();tabela.add(new JLabel("Produtos que precisam de atenção"),BorderLayout.NORTH);tabela.add(new JScrollPane(t),BorderLayout.CENTER);corpo.add(tabela,BorderLayout.CENTER);add(corpo,BorderLayout.CENTER);
        }
        JPanel cartao(String nome,JLabel valor){JPanel p=superficie();JLabel l=new JLabel(nome);l.setForeground(Estilo.CINZA);valor.setFont(new Font("SansSerif",Font.BOLD,26));valor.setForeground(Estilo.MARINHO);p.add(l,BorderLayout.NORTH);p.add(valor,BorderLayout.CENTER);return p;}
        void atualizar(){total.setText(""+service.getProdutos().size());baixo.setText(""+service.estoqueBaixo());unidades.setText(""+service.totalUnidades());model.setRowCount(0);
            for(Produto p:service.getProdutos())if(p.getQuantidade()<=5)model.addRow(new Object[]{p.getNome(),p.getCategoria(),p.getQuantidade(),"Estoque baixo"});}
    }
    private class ProdutosPanel extends JPanel{
        private final DefaultTableModel model=modelo("ID","Produto","Categoria","Preço","Quantidade","Fornecedor");
        private final JTable tabela=new JTable(model);private final JTextField busca=new JTextField(22);
        ProdutosPanel(){setLayout(new BorderLayout(14,15));setBackground(Estilo.FUNDO);setBorder(new EmptyBorder(28,30,25,30));
            JPanel cab=new JPanel(new BorderLayout());cab.setOpaque(false);cab.add(Estilo.titulo("Produtos"),BorderLayout.NORTH);
            JLabel sub=new JLabel("Pesquise, consulte e mantenha os produtos cadastrados.");sub.setForeground(Estilo.CINZA);cab.add(sub,BorderLayout.SOUTH);add(cab,BorderLayout.NORTH);
            JPanel conteudo=superficie();JPanel topo=new JPanel(new FlowLayout(FlowLayout.LEFT));topo.setBackground(Color.WHITE);
            Estilo.campo(busca);topo.add(new JLabel("Buscar:"));topo.add(busca);JButton novo=Estilo.botao("+ Novo produto",true);topo.add(novo);
            conteudo.add(topo,BorderLayout.NORTH);configTabela(tabela);conteudo.add(new JScrollPane(tabela),BorderLayout.CENTER);
            JPanel acoes=new JPanel(new FlowLayout(FlowLayout.RIGHT));acoes.setBackground(Color.WHITE);
            JButton editar=Estilo.botao("Editar selecionado",false),excluir=Estilo.botao("Excluir selecionado",false);
            acoes.add(editar);acoes.add(excluir);conteudo.add(acoes,BorderLayout.SOUTH);add(conteudo,BorderLayout.CENTER);
            busca.addActionListener(e->atualizar());busca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){atualizar();}public void removeUpdate(javax.swing.event.DocumentEvent e){atualizar();}public void changedUpdate(javax.swing.event.DocumentEvent e){atualizar();}});
            novo.addActionListener(e->editarProduto(null));editar.addActionListener(e->{Produto p=selecionado();if(p!=null)editarProduto(p);});
            excluir.addActionListener(e->{Produto p=selecionado();if(p!=null&&JOptionPane.showConfirmDialog(TelaPrincipal.this,"Excluir "+p.getNome()+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){service.excluirProduto(p.getId());atualizar();dashboard.atualizar();}});
        }
        Produto selecionado(){int row=tabela.getSelectedRow();if(row<0){erro("Selecione um produto na tabela.");return null;}return service.buscarPorId((int)model.getValueAt(tabela.convertRowIndexToModel(row),0));}
        void atualizar(){model.setRowCount(0);String q=busca.getText().trim().toLowerCase();
            for(Produto p:service.getProdutos())if(p.getNome().toLowerCase().contains(q)||(""+p.getId()).equals(q))model.addRow(new Object[]{p.getId(),p.getNome(),p.getCategoria(),moeda(p.getPreco()),p.getQuantidade(),p.getFornecedor()});}
        void editarProduto(Produto original){
            JTextField nome=new JTextField(original==null?"":original.getNome(),22),desc=new JTextField(original==null?"":original.getDescricao(),22);
            JTextField preco=new JTextField(original==null?"":String.valueOf(original.getPreco()),10),qtd=new JTextField(original==null?"0":String.valueOf(original.getQuantidade()),10);
            JComboBox<String> cat=new JComboBox<>(service.getCategorias().toArray(new String[0])),forn=new JComboBox<>(service.getFornecedores().toArray(new String[0]));
            if(original!=null){cat.setSelectedItem(original.getCategoria());forn.setSelectedItem(original.getFornecedor());}
            JPanel form=new JPanel(new GridLayout(0,2,8,8));form.add(new JLabel("Nome *"));form.add(nome);form.add(new JLabel("Descrição"));form.add(desc);form.add(new JLabel("Preço (R$) *"));form.add(preco);form.add(new JLabel("Quantidade *"));form.add(qtd);form.add(new JLabel("Categoria"));form.add(cat);form.add(new JLabel("Fornecedor"));form.add(forn);
            int r=JOptionPane.showConfirmDialog(TelaPrincipal.this,form,original==null?"Novo produto":"Editar produto",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(r==JOptionPane.OK_OPTION)try{double v=Double.parseDouble(preco.getText().trim().replace(",","."));int n=Integer.parseInt(qtd.getText().trim());
                if(original==null)service.adicionarProduto(nome.getText(),desc.getText(),v,n,(String)cat.getSelectedItem(),(String)forn.getSelectedItem());
                else service.atualizarProduto(original.getId(),nome.getText(),desc.getText(),v,n,(String)cat.getSelectedItem(),(String)forn.getSelectedItem());
                atualizar();dashboard.atualizar();status.setText("Produto salvo com sucesso.");
            }catch(NumberFormatException ex){erro("Preço e quantidade devem ser numéricos.");}catch(IllegalArgumentException ex){erro(ex.getMessage());}
        }
    }
    private class MovimentacoesPanel extends JPanel{
        private final DefaultTableModel model=modelo("Data","Produto","Tipo","Quantidade","Observação");
        private final JTable tabela=new JTable(model);
        MovimentacoesPanel(){setLayout(new BorderLayout(14,15));setBackground(Estilo.FUNDO);setBorder(new EmptyBorder(28,30,25,30));
            JPanel cab=new JPanel(new BorderLayout());cab.setOpaque(false);cab.add(Estilo.titulo("Movimentações"),BorderLayout.NORTH);JLabel sub=new JLabel("Registre entradas e saídas com conferência do saldo.");sub.setForeground(Estilo.CINZA);cab.add(sub,BorderLayout.SOUTH);add(cab,BorderLayout.NORTH);
            JPanel c=superficie();configTabela(tabela);c.add(new JScrollPane(tabela),BorderLayout.CENTER);
            JButton nova=Estilo.botao("Nova movimentação",true);JPanel rod=new JPanel(new FlowLayout(FlowLayout.RIGHT));rod.setBackground(Color.WHITE);rod.add(nova);c.add(rod,BorderLayout.SOUTH);add(c,BorderLayout.CENTER);
            nova.addActionListener(e->novaMovimentacao());
        }
        void atualizar(){model.setRowCount(0);for(Movimentacao m:service.getMovimentacoes())model.addRow(new Object[]{m.getDataFormatada(),m.getProduto(),m.getTipo(),m.getQuantidade(),m.getObservacao()});}
        void novaMovimentacao(){
            if(service.getProdutos().isEmpty()){erro("Cadastre um produto antes de movimentar o estoque.");return;}
            JComboBox<Produto> produto=new JComboBox<>(service.getProdutos().toArray(new Produto[0]));
            produto.setRenderer((list,value,index,selected,focus)->new JLabel(value==null?"":value.getNome()+" (saldo: "+value.getQuantidade()+")"));
            JComboBox<String> tipo=new JComboBox<>(new String[]{"Entrada","Saída"});JTextField qtd=new JTextField("1",8),obs=new JTextField(18);
            JPanel form=new JPanel(new GridLayout(0,2,8,8));form.add(new JLabel("Produto"));form.add(produto);form.add(new JLabel("Tipo"));form.add(tipo);form.add(new JLabel("Quantidade"));form.add(qtd);form.add(new JLabel("Observação"));form.add(obs);
            if(JOptionPane.showConfirmDialog(TelaPrincipal.this,form,"Nova movimentação",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION)
                try{Produto p=(Produto)produto.getSelectedItem();int n=Integer.parseInt(qtd.getText().trim());service.movimentar(p.getId(),(String)tipo.getSelectedItem(),n,obs.getText());
                    atualizar();produtosPanel.atualizar();dashboard.atualizar();status.setText("Movimentação registrada.");sucesso("Movimentação registrada. Saldo atualizado: "+p.getQuantidade()+".");
                }catch(NumberFormatException ex){erro("Informe uma quantidade inteira.");}catch(IllegalArgumentException ex){erro(ex.getMessage());}
        }
    }
    private static DefaultTableModel modelo(String... colunas){return new DefaultTableModel(colunas,0){public boolean isCellEditable(int r,int c){return false;}};}
    private static void configTabela(JTable t){t.setRowHeight(30);t.setFont(new Font("SansSerif",Font.PLAIN,13));t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);}
    private static String moeda(double v){return NumberFormat.getCurrencyInstance(new Locale("pt","BR")).format(v);}
}
