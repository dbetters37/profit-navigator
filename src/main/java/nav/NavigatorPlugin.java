package nav;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.*;

@PluginDescriptor(name="Profit Navigator",description="Compare noncombat GP per hour and bank supplies",tags={"skilling","profit","bank"})
public class NavigatorPlugin extends Plugin {
    @Inject private Client client;
    @Inject private ItemManager items;
    @Inject private ClientToolbar toolbar;
    private NavigationButton button;
    private volatile Board board;
    private Map<Integer,Long> bank;
    private int ticks;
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
        if(e.getContainerId()==InventoryID.BANK||e.getContainerId()==InventoryID.INV)dirty=true;
    }
    @Subscribe public void onStatChanged(StatChanged e){dirty=true;}
    @Subscribe public void onGameTick(GameTick e){
        if(client.getGameState()!=GameState.LOGGED_IN)return;
        if(!dirty&&++ticks<50)return;
        dirty=false; ticks=0;
        Model m=new Model();
        m.members=client.getWorldType().contains(WorldType.MEMBERS);
        for(Skill s:Skill.values())m.levels.put(s.getName(),client.getRealSkillLevel(s));
        if(bank==null&&client.getItemContainer(InventoryID.BANK)!=null)
            bank=snapshot(client.getItemContainer(InventoryID.BANK));
        m.bank=bank!=null;
        if(m.bank)m.stock.putAll(bank);
        snapshot(client.getItemContainer(InventoryID.INV)).forEach((id,n)->m.stock.merge(id,n,Long::sum));
        for(Model.Job j:Model.JOBS){
            m.prices.put(j.product,items.getItemPrice(j.product));
            for(int id:j.inputs)m.prices.put(id,items.getItemPrice(id));
        }
        publish(m);
    }
    private void publish(Model m){
        Board target=board;
        SwingUtilities.invokeLater(()->{if(target!=null&&target==board)target.updateModel(m);});
    }
}
