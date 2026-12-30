package nav;

import org.junit.Test;
import java.util.*;
import java.util.stream.Collectors;
import static net.runelite.api.gameval.ItemID.*;
import static org.junit.Assert.*;

public class ExpansionTest {
    private final Model m=Preview.scenario(85,true,true,0,300);
    private Model.Job product(int id) {
        return Model.JOBS.stream().filter(j->j.product==id).findFirst().orElseThrow();
    }
    private Model.Job alch(int id) {
        return Model.JOBS.stream().filter(j->j.alchTarget()==id).findFirst().orElseThrow();
    }
    private Model.Result result(int id) {
        Model.Job j=product(id);
        return m.new Result(j,j.rate);
    }

    @Test public void coverage() {
        assertEquals(41,Model.JOBS.size());
        assertEquals(41,Model.JOBS.stream().map(j->j.name).distinct().count());
        assertEquals(11,Model.JOBS.stream().map(j->j.skill).distinct().count());
        assertEquals(6,m.rank(Map.of(),Model.SMITH,false,false).size());
        assertEquals(5,m.rank(Map.of(),Model.MAGIC,false,false).size());
        assertEquals(3,m.rank(Map.of(),Model.COOK,false,false).size());
        assertEquals(4,m.rank(Map.of(),Model.COOK,true,false).size());
        assertEquals(2,m.rank(Map.of(),Model.RC,false,false).size());
        assertEquals(2,m.rank(Map.of(),Model.HUNT,false,false).size());
    }
    @Test public void standardFurnace() {
        int[] outputs={STEEL_BAR,MITHRIL_BAR,ADAMANTITE_BAR,RUNITE_BAR};
        for(int i=0;i<outputs.length;i++)
            assertEquals(2*(i+1),(int)product(outputs[i]).inputs.get(COAL));
        m.stock.put(COAL,7L);
        m.stock.put(IRON_ORE,4L);
        Model.Result r=m.new Result(product(STEEL_BAR),5);
        assertEquals(3,r.units);
        assertEquals(54+3*144,r.need);
        assertEquals(54+2*144,r.cost);
        assertEquals(148,r.margin);
    }
    @Test public void incompleteCoalDoesNotCount() {
        m.stock.put(COAL,1L);
        assertEquals(0,result(STEEL_BAR).units);
        assertEquals(1,m.rank(Map.of(),Model.SMITH,false,true).stream().filter(r->r.job.product!=MCANNONBALL).count());
    }
    @Test public void cannonTaxRoundsPerItem() {
        Model.Result r=result(MCANNONBALL);
        assertEquals(4,r.output);
        assertEquals(441,r.margin);
        assertEquals(264600,r.hour);
        assertEquals(300*507,r.need);
        m.prices.put(MCANNONBALL,249L);
        assertEquals(16,result(MCANNONBALL).fee);
    }
    @Test public void staffSavesOnlyElementalRunes() {
        m.stock.put(AIRRUNE,8L);
        assertEquals(2,result(RING_OF_DUELING_8).units);
        assertEquals(132,result(RING_OF_DUELING_8).margin);
        m.worn.add(STAFF_OF_AIR);
        assertEquals(150,result(RING_OF_DUELING_8).margin);
        assertEquals(300,result(RING_OF_DUELING_8).units);
        assertEquals(249,result(RING_OF_RECOIL).margin);
        m.stock.remove(COSMICRUNE);
        assertEquals(0,result(RING_OF_DUELING_8).units);
        m.worn.add(MYSTIC_MIST_BATTLESTAFF);
        assertEquals(254,result(RING_OF_RECOIL).margin);
    }
    @Test public void alchemyPaysCoins() {
        Model.Job staff=alch(AIR_BATTLESTAFF);
        Model.Result r=m.new Result(staff,1000);
        assertEquals(9300,r.sale);
        assertEquals(0,r.fee);
        assertEquals(344000,r.hour);
        assertEquals(60,r.units);
        m.worn.add(STAFF_OF_FIRE);
        assertEquals(374000,m.new Result(staff,1000).hour);
        assertEquals(230000,m.new Result(alch(MAGIC_LONGBOW),1000).hour);
        m.alchValues.remove(AIR_BATTLESTAFF);
        assertFalse(m.new Result(staff,1000).priced);
    }
    @Test public void runeThresholds() {
        m.levels.put(Model.RC,10);
        assertEquals(1,result(AIRRUNE).output);
        m.levels.put(Model.RC,11);
        assertEquals(2,result(AIRRUNE).output);
        m.levels.put(Model.RC,58);
        assertEquals(1,result(COSMICRUNE).output);
        m.levels.put(Model.RC,59);
        assertEquals(2,result(COSMICRUNE).output);
        assertEquals(218,result(COSMICRUNE).margin);
        assertEquals(300,result(COSMICRUNE).units);
        assertEquals(800,result(COSMICRUNE).need);
        m.levels.put(Model.RC,99);
        assertEquals(10,result(AIRRUNE).output);
        assertEquals(0,result(AIRRUNE).fee);
    }
    @Test public void questsAndWorld() {
        m.quests.clear();
        for(int id:new int[]{MCANNONBALL,CHINCHOMPA_CAPTURED,CHINCHOMPA_BIG_CAPTURED,COSMICRUNE})
            assertFalse(result(id).unlocked);
        assertTrue(result(AIRRUNE).unlocked);
        m.quests.add(Model.EAGLES);
        assertTrue(result(CHINCHOMPA_CAPTURED).unlocked);
        assertEquals(239100,result(CHINCHOMPA_BIG_CAPTURED).hour);
        m.members=false;
        assertFalse(result(CHINCHOMPA_CAPTURED).unlocked);
        assertTrue(result(RUNITE_BAR).unlocked);
        assertTrue(m.rank(Map.of(),Model.MAGIC,false,false).isEmpty());
    }
    @Test public void noGuessForBurns() {
        Model.Result r=result(SHARK);
        assertTrue(r.needsBatch);
        assertFalse(r.priced);
        assertEquals(19,r.breakEven(28));
        assertEquals(0,r.hour);
        assertEquals(BASS,m.rank(Map.of(),Model.COOK,false,false).get(0).job.product);
        assertEquals(SHARK,m.rank(Map.of(),Map.of(product(SHARK),new Model.Batch(28,25)),Model.COOK,false,false).get(0).job.product);
    }
    @Test public void burnedInputsCostMoney() {
        Model.Job j=product(SHARK);
        Model.Result r=m.new Result(j,1120,new Model.Batch(28,25));
        assertEquals(40*(25*804-28*533),r.hour);
        assertEquals(-28*533,m.new Result(j,28,new Model.Batch(28,0)).hour);
        assertTrue(m.new Result(j,28,new Model.Batch(28,18)).hour<0);
        assertTrue(m.new Result(j,28,new Model.Batch(28,19)).hour>0);
    }
    @Test(expected=IllegalArgumentException.class) public void impossibleBatch() {
        new Model.Batch(28,29);
    }
    @Test(expected=IllegalArgumentException.class) public void zeroBatch() {
        new Model.Batch(0,0);
    }
    @Test public void guaranteedRangeGate() {
        m.levels.put(Model.COOK,89);
        assertTrue(result(MONKFISH).needsBatch);
        m.levels.put(Model.COOK,90);
        assertFalse(result(MONKFISH).needsBatch);
        m.levels.put(Model.COOK,94);
        assertTrue(result(SHARK).needsBatch);
        m.worn.add(GAUNTLETS_OF_COOKING);
        assertEquals(298100,result(SHARK).hour);
        assertTrue(result(MANTARAY).needsBatch);
        m.levels.put(Model.COOK,99);
        m.worn.add(SKILLCAPE_COOKING);
        assertEquals(271700,result(MANTARAY).hour);
    }
    @Test public void missingQuotesNotRanked() {
        assertFalse(result(JEWL_GOLD_BRACELET).priced);
        m.buyPrices.put(COAL,0L);
        assertFalse(result(STEEL_BAR).priced);
        assertEquals(0,result(STEEL_BAR).hour);
        m.buyPrices.put(FIRERUNE,0L);
        assertFalse(m.new Result(alch(AIR_BATTLESTAFF),1000).priced);
        m.worn.add(STAFF_OF_FIRE);
        assertTrue(m.new Result(alch(AIR_BATTLESTAFF),1000).priced);
    }
    @Test public void volumeIsSeparateFromPrice() {
        assertTrue(result(NECKLACE_OF_MINIGAMES_8).thinVolume());
        assertFalse(m.new Result(product(NECKLACE_OF_MINIGAMES_8),400).thinVolume());
        assertTrue(result(BASS).thinVolume());
        assertFalse(result(MCANNONBALL).thinVolume());
        m.sellVolume.put(MCANNONBALL,2399L);
        assertTrue(result(MCANNONBALL).thinVolume());
        m.sellVolume.clear();
        m.buyVolume.clear();
        assertFalse(result(BASS).thinVolume());
    }
    @Test public void allAddedRecipesHaveRealSnapshotQuotes() {
        Model max=Preview.scenario(99,true,true,SKILLCAPE_COOKING,0);
        Set<String> added=Set.of(Model.RC,Model.SMITH,Model.MAGIC,Model.HUNT,Model.COOK);
        java.util.List<Model.Result> fresh=max.rank(Map.of(),Model.ALL,false,false).stream()
            .filter(r->added.contains(r.job.skill)).collect(Collectors.toList());
        assertEquals(19,fresh.size());
        for(Model.Result r:fresh) {
            assertTrue(r.job.name,r.priced);
            assertTrue(r.job.name,r.hour>0);
            assertEquals(0,r.units==Long.MAX_VALUE?0:r.units);
            assertEquals(r.rate*r.cost,r.need);
        }
    }
}
