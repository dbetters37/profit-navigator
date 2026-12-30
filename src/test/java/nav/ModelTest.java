package nav;

import org.junit.Test;
import java.util.*;
import static net.runelite.api.gameval.ItemID.*;
import static org.junit.Assert.*;

public class ModelTest {
    final Model m=new Model();
    final Model.Job ring=Model.JOBS.get(3);
    public ModelTest(){
        m.levels.put(Model.C,20);
        m.prices.put(ring.product,500L);
        m.prices.put(GOLD_BAR,100L);
        m.prices.put(SAPPHIRE,250L);
        m.stock.put(GOLD_BAR,20L);
        m.stock.put(SAPPHIRE,4L);
    }
    @Test public void tax(){assertEquals(0,Model.tax(49));assertEquals(1,Model.tax(50));assertEquals(5000000,Model.tax(999999999L));}
    @Test public void bank(){
        Model.Result r=m.new Result(ring,10);
        assertEquals(4,r.units);assertEquals(1500,r.need);assertEquals(1400,r.hour);
    }
    @Test public void locks(){
        assertEquals(3,m.rank(Map.of(),Model.C,false,false).size());
        m.members=true;assertEquals(4,m.rank(Map.of(),Model.C,false,false).size());
        assertEquals(5,m.rank(Map.of(),Model.C,true,false).size());
    }
    @Test public void missing(){
        m.prices.remove(SAPPHIRE);assertFalse(m.new Result(ring,1).priced);
    }
    @Test public void ready(){
        m.stock.clear();assertTrue(m.rank(Map.of(),Model.C,false,true).isEmpty());
        m.levels.put(Model.W,1);assertEquals(1,m.rank(Map.of(),Model.W,false,true).size());
    }
    @Test public void ranking(){
        Model.Job gold=Model.JOBS.get(0);
        m.prices.put(gold.product,150L);
        assertSame(ring,m.rank(Map.of(),Model.C,false,false).get(0).job);
        assertSame(gold,m.rank(Map.of(ring,1),Model.C,false,false).get(0).job);
    }
    @Test public void loss(){m.prices.put(ring.product,250L);assertEquals(-105,m.new Result(ring,1).margin);}
    @Test public void ui() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            Board b=Preview.sample();assertTrue(b.getPreferredSize().height>600);b.updateModel(null);
        });
    }
}
