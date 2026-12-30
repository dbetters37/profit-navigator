package nav;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static nav.Board.*;
import static nav.Activity.*;
import nav.Activity.Quote;
import nav.Activity.Result;

/** EDT-owned activity log. Each method retains its last reviewed result, only until logout. */
final class Journal {
    final Map<Activity,Result> saved=new LinkedHashMap<>();
    private final boolean demo;
    private final Runnable refresh;
    private final Consumer<String> select;
    private final JPanel parent;
    private Activity expanded;
    private Activity.Counter counter;
    private Model data;
    private int compostIndex;
    private int generation;

    Journal(JPanel parent,boolean demo,Runnable refresh,Consumer<String> select){
        this.parent=parent;this.demo=demo;this.refresh=refresh;this.select=select;
    }
    void update(Model next) {
        if(next==null){
            saved.clear();expanded=null;counter=null;generation++;
        } else if(counter!=null)counter.observe(data,next);
        data=next;
    }
    private static void space(JPanel p){p.add(Box.createVerticalStrut(6));}
    private static JButton action(String title,Runnable run) {
        JButton b=new JButton(title);
        b.setFont(new Font("Dialog",Font.PLAIN,12));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMargin(new Insets(3,7,3,7));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e->run.run());
        return b;
    }
    private static JPanel panel(Color color) {
        JPanel p=stack(color);
        p.setMaximumSize(new Dimension(500,Short.MAX_VALUE));
        p.setBorder(new EmptyBorder(7,8,7,8));
        return p;
    }
    private static JButton title(String text,Runnable run){
        JButton b=action(text,run);
        b.setForeground(TEXT);b.setContentAreaFilled(false);b.setBorder(new EmptyBorder(2,0,3,0));
        b.setFont(new Font("Dialog",Font.BOLD,13));
        b.setMaximumSize(new Dimension(500,25));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }
    private void open(Activity a) {
        expanded=a;select.accept(a.skill);refresh.run();
    }
    void top(JPanel list,String skill){
        if(counter!=null){
            Activity.Counter active=counter;
            Activity a=active.method();
            JPanel p=panel(TOP);
            p.add(label(active.stopped?"AWAITING REVIEW":"COUNTING",MINT,10));
            p.add(label(a.name,TEXT,14));
            p.add(label(fmt(active.count)+" "+a.unit,DIM,12));
            p.add(action(active.stopped?"Review count":"Stop and review",()->{
                active.finish(System.nanoTime());refresh.run();edit(a,active);
            }));
            if(active.stopped)p.add(action("Discard count",()->{counter=null;refresh.run();}));
            space(list); list.add(p);
        }
        if(!Model.ALL.equals(skill))return;
        space(list);
        JPanel summary=panel(CARD);
        summary.add(label("RUNS & SESSIONS",MINT,10));
        for(String tool:SKILLS) {
            long n=saved.keySet().stream().filter(a->a.skill.equals(tool)).count();
            summary.add(title("›  "+tool+(n>0?"  ("+n+")":""),()->select.accept(tool)));
        }
        if(!saved.isEmpty()){
            space(summary);
            summary.add(label("LAST RESULTS",GOLD,10));
            saved.forEach((a,r)->{
                summary.add(title(a.name,()->open(a)));
                summary.add(label(fmt(r.net)+(a.farm()?" GP/run":" GP/session"),TEXT,12));
                if(r.hourly!=null)summary.add(label(fmt(r.hourly)+" GP/hr pace",DIM,11));
            });
        }
        list.add(summary);
        space(list);
        list.add(label("HOURLY ESTIMATES",DIM,10));
    }
    void render(JPanel list,String skill,boolean showLocked,boolean ready) {
        space(list);
        if(FARM.equals(skill)){
            list.add(note("Profit per run. Include dead crops in the patch count.",DIM));
            space(list);
            JComboBox<String> kind=new JComboBox<>(COMPOST_LABELS);
            kind.setSelectedIndex(compostIndex);
            kind.setMaximumSize(new Dimension(500,26));kind.setAlignmentX(Component.LEFT_ALIGNMENT);
            kind.addActionListener(e->{compostIndex=kind.getSelectedIndex();refresh.run();});
            list.add(kind);
        } else {
            list.add(note("Include misses. Pace appears after 5 minutes.",DIM));
        }
        List<Activity> rows=new ArrayList<>();
        for(Activity a:ALL) {
            if(!skill.equals(a.skill) || (!showLocked&&!a.available(data)))continue;
            if(ready && !saved.containsKey(a) && (!a.available(data)||a.farm()&&sets(a)==0))continue;
            rows.add(a);
        }
        rows.sort(Comparator.comparingInt((Activity a)->!a.available(data)?2:saved.containsKey(a)?0:1)
            .thenComparingLong(a->{Result r=saved.get(a);return r==null?0:r.hourly!=null?-r.hourly:a.farm()?-r.net:0;}));
        if(rows.isEmpty())list.add(note("No matches. Show locked methods or check supplies.",GOLD));
        for(Activity a:rows)card(list,a);
    }
    private long sets(Activity a) {
        int compost=COMPOST[compostIndex];
        return Math.min(data.stock.getOrDefault(a.seed,0L),compost==0?Long.MAX_VALUE:data.stock.getOrDefault(compost,0L));
    }
    private void card(JPanel list,Activity a) {
        Result r=saved.get(a);
        boolean available=a.available(data);
        JPanel p=panel(r!=null && r.net>0?TOP:CARD);
        p.add(title((expanded==a?"−  ":"+  ")+a.name,()->{expanded=expanded==a?null:a;refresh.run();}));
        p.add(label(a.skill+" "+a.level+"  •  P2P"+(available?"":"  •  Locked"),DIM,11));
        if(a.needsQuest(data))p.add(note("Requires "+SUN,GOLD));
        if(r!=null){
            p.add(label(fmt(r.net)+(a.farm()?" GP/run":" GP/session"),r.net>0?MINT:GOLD,14));
            if(r.hourly!=null)p.add(label(fmt(r.hourly)+" GP/hr pace",TEXT,12));
            p.add(note(a.farm()?fmt(r.sample.count)+" herbs / "+r.sample.patches+(r.sample.patches==1?" patch":" patches"):
                fmt(r.sample.count)+" "+a.unit+" / "+new java.text.DecimalFormat("0.##").format(r.sample.minutes)+" min",DIM));
            if(a.pack>0)p.add(note(r.packs+(r.packs==1?" pack":" packs")+" • "+r.remainder+" left over",GOLD));
        }
        Quote q=a.new Quote(data,COMPOST[compostIndex]);
        if(r==null || expanded==a) {
            if(!q.known)p.add(label("Price unavailable",GOLD,12));
            else if(a.farm()) {
                p.add(label(fmt(q.material)+" GP/patch",TEXT,13));
                p.add(label("Break even: "+q.breakEven(1,0)+" herbs",MINT,12));
                p.add(label(fmt(sets(a))+" planting sets",DIM,11));
            } else if(a.pack>0){
                p.add(label(fmt(q.perUnit)+" GP per pack",MINT,13));
                p.add(label(a.pack+" "+a.unit+" per pack",DIM,12));
            } else {
                boolean twice=a.thief() && fullRogue(data);
                p.add(label(fmt(q.perUnit*(twice?2:1))+(a.thief()?" GP/success":" GP/top"),MINT,13));
                if(twice)p.add(label("Full rogue outfit",DIM,11));
            }
        }
        if(expanded==a){
            space(p); p.add(note(a.tip,TEXT));
            if(a.paladin())p.add(note("80 coins + 2 chaos runes per base pick. Only runes incur tax.",DIM));
            if(a.pack>0)p.add(note("Only complete packs from this session count. Keep remainders for later.",DIM));
            if(a.farm() && q.known)p.add(note(fmt(q.perItem)+" GP per herb after tax.",DIM));
            if(r!=null){
                space(p);
                p.add(label("SAVED BREAKDOWN",GOLD,10));
                if(a.farm()) {
                    p.add(note(COMPOST_LABELS[compostIndex(r.sample.compost)]+" • "+fmt(r.quote.material)+" GP/patch",DIM));
                    p.add(note("Run break-even: "+fmt(r.quote.breakEven(r.sample.patches,r.sample.extras))+" herbs",DIM));
                }
                if(a.thief())p.add(label(fmt(r.sample.bonus)+" double drops",DIM,12));
                p.add(label("Gross   "+fmt(r.gross)+" GP",TEXT,12));
                p.add(label("GE tax   "+fmt(r.fee)+" GP",DIM,12));
                p.add(label("Costs   "+fmt(r.cost)+" GP",DIM,12));
            }
            if(available && q.known){
                space(p);
                if(!demo && counter==null){
                    p.add(action("Start counting",()->{counter=a.new Counter(System.nanoTime());refresh.run();}));
                    p.add(note("Review before saving. Avoid trades and withdrawals.",DIM));space(p);
                }
                if(counter==null || counter.method()!=a) p.add(action(r==null?(a.farm()?"Log harvest":"Log session"):"Edit result",()->edit(a,null)));
            }
            if(r!=null)p.add(action("Clear result",()->{saved.remove(a);refresh.run();}));
        }
        space(list);list.add(p);
    }
    private static int compostIndex(int id){
        for(int i=0;i<COMPOST.length;i++)if(COMPOST[i]==id)return i;
        return 0;
    }
    private static JTextField field(JPanel panel,String name,String value){
        panel.add(new JLabel(name));
        JTextField input=new JTextField(value,12);
        panel.add(input);return input;
    }
    private static int parse(JTextField field){return Integer.parseInt(field.getText().trim().replace(",",""));}
    void save(Activity a, Sample s, Activity.Counter live) {
        if(data==null || !a.available(data))throw new IllegalArgumentException("This activity is locked.");
        saved.put(a,a.new Result(data,s));
        if(live!=null)counter=null;
        if(a.farm())compostIndex=compostIndex(s.compost);
        open(a);
    }
    private void edit(Activity a,Activity.Counter live) {
        int session=generation;
        Sample old=live==null && saved.containsKey(a)?saved.get(a).sample:null;
        JPanel form=new JPanel(new GridLayout(0,1,4,4));
        JTextField count=field(form,a.farm()?"Grimy herbs harvested (zero is valid)":a.thief()?"Successful picks (count each once)":"Collected "+a.unit,
            live!=null?""+live.count:old==null?"":""+old.count);
        JTextField patches=a.farm()?field(form,"Patches planted, including dead crops",old==null?"":""+old.patches):null;
        JComboBox<String> compost=new JComboBox<>(COMPOST_LABELS);
        if(a.farm()){
            compost.setSelectedIndex(old==null?compostIndex:compostIndex(old.compost));
            form.add(new JLabel("Compost per planted patch"));form.add(compost);
        }
        JTextField bonus=a.thief()?field(form,"Of those, how many gave double loot?",
            live!=null?""+live.bonus:old==null?(fullRogue(data)?"":"0"):""+old.bonus):null;
        boolean rogue=fullRogue(data);
        if(a.thief()&&rogue)form.add(new JLabel("Full rogue gear: leave blank for all."));
        JTextField minutes=!a.farm()?field(form,"Elapsed minutes (including breaks)",
            live!=null?""+live.elapsed:old==null?"":""+old.minutes):null;
        JTextField extra=field(form,a.farm()?"Extra GP costs, excluding seeds and compost":"Total GP costs (food, fees, travel, etc.)",
            old==null?""+a.initialCost():""+old.extras);
        while(true){
            int choice=JOptionPane.showConfirmDialog(parent,form,a.name+" • Review totals",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(choice!=JOptionPane.OK_OPTION || data==null || session!=generation)return;
            try{
                int n=parse(count);
                int doubleDrops=bonus==null?0:rogue && bonus.getText().isBlank()?n:parse(bonus);
                Sample s=new Sample(n,patches==null?0:parse(patches),doubleDrops,
                    a.farm()?COMPOST[compost.getSelectedIndex()]:0,
                    minutes==null?0:Double.parseDouble(minutes.getText().trim()),parse(extra));
                save(a,s,live);return;
            } catch(NumberFormatException bad) {
                JOptionPane.showMessageDialog(parent,"Enter whole counts and costs. Minutes can include a decimal.");
            } catch(IllegalArgumentException bad){
                JOptionPane.showMessageDialog(parent,bad.getMessage());
            }
        }
    }
}
