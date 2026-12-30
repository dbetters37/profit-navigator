package nav;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

@SuppressWarnings("serial")
final class Board extends JPanel {
    static final Color MINT=new Color(0x63E4BC), GOLD=new Color(0xffcd76),
        TEXT=new Color(0xf2f6fa), DIM=new Color(0xb1bfce), BG=new Color(0x141b25),
        CARD=new Color(0x222e3e), TOP=new Color(0x173c39);
    private final JComboBox<String> filter=new JComboBox<>(new String[]{"All skills",Model.C,Model.B,Model.F,Model.H,Model.M,Model.W});
    private final JCheckBox ready=new JCheckBox("Skip missing inputs"), locked=new JCheckBox("Include locked methods");
    private final JLabel state=label("",DIM,12);
    private final JPanel list=stack(BG);
    private final Map<Model.Job,Integer> rates=new HashMap<>();
    private Model data;
    private Model.Job expanded;

    Board(boolean demo){
        setBackground(BG);
        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10,8,8,8));
        add(label("PROFIT  /  NAVIGATOR",MINT,15));
        add(label(demo?"SAMPLE DATA   •   PREVIEW":"NONCOMBAT   •   GE ESTIMATES",GOLD,10));
        add(Box.createVerticalStrut(6));
        add(state);
        add(Box.createVerticalStrut(6));
        filter.setAlignmentX(LEFT_ALIGNMENT);
        filter.setMaximumSize(new Dimension(500,28));
        filter.addActionListener(e->render());
        add(filter);
        for(JCheckBox box:new JCheckBox[]{ready,locked}){
            box.setAlignmentX(LEFT_ALIGNMENT); box.setOpaque(false);
            box.setForeground(TEXT); box.setFont(font(12));
            box.addActionListener(e->render()); add(box);
        }
        add(label("Select a method for details",DIM,11));
        add(list);
        render();
    }
    private static Font font(int n){return new Font("Dialog",n>=14?Font.BOLD:Font.PLAIN,n);}
    private static JLabel label(String s,Color c,int n){
        JLabel l=new JLabel(s); l.setForeground(c); l.setFont(font(n)); l.setAlignmentX(LEFT_ALIGNMENT);return l;
    }
    private static JPanel stack(Color c){
        JPanel p=new JPanel(); p.setBackground(c); p.setAlignmentX(LEFT_ALIGNMENT);
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;
    }
    private static String fmt(long value){return String.format(Locale.US,"%,d",value);}
    void updateModel(Model next){
        if(data!=null&&next!=null&&data.bank==next.bank&&data.members==next.members
            &&data.levels.equals(next.levels)&&data.stock.equals(next.stock)&&data.prices.equals(next.prices))return;
        data=next;render();
    }
    private void render(){
        list.removeAll();
        if(data==null)state.setText("Log in to see your skills");
        else {
            state.setText((data.members?"P2P":"F2P")+(data.bank?"  •  Bank + inventory":"  •  Open bank to sync"));
            java.util.List<Model.Result> rows=data.rank(rates,(String)filter.getSelectedItem(),locked.isSelected(),ready.isSelected());
            if(rows.isEmpty())list.add(label("No matches. Adjust filters.",GOLD,12));
            for(Model.Result r:rows)card(r,r==rows.get(0)&&r.priced&&r.unlocked&&r.hour>0);
        }
        revalidate();repaint();
    }
    private void card(Model.Result r,boolean best){
        Model.Job j=r.job;
        JPanel p=stack(best?TOP:CARD);
        p.setMaximumSize(new Dimension(500,Short.MAX_VALUE));
        p.setBorder(new EmptyBorder(7,8,8,8));
        if(best)p.add(label("TOP ESTIMATE",MINT,10));
        JButton name=new JButton((expanded==j?"−  ":"+  ")+j.name);
        name.setFont(font(14));name.setForeground(TEXT);name.setContentAreaFilled(false);
        name.setMaximumSize(new Dimension(500,26));name.setHorizontalAlignment(SwingConstants.LEFT);
        name.setBorder(new EmptyBorder(3,0,3,0));name.setAlignmentX(LEFT_ALIGNMENT);
        name.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        name.addActionListener(e->{expanded=expanded==j?null:j;render();});
        p.add(name);
        p.add(label(j.skill+" "+j.level+(j.members?"  •  P2P":"")+(r.unlocked?"":"  •  Locked"),DIM,11));
        p.add(label(r.priced?fmt(r.hour)+" GP/hr":"Price unavailable",r.priced&&r.hour>0?MINT:GOLD,15));
        p.add(label(j.inputs.length==0?"Gather  •  "+fmt(r.rate)+" per hour":fmt(r.units)+" ready  /  "+fmt(r.rate)+" per hr",DIM,12));
        if(expanded==j){
            p.add(Box.createVerticalStrut(5));
            p.add(label("<html><body width='126'>"+j.tip+"</body></html>",TEXT,12));
            if(r.priced){
                p.add(label("Sale   "+fmt(r.sale)+" GP",DIM,12));
                p.add(label("Tax   "+fmt(Model.tax(r.sale))+" GP",DIM,12));
                p.add(label("Inputs   "+fmt(r.cost)+" GP",DIM,12));
                p.add(label("Net each   "+fmt(r.margin)+" GP",GOLD,12));
                if(j.inputs.length>0){
                    p.add(label("Buy for one hour",DIM,11));
                    p.add(label(fmt(r.need)+" GP extra",TEXT,12));
                }
            }
            JButton edit=new JButton("Set items per hour");
            edit.setFont(font(12));edit.setAlignmentX(LEFT_ALIGNMENT);
            edit.addActionListener(e->{
                String v=JOptionPane.showInputDialog(this,"Items per hour (1–100,000)",Integer.toString(r.rate));
                if(v==null)return;
                try{
                    int n=Integer.parseInt(v.trim());
                    if(n<1||n>100000)throw new NumberFormatException();
                    rates.put(j,n);render();
                }catch(NumberFormatException bad){JOptionPane.showMessageDialog(this,"Enter a whole number from 1 to 100,000.");}
            });
            p.add(edit);
        }
        list.add(Box.createVerticalStrut(6));list.add(p);
    }
}
