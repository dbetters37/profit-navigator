package nav;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.*;

@PluginDescriptor(name="Profit Navigator",description="Compare noncombat profits and track harvests, pickpockets and Agility rewards",tags={"skilling","profit","bank"})
public class NavigatorPlugin extends Plugin {
    @Inject private Client client;
    @Inject private ItemManager items;
    @Inject private ClientToolbar toolbar;
    private static final Set<Integer> ACTIVITY_PRICES=Activity.priceIds();
    private NavigationButton button;
    private volatile Board board;
    private Map<Integer,Long> bank;
    private int ticks;
    private final Set<String> quests=new HashSet<>();
    private boolean refreshQuests;
    private boolean dirty;

    @Override protected void startUp(){
        BufferedImage icon=new BufferedImage(22,22,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=icon.createGraphics();
        g.setColor(Board.MINT);
        g.fillPolygon(new int[]{2,20,13,10},new int[]{11,2,21,13},4);
        g.dispose();
        PluginPanel panel=new PluginPanel(){};
        board=new Board(false);
        panel.add(board);
        button=NavigationButton.builder().tooltip("Profit Navigator").icon(icon).panel(panel).priority(8).build();
        toolbar.addNavigation(button);
        refreshQuests=true;
        dirty=true;
    }
    @Override protected void shutDown(){
        toolbar.removeNavigation(button);
        board=null;
        bank=null;
    }
    @Subscribe public void onGameStateChanged(GameStateChanged e){
        if(e.getGameState()==GameState.LOGIN_SCREEN || e.getGameState()==GameState.HOPPING
            || e.getGameState()==GameState.LOGIN_SCREEN_AUTHENTICATOR){
            bank=null;
            publish(null);
        }
        refreshQuests=true;
        dirty=true;
    }
    private Map<Integer,Long> snapshot(ItemContainer c){
        Map<Integer,Long> counts=new HashMap<>();
        if(c!=null)for(Item i:c.getItems())if(i.getId()>0&&i.getQuantity()>0)
            counts.merge(items.canonicalize(i.getId()),(long)i.getQuantity(),Long::sum);
        return counts;
    }
    @Subscribe public void onItemContainerChanged(ItemContainerChanged e){
        if(e.getContainerId()==InventoryID.BANK)bank=snapshot(e.getItemContainer());
        if(e.getContainerId()==InventoryID.BANK||e.getContainerId()==InventoryID.INV
            ||e.getContainerId()==InventoryID.WORN)dirty=true;
    }
    @Subscribe public void onStatChanged(StatChanged e){dirty=true;}
    private void checkQuest(Quest quest,String key){
        if(quest.getState(client)==QuestState.FINISHED)quests.add(key);
    }
    private void quote(Model m,int id){
        if(!m.prices.containsKey(id)){
            m.prices.put(id,items.getItemPrice(id));
            m.names.put(id,items.getItemComposition(id).getMembersName());
        }
    }
    @Subscribe public void onGameTick(GameTick e){
        if(client.getGameState()!=GameState.LOGGED_IN)return;
        if(++ticks>=50){
            ticks=0;
            refreshQuests=true;
        }
        if(!dirty && !refreshQuests)return;
        dirty=false;
        Model m=new Model();
        m.members=client.getWorldType().contains(WorldType.MEMBERS);
        if(refreshQuests){
            quests.clear();
            if(m.members){
                checkQuest(Quest.DWARF_CANNON,Model.CANNON);
                checkQuest(Quest.EAGLES_PEAK,Model.EAGLES);
                checkQuest(Quest.LOST_CITY,Model.LOST);
                checkQuest(Quest.CHILDREN_OF_THE_SUN,Activity.SUN);
            }
            refreshQuests=false;
        }
        m.quests.addAll(quests);
        ItemContainer gear=client.getItemContainer(InventoryID.WORN);
        if(gear!=null)for(Item i:gear.getItems())if(i.getId()>0)m.worn.add(i.getId());
        for(Skill s:Skill.values())m.levels.put(s.getName(),client.getRealSkillLevel(s));
        if(bank==null&&client.getItemContainer(InventoryID.BANK)!=null)
            bank=snapshot(client.getItemContainer(InventoryID.BANK));
        m.bank=bank!=null;
        if(m.bank)m.stock.putAll(bank);
        Widget window=client.getWidget(InterfaceID.Bankmain.UNIVERSE);
        m.bankOpen=window!=null && !window.isHidden();
        m.bag.putAll(snapshot(client.getItemContainer(InventoryID.INV)));
        m.bag.forEach((id,n)->m.stock.merge(id,n,Long::sum));
        for(Model.Job j:Model.JOBS){
            if(j.alchTarget()!=0){
                int target=j.alchTarget();
                m.alchValues.put(target,(long)items.getItemComposition(target).getHaPrice());
            }else quote(m,j.product);
            for(int id:j.inputs.keySet())quote(m,id);
        }
        for(int id:ACTIVITY_PRICES)quote(m,id);
        publish(m);
    }
    private void publish(Model m){
        Board target=board;
        SwingUtilities.invokeLater(()->{if(target!=null&&target==board)target.updateModel(m);});
    }
}
