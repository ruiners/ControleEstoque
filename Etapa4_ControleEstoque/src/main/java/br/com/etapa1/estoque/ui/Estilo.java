package br.com.etapa1.estoque.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public final class Estilo {
    public static final Color AZUL=new Color(36,87,167), MARINHO=new Color(23,54,93),
        FUNDO=new Color(244,246,248), TEXTO=new Color(32,40,51), CINZA=new Color(89,101,121),
        BORDA=new Color(213,220,229), VERDE=new Color(35,122,75), VERMELHO=new Color(180,35,24);
    private Estilo(){}
    public static JButton botao(String texto, boolean primario){
        JButton b=new JButton(texto); b.setFocusPainted(true); b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setForeground(primario?Color.WHITE:TEXTO); b.setBackground(primario?AZUL:Color.WHITE);
        b.setBorder(new CompoundBorder(new LineBorder(primario?AZUL:BORDA,1,true),new EmptyBorder(9,14,9,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    public static JLabel titulo(String texto){JLabel l=new JLabel(texto);l.setFont(new Font("SansSerif",Font.BOLD,23));l.setForeground(MARINHO);return l;}
    public static void campo(JComponent c){c.setFont(new Font("SansSerif",Font.PLAIN,14));c.setBorder(new CompoundBorder(new LineBorder(BORDA),new EmptyBorder(7,8,7,8)));}
}
