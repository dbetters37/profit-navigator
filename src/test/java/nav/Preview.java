package nav;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static net.runelite.api.gameval.ItemID.*;

/** Offline preview. Only the test build includes the snapshot and sample settings. */
public final class Preview {
    static Model scenario(int level,boolean members,boolean quests,int gear,int supply) {
        Model m=new Model();
        m.members=members;
        m.bank=true;
        if(quests)m.quests.addAll(Set.of(Model.CANNON,Model.EAGLES,Model.LOST,Activity.SUN));
        if(gear!=0)m.worn.add(gear);
        for(String skill:Activity.SKILLS)m.levels.put(skill,level);
        for(Activity a:Activity.ALL)if(a.farm())m.stock.put(a.seed,(long)supply);
        for(int id:Activity.COMPOST)if(id>0)m.stock.put(id,(long)supply);
        for(Model.Job j:Model.JOBS){
            m.levels.put(j.skill,level);
            for(int id:j.inputs.keySet())m.stock.put(id,(long)supply);
        }
        try (BufferedReader reader=new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(Preview.class.getResourceAsStream("/hourly.tsv")),StandardCharsets.UTF_8))) {
            reader.readLine();
            String line;
            while((line=reader.readLine())!=null) {
                String[] cols=line.split("\t");
                int id=Integer.parseInt(cols[0]);
                m.names.put(id,cols[1]);
                m.buyPrices.put(id,Long.parseLong(cols[2]));
                m.prices.put(id,Long.parseLong(cols[3]));
                m.alchValues.put(id,Long.parseLong(cols[4]));
                m.buyVolume.put(id,Long.parseLong(cols[5]));
                m.sellVolume.put(id,Long.parseLong(cols[6]));
            }
        } catch(IOException error) {
            throw new UncheckedIOException(error);
        }
        return m;
    }
    static Board sample() {
        Board board=new Board(true);
        board.updateModel(scenario(85,true,true,0,300));
        return board;
    }

    private static JPanel controls(Board board) {
        JPanel top=new JPanel(new GridLayout(4,2,6,5));
        top.setBorder(new EmptyBorder(9,10,9,10));
        JSpinner level=new JSpinner(new SpinnerNumberModel(85,1,99,1));
        JSpinner supply=new JSpinner(new SpinnerNumberModel(300,0,100000,10));
        JCheckBox members=new JCheckBox("Members",true);
        JCheckBox quests=new JCheckBox("Quests done",true);
        int[] ids={0,STAFF_OF_FIRE,STAFF_OF_AIR,STAFF_OF_WATER,GAUNTLETS_OF_COOKING,SKILLCAPE_COOKING};
        JComboBox<String> gear=new JComboBox<>(new String[]{"None","Staff of fire","Staff of air","Staff of water","Cooking gauntlets","Cooking cape"});
        top.add(new JLabel("All skill levels"));top.add(level);
        top.add(new JLabel("Stock per input"));top.add(supply);
        top.add(new JLabel("Equipped"));top.add(gear);
        top.add(members);top.add(quests);
        Runnable refresh=()->board.updateModel(scenario((Integer)level.getValue(),members.isSelected(),
            quests.isSelected(),ids[gear.getSelectedIndex()],(Integer)supply.getValue()));
        level.addChangeListener(e->refresh.run());
        supply.addChangeListener(e->refresh.run());
        gear.addActionListener(e->refresh.run());
        members.addActionListener(e->refresh.run());
        quests.addActionListener(e->refresh.run());
        return top;
    }

    static JPanel content() {
        JPanel body=new JPanel(new BorderLayout());
        Board board=sample();
        JPanel wrap=new JPanel(new BorderLayout());
        wrap.setBackground(Board.BG);wrap.add(board,BorderLayout.NORTH);
        JScrollPane scroll=new JScrollPane(wrap);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        body.add(controls(board),BorderLayout.NORTH);
        body.add(scroll,BorderLayout.CENTER);
        JLabel source=new JLabel("<html>Sample character • OSRS Wiki hourly prices<br>30 Dec 2026, 09:00 UTC • No live connection</html>");
        source.setBorder(new EmptyBorder(8,10,8,10));
        body.add(source,BorderLayout.SOUTH);
        return body;
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            JPanel content=content();
            if(args.length==1 && args[0].equals("--check")){
                content.setSize(368,740);
                content.doLayout();
                System.out.println("Preview ready: "+(Model.JOBS.size()+Activity.ALL.size())+" methods");
                return;
            }
            JFrame frame=new JFrame("Profit Navigator 0.3 | Offline test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(content);
            frame.setSize(368,Math.min(800,Toolkit.getDefaultToolkit().getScreenSize().height-80));
            frame.setLocationRelativeTo(null);frame.setVisible(true);
        });
    }
}
