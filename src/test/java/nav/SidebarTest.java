package nav;

import java.awt.Component;
import java.awt.Container;
import java.util.*;
import javax.swing.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static net.runelite.api.gameval.ItemID.*;

public class SidebarTest {
    private static List<Component> all(Container root) {
        List<Component> result=new ArrayList<>();
        for(Component child:root.getComponents()){
            result.add(child);
            if(child instanceof Container)result.addAll(all((Container)child));
        }
        return result;
    }
    private static void layout(Container root){
        root.doLayout();
        for(Component c:root.getComponents())if(c instanceof Container)layout((Container)c);
    }
    private static boolean hasLabel(Container root,String value){
        return all(root).stream().anyMatch(c->c instanceof JLabel && ((JLabel)c).getText().contains(value));
    }
    private static JButton button(Container root,String text){
        return (JButton)all(root).stream().filter(c->c instanceof JButton && text.equals(((JButton)c).getText())).findFirst().orElseThrow();
    }
    private static JComboBox<?> filter(Container root){
        return (JComboBox<?>)all(root).stream().filter(c->c instanceof JComboBox).findFirst().orElseThrow();
    }
    @Test public void filtersAndExpansion() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Board b=Preview.sample();
            b.updateModel(Preview.scenario(99,true,true,SKILLCAPE_COOKING,1000));
            JComboBox<?> skills=filter(b);
            assertEquals(15,skills.getItemCount());
            for(Model.Job j:Model.JOBS){
                skills.setSelectedItem(j.skill);
                button(b,"+  "+j.name).doClick(0);
                assertTrue(j.name,hasLabel(b,j.tip));
                b.setSize(213,b.getPreferredSize().height);
                layout(b);
                JButton title=button(b,"−  "+j.name);
                assertTrue(j.name,title.getWidth()>=title.getFontMetrics(title.getFont()).stringWidth(title.getText()));
                assertNotNull(button(b,"Set pace"));
                title.doClick(0);
            }
        });
    }
    @Test public void changesInGearAndQuestRefreshRank() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Board b=Preview.sample();
            filter(b).setSelectedItem(Model.COOK);
            b.updateModel(Preview.scenario(94,true,true,0,100));
            button(b,"+  Cook sharks").doClick(0);
            assertNotNull(button(b,"Enter batch"));
            assertTrue(hasLabel(b,"19 of 28"));
            b.updateModel(Preview.scenario(94,true,true,GAUNTLETS_OF_COOKING,100));
            assertTrue(hasLabel(b,"298,100 GP/hr"));
            filter(b).setSelectedItem(Model.HUNT);
            b.updateModel(Preview.scenario(94,true,false,GAUNTLETS_OF_COOKING,100));
            assertTrue(hasLabel(b,"No matches"));
            b.updateModel(Preview.scenario(94,true,true,GAUNTLETS_OF_COOKING,100));
            assertTrue(hasLabel(b,"239,100 GP/hr"));
            b.updateModel(null);
            assertFalse(hasLabel(b,"239,100 GP/hr"));
        });
    }
    @Test public void offlineCharacterControls() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            JPanel panel=Preview.content();
            Board board=(Board)all(panel).stream().filter(c->c instanceof Board).findFirst().orElseThrow();
            JSpinner level=(JSpinner)all(panel).stream().filter(c->c instanceof JSpinner).findFirst().orElseThrow();
            JCheckBox members=(JCheckBox)all(panel).stream().filter(c->c instanceof JCheckBox
                && "Members".equals(((JCheckBox)c).getText())).findFirst().orElseThrow();
            filter(board).setSelectedItem(Model.RC);
            level.setValue(58);
            assertTrue(hasLabel(panel,"75,600 GP/hr"));
            level.setValue(59);
            assertTrue(hasLabel(panel,"152,600 GP/hr"));
            members.doClick(0);
            assertFalse(hasLabel(panel,"152,600 GP/hr"));
            assertTrue(hasLabel(panel,"F2P"));
        });
    }
    @Test public void journalNavigationAndPrivacy() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Board b=Preview.sample();
            button(b,"›  Farming").doClick(0);
            assertEquals(Activity.FARM,filter(b).getSelectedItem());
            for(Activity a:Activity.ALL) {
                filter(b).setSelectedItem(a.skill);
                button(b,"+  "+a.name).doClick(0);
                assertNotNull(button(b,a.farm()?"Log harvest":"Log session"));
                b.setSize(213,b.getPreferredSize().height);
                layout(b);
                JButton header=button(b,"−  "+a.name);
                assertTrue(a.name,header.getWidth()>=header.getFontMetrics(header.getFont()).stringWidth(header.getText()));
                header.doClick(0);
            }
            Activity crop=Activity.ALL.stream().filter(a->a.seed==RANARR_SEED).findFirst().orElseThrow();
            b.journal.save(crop,new Activity.Sample(35,5,0,BUCKET_ULTRACOMPOST,0,1000),null);
            assertTrue(hasLabel(b,"50,435 GP/run"));
            filter(b).setSelectedItem(Model.ALL);
            assertTrue(hasLabel(b,"LAST RESULTS"));
            b.updateModel(null);b.updateModel(Preview.scenario(85,true,true,0,0));
            assertFalse(hasLabel(b,"LAST RESULTS"));
            assertTrue(b.journal.saved.isEmpty());
        });
    }
    @Test public void counterUpdateDuringSkillChange() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Board b=new Board(false);
            b.updateModel(Preview.scenario(90,true,true,0,100));
            button(b,"›  Agility").doClick(0);
            button(b,"+  Rooftop marks").doClick(0);
            button(b,"Start counting").doClick(0);
            filter(b).setSelectedItem(Model.HUNT);
            Model next=Preview.scenario(90,true,true,0,100);
            next.bag.put(GRACE,2L);next.stock.put(GRACE,2L);
            b.updateModel(next);
            assertTrue(hasLabel(b,"2 marks"));
            assertNotNull(button(b,"Stop and review"));
            b.updateModel(null);b.updateModel(next);
            assertFalse(hasLabel(b,"COUNTING"));
        });
    }
    @Test public void timedRun(){
        Model.Job cannon=Model.JOBS.stream().filter(j->j.product==MCANNONBALL).findFirst().orElseThrow();
        assertEquals(540,cannon.hourlyRate(45,5));
        assertEquals(648,cannon.hourlyRate(27,2.5));
        assertEquals(600,cannon.hourlyRate(600,60));
        for(double n:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY})
            assertThrows(IllegalArgumentException.class,()->cannon.hourlyRate(30,n));
        Model.Job spell=Model.JOBS.stream().filter(j->j.product==COINS).findFirst().orElseThrow();
        assertThrows(IllegalArgumentException.class,()->spell.hourlyRate(201,10));
    }
}
