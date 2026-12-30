package nav;

import java.awt.*;
import javax.swing.*;

public class Preview {
    static Board sample(){
        Model m=new Model();
        m.members=true;m.bank=true;
        for(Model.Job j:Model.JOBS){
            m.levels.put(j.skill,65);
            for(int id:j.inputs){
                m.stock.put(id,300L);
                m.prices.put(id,100L);
            }
            m.prices.put(j.product,100L*j.inputs.length+75L+j.level);
        }
        Board board=new Board(true);
        board.updateModel(m);return board;
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            JFrame frame=new JFrame("Profit Navigator | Demo");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JPanel wrap=new JPanel(new BorderLayout());
            wrap.setBackground(Board.BG);wrap.add(sample(),BorderLayout.NORTH);
            JScrollPane scroll=new JScrollPane(wrap);
            scroll.getVerticalScrollBar().setUnitIncrement(22);
            frame.add(scroll);frame.setSize(320,720);frame.setLocationRelativeTo(null);frame.setVisible(true);
        });
    }
}
