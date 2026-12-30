package nav;

import java.awt.*;
import java.util.*;
import java.util.stream.Stream;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static net.runelite.api.gameval.ItemID.COINS;
import static net.runelite.api.gameval.ItemID.MCANNONBALL;

@SuppressWarnings("serial")
final class Board extends JPanel {
    static final Color MINT=new Color(0x63E4BC), GOLD=new Color(0xffcd76),
        TEXT=new Color(0xf2f6fa), DIM=new Color(0xb1bfce), BG=new Color(0x141b25),
        CARD=new Color(0x222e3e), TOP=new Color(0x173c39);
    private final JComboBox<String> filter=new JComboBox<>(Stream.concat(Stream.of(Model.ALL),
        Stream.concat(Model.JOBS.stream().map(j->j.skill),Activity.SKILLS.stream()).distinct().sorted()).toArray(String[]::new));
    private final JCheckBox ready=new JCheckBox("Skip missing inputs"), locked=new JCheckBox("Include locked methods");
    private final JLabel state=label("",DIM,12);
    private final JPanel list=stack(BG);
    private final Map<Model.Job,Integer> rates=new HashMap<>();
    private final Map<Model.Job,Model.Batch> batches=new HashMap<>();
    private final boolean demo;
    final Journal journal;
    private Model data;
    private Model.Job expanded;

    Board(boolean demo) {
        this.demo=demo;
        journal=new Journal(this,demo,this::render,filter::setSelectedItem);
        setBackground(BG);
        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10,8,8,8));
        add(label("PROFIT  /  NAVIGATOR",MINT,15));
        add(label(demo?"PREVIEW   •   30 DEC 2026":"0.3.0   •   GE ESTIMATES",GOLD,11));
        add(Box.createVerticalStrut(6));
        add(state);
        add(Box.createVerticalStrut(6));
        filter.setAlignmentX(LEFT_ALIGNMENT);
        filter.setMaximumSize(new Dimension(500,28));
        filter.addActionListener(e->{expanded=null;render();});
        add(filter);
        for(JCheckBox box:new JCheckBox[]{ready,locked}) {
            box.setAlignmentX(LEFT_ALIGNMENT); box.setOpaque(false);
            box.setForeground(TEXT); box.setFont(font(12));
            box.addActionListener(e->render()); add(box);
        }
        add(label("Click a method for details",DIM,11));
        add(list);
        render();
    }
    private static Font font(int n){return new Font("Dialog",n>=14?Font.BOLD:Font.PLAIN,n);}
    static JLabel label(String s,Color c,int n){
        JLabel l=new JLabel(s); l.setForeground(c); l.setFont(font(n)); l.setAlignmentX(LEFT_ALIGNMENT);return l;
    }
    static JPanel stack(Color c){
        JPanel p=new JPanel(); p.setBackground(c); p.setAlignmentX(LEFT_ALIGNMENT);
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;
    }
    static String fmt(long value){return String.format(Locale.US,"%,d",value);}
    static JLabel note(String s,Color color){
        return label("<html><body width='128'>"+s+"</body></html>",color,12);
    }
    void updateModel(Model next) {
        journal.update(next);
        if(next==null) {
            batches.clear(); rates.clear(); expanded=null;
        } else if(data!=null) {
            if(data.bank==next.bank && data.members==next.members && data.levels.equals(next.levels)
                && data.stock.equals(next.stock) && data.bag.equals(next.bag) && data.bankOpen==next.bankOpen && data.prices.equals(next.prices)
                && data.worn.equals(next.worn) && data.quests.equals(next.quests)
                && data.buyPrices.equals(next.buyPrices) && data.alchValues.equals(next.alchValues))return;
            if(!Objects.equals(data.levels.get(Model.COOK),next.levels.get(Model.COOK))
                || !data.worn.equals(next.worn)) batches.clear();
        }
        data=next;
        render();
    }
    private void render() {
        list.removeAll();
        if(data==null)state.setText("Log in to see your skills");
        else {
            String skill=(String)filter.getSelectedItem();
            String detail=Model.ALL.equals(skill)?"":("   •   Lv "+data.levels.getOrDefault(skill,0));
            state.setText((data.members?"P2P":"F2P")+(demo?"  •  Sample bank":data.bank?"  •  Bank + inv":"  •  Open bank")+detail);
            journal.top(list,skill);
            if(Activity.SKILLS.contains(skill)) {
                journal.render(list,skill,locked.isSelected(),ready.isSelected());
                revalidate();repaint();return;
            }
            java.util.List<Model.Result> rows=data.rank(rates,batches,skill,locked.isSelected(),ready.isSelected());
            if(rows.isEmpty())list.add(note("No matches. Show locked methods or check your supplies.",GOLD));
            for(Model.Result r:rows)card(r,r==rows.get(0) && r.priced && r.unlocked && r.hour>0);
        }
        revalidate();repaint();
    }
    private void card(Model.Result r,boolean best) {
        Model.Job j=r.job;
        JPanel p=stack(best?TOP:CARD);
        p.setMaximumSize(new Dimension(500,Short.MAX_VALUE));
        p.setBorder(new EmptyBorder(7,8,8,8));
        if(best)p.add(label("TOP ESTIMATE",MINT,10));
        JButton name=new JButton((expanded==j?"−  ":"+  ")+j.name);
        name.setFont(j.name.length()>17?font(14).deriveFont(13f):font(14)); name.setForeground(TEXT); name.setContentAreaFilled(false);
        name.setMaximumSize(new Dimension(500,26));name.setHorizontalAlignment(SwingConstants.LEFT);
        name.setBorder(new EmptyBorder(3,0,3,0));name.setAlignmentX(LEFT_ALIGNMENT);
        name.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        name.addActionListener(e->{expanded=expanded==j?null:j;render();});
        p.add(name);
        p.add(label(j.skill+" "+j.level+(j.members?"  •  P2P":"")+(r.unlocked?"":"  •  Locked"),DIM,11));
        if(r.questMissing)p.add(label("Requires "+j.quest(),GOLD,11));
        if(r.priced)p.add(label(fmt(r.hour)+" GP/hr",r.unlocked&&r.hour>0?MINT:GOLD,15));
        else p.add(label(r.knownPrices?"Enter a cooking batch":"Price unavailable",GOLD,13));
        p.add(label((rates.containsKey(j)?"Yours":"Est.")+"  "+fmt(r.rate)+" "+j.unit()+"/hr",DIM,12));
        if(r.thinVolume())p.add(note("Sample trade volume below this pace.",GOLD));
        if(r.output>1)p.add(label(fmt((long)r.rate*r.output)+" produced/hr",TEXT,12));
        if(!r.consumed.isEmpty())p.add(label(fmt(r.units)+" sets available",DIM,12));
        if(r.batch!=null)p.add(label(fmt(r.batch.successes)+" of "+fmt(r.batch.attempts)+" cooked",GOLD,12));
        if(expanded==j)details(p,r);
        list.add(Box.createVerticalStrut(6));list.add(p);
    }
    private void details(JPanel p,Model.Result r) {
        Model.Job j=r.job;
        p.add(Box.createVerticalStrut(5));
        p.add(note(j.tip,TEXT));
        p.add(Box.createVerticalStrut(7));
        if(!j.inputs.isEmpty()){
            String unit=j.skill.equals(Model.RC)?"PER ESSENCE":j.product==MCANNONBALL?"PER BAR":"PER ACTION";
            p.add(label(unit,MINT,10));
            j.inputs.forEach((id,n)->{
                String item=data.names.getOrDefault(id,"Item "+id);
                p.add(note(r.consumed.containsKey(id)?n+" × "+item:item+" supplied by staff",DIM));
            });
        }
        if(r.knownPrices){
            if(j.product==COINS)p.add(label("Coins   "+fmt(r.sale)+" GP",DIM,12));
            else {
                p.add(label("Sale   "+(r.output>1?r.output+" × ":"")+fmt(r.sale/r.output)+" GP",DIM,12));
                p.add(label("Tax   "+fmt(r.fee)+" GP",DIM,12));
            }
            p.add(label("Inputs   "+fmt(r.cost)+" GP",DIM,12));
            if(j.skill.equals(Model.COOK) && (r.needsBatch || r.batch!=null)){
                long n=r.breakEven(28);
                p.add(note(n>28?"Loss even without burns.":"Break even with "+n+" of 28 cooked.",GOLD));
                if(r.batch!=null)p.add(note("Batch net: "+fmt((r.sale-r.fee)*r.batch.successes-r.cost*r.batch.attempts)+" GP",TEXT));
            } else p.add(label("Net   "+fmt(r.margin)+" GP",GOLD,12));
            if(!r.consumed.isEmpty()){
                p.add(Box.createVerticalStrut(5));
                p.add(label("To buy for one hour",DIM,11));
                p.add(label(fmt(r.need)+" GP extra",TEXT,12));
            }
        }
        p.add(Box.createVerticalStrut(6));
        JButton edit=new JButton(r.needsBatch?"Enter batch":r.batch==null?"Set pace":"Edit pace and batch");
        edit.setFont(font(12));edit.setAlignmentX(LEFT_ALIGNMENT);
        edit.addActionListener(e->edit(r));
        p.add(edit);
    }
    private void edit(Model.Result r){
        Model.Job j=r.job;
        JPanel form=new JPanel(new GridLayout(0,1,3,3));
        boolean ask=r.needsBatch || r.batch!=null;
        JTextField count=new JTextField(ask?(r.batch==null?"28":Integer.toString(r.batch.attempts)):Integer.toString(r.rate));
        JTextField minutes=new JTextField(ask?"":"60");
        JTextField cooked=new JTextField(r.batch==null?"":Integer.toString(r.batch.successes));
        form.add(new JLabel("Count ("+j.unit()+")"));
        form.add(count);
        if(ask){
            form.add(new JLabel("Successfully cooked from this batch"));
            form.add(cooked);
        }
        form.add(new JLabel(ask?"Minutes (blank keeps current pace)":"Minutes (use 60 for an hourly rate)"));
        form.add(minutes);
        form.add(new JLabel("Current pace: "+fmt(r.rate)+" "+j.unit()+"/hr"));
        Model start=data;
        while(true){
            int choice=JOptionPane.showOptionDialog(this,form,j.name,JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,null,new Object[]{"Apply","Reset","Cancel"},"Apply");
            if(choice==1){
                rates.remove(j);batches.remove(j);render();return;
            }
            if(choice!=0 || data==null)return;
            if(ask && (!data.worn.equals(start.worn) || !Objects.equals(data.levels.get(Model.COOK),start.levels.get(Model.COOK)))){
                JOptionPane.showMessageDialog(this,"Your setup changed. Check the new estimate before entering a batch.");
                return;
            }
            try {
                int actions=Integer.parseInt(count.getText().trim());
                String elapsed=minutes.getText().trim();
                boolean setRate=!ask || !elapsed.isEmpty();
                int speed=setRate?j.hourlyRate(actions,Double.parseDouble(elapsed)):r.rate;
                if(ask)batches.put(j,new Model.Batch(actions,Integer.parseInt(cooked.getText().trim())));
                if(setRate)rates.put(j,speed);
                render();return;
            } catch(NumberFormatException bad) {
                JOptionPane.showMessageDialog(this,"Use whole items and numeric minutes, for example 5 or 2.5.");
            } catch(IllegalArgumentException bad) {
                JOptionPane.showMessageDialog(this,bad.getMessage());
            }
        }
    }
}
