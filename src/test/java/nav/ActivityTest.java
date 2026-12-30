package nav;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static nav.Activity.*;
import static net.runelite.api.gameval.ItemID.*;

public class ActivityTest {
    private final Model m=Preview.scenario(99,true,true,0,300);
    private static Activity by(int id){
        return ALL.stream().filter(a->a.tracked==id).findFirst().orElseThrow();
    }
    private static Sample harvest(int patches,int herbs,int compost,int extra){
        return new Sample(herbs,patches,0,compost,0,extra);
    }
    private static Sample session(int collected,int doubles,double minutes,int extra){
        return new Sample(collected,0,doubles,0,minutes,extra);
    }
    private static Model bag(Activity a,int qty,int bank,int coins){
        Model b=new Model();
        b.bank=true;
        b.bag.put(COINS,(long)coins);
        b.bag.put(a.tracked,(long)qty);
        b.stock.put(a.tracked,(long)qty+bank);
        return b;
    }
    @Test public void coverageAndPrices(){
        assertEquals(64,Model.JOBS.size()+ALL.size());
        assertEquals(15,ALL.stream().filter(Activity::farm).count());
        assertEquals(4,ALL.stream().filter(Activity::thief).count());
        assertEquals(4,ALL.stream().filter(a->AGILITY.equals(a.skill)).count());
        assertEquals(23,ALL.stream().map(a->a.tracked).distinct().count());
        for(Activity a:ALL){
            assertTrue(a.name,a.available(m));
            for(int id:COMPOST)assertTrue(a.name,a.new Quote(m,id).known);
            m.levels.put(a.skill,a.level-1);assertFalse(a.available(m));
            m.levels.put(a.skill,a.level);assertTrue(a.available(m));
            m.levels.put(a.skill,99);
        }
    }
    @Test public void access(){
        m.quests.clear();
        assertFalse(by(VARLAMORE_WYRM_AGILITY_TERMITE).available(m));
        assertTrue(by(AGILITYARENA_VOUCHER).available(m));
        m.members=false;
        for(Activity a:ALL)assertFalse(a.available(m));
    }
    @Test public void fiveRanarrPatches(){
        Activity a=by(UNIDENTIFIED_RANARR);
        Activity.Result r=a.new Result(m,harvest(5,35,BUCKET_ULTRACOMPOST,1000));
        assertEquals(22955+540,r.quote.material);
        assertEquals(4924-98,r.quote.perItem);
        assertEquals(5,r.quote.breakEven(1,0));
        assertEquals(25,r.quote.breakEven(5,1000));
        assertEquals(50435,r.net);
        assertNull(r.hourly);
    }
    @Test public void deadPatchesStillCostSeeds(){
        Activity a=by(UNIDENTIFIED_TOADFLAX);
        assertEquals(-5*(678+540),a.new Result(m,harvest(5,0,BUCKET_ULTRACOMPOST,0)).net);
        assertEquals(-678,a.new Result(m,harvest(1,0,0,0)).net);
        assertEquals(-698,a.new Result(m,harvest(1,0,BUCKET_SUPERCOMPOST,0)).net);
        assertThrows(IllegalArgumentException.class,()->a.new Result(m,harvest(0,10,0,0)));
    }
    @Test public void breakEvenIsSmallestNonNegativeHarvest(){
        for(Activity a:ALL)if(a.farm()){
            int total=(int)a.new Quote(m,BUCKET_ULTRACOMPOST).breakEven(8,1654);
            assertTrue(a.new Result(m,harvest(8,total,BUCKET_ULTRACOMPOST,1654)).net>=0);
            assertTrue(a.new Result(m,harvest(8,total-1,BUCKET_ULTRACOMPOST,1654)).net<0);
        }
    }
    @Test public void coinPouchesAreNotTaxed(){
        Activity a=by(PICKPOCKET_COIN_POUCH_KNIGHT);
        Activity.Result r=a.new Result(m,session(100,100,10,200));
        assertEquals(0,r.fee);assertEquals(9800,r.net);assertEquals(58800L,r.hourly.longValue());
        assertEquals(-200,a.new Result(m,session(0,0,10,200)).net);
        assertThrows(IllegalArgumentException.class,()->session(5,6,10,0));
    }
    @Test public void paladinDoublesCoinsAndRunes(){
        Activity a=by(PICKPOCKET_COIN_POUCH_PALADIN);
        Activity.Result r=a.new Result(m,session(100,20,15,500));
        assertEquals(240,r.items);assertEquals(480,r.fee);
        assertEquals(32620,r.net);assertEquals(130480L,r.hourly.longValue());
        m.prices.remove(CHAOSRUNE);
        assertThrows(IllegalArgumentException.class,()->a.new Result(m,session(1,0,5,0)));
    }
    @Test public void noFractionalPacks(){
        for(int[] pair:new int[][]{{GRACE,10},{AGILITYARENA_VOUCHER,60},{VARLAMORE_WYRM_AGILITY_TERMITE,100}}){
            Activity a=by(pair[0]);int n=pair[1];
            Activity.Result low=a.new Result(m,session(n-1,0,10,0));
            assertEquals(0,low.gross);assertEquals(n-1,low.remainder);
            Activity.Result r=a.new Result(m,session(2*n+2,0,10,200));
            assertEquals(2,r.packs);assertEquals(2,r.remainder);
            assertEquals(200,r.items);assertEquals(800,r.fee);assertEquals(45400,r.net);
        }
        assertEquals(200,by(AGILITYARENA_VOUCHER).initialCost());
    }
    @Test public void pyramidAndTime(){
        Activity a=by(AGILITY_PYRAMID_GOLD_PYRAMID);
        assertNull(a.new Result(m,session(1,0,4.99,0)).hourly);
        Activity.Result r=a.new Result(m,session(3,0,15,450));
        assertEquals(29550,r.net);assertEquals(118200,r.hourly.longValue());
        assertThrows(IllegalArgumentException.class,()->a.new Result(m,session(1,0,0,0)));
        assertThrows(IllegalArgumentException.class,()->session(1,0,Double.NaN,0));
    }
    @Test public void ignoreBankTransfersAndRepeatedSnapshots(){
        Activity a=by(UNIDENTIFIED_RANARR);
        Activity.Counter c=a.new Counter(0);
        c.observe(bag(a,1,5,0),bag(a,6,0,0));
        c.observe(bag(a,6,0,0),bag(a,6,0,0));
        Model bankOpen=bag(a,9,0,0);bankOpen.bankOpen=true;
        c.observe(bag(a,6,0,0),bankOpen);
        assertEquals(0,c.count);
        c.observe(bag(a,6,0,0),bag(a,8,0,0));
        c.observe(bag(a,8,0,0),bag(a,0,8,0));
        c.observe(bag(a,0,8,0),bag(a,1,8,0));
        assertEquals(3,c.count);
        c.finish(300000000000L);assertEquals(5,c.elapsed,0.0001);
        c.observe(bag(a,1,0,0),bag(a,2,0,0));assertEquals(3,c.count);
    }
    @Test public void openingPouchesDoesNotAddSuccesses(){
        Activity a=by(PICKPOCKET_COIN_POUCH_KNIGHT);
        Activity.Counter c=a.new Counter(0);
        c.observe(bag(a,2,0,0),bag(a,3,0,50));
        c.observe(bag(a,3,0,50),bag(a,0,0,200));
        c.observe(bag(a,0,0,200),bag(a,1,0,200));
        Model full=bag(a,2,0,250);
        full.worn.addAll(Set.of(ROGUESDEN_BODY,ROGUESDEN_HELM,ROGUESDEN_LEGS,ROGUESDEN_GLOVES,ROGUESDEN_BOOTS));
        c.observe(bag(a,1,0,200),full);
        assertEquals(3,c.count);assertEquals(2,c.bonus);
    }
    @Test public void unknownInputBlocksQuote(){
        Activity a=by(UNIDENTIFIED_RANARR);
        m.buyPrices.put(BUCKET_ULTRACOMPOST,0L);
        assertFalse(a.new Quote(m,BUCKET_ULTRACOMPOST).known);
        assertTrue(a.new Quote(m,0).known);
        m.prices.put(UNIDENTIFIED_RANARR,0L);
        assertFalse(a.new Quote(m,0).known);
        assertThrows(IllegalArgumentException.class,()->a.new Result(m,harvest(4,20,0,0)));
    }
}
