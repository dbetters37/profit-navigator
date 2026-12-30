package nav;

import java.util.*;
import static net.runelite.api.gameval.ItemID.*;

final class Model {
    static final String C="Crafting", F="Fishing", M="Mining", W="Woodcutting", H="Herblore", B="Fletching";
    static final String furnace="Use a gold bar and the matching mould at Edgeville furnace.";
    static final String clean="Clean grimy herbs at a bank. Requires Herblore access.";
    static final String bow="Combine each unstrung bow with one bow string at a bank.";
    static final String mine="Mine with a pickaxe and bank the ore. Allow for respawns and travel.";
    static final String chop="Cut with an axe and bank logs near the trees.";
    static final List<Job> JOBS=List.of(
        new Job("Gold rings",C,5,false,1200,GOLD_RING,furnace,GOLD_BAR),
        new Job("Gold necklaces",C,6,false,1200,GOLD_NECKLACE,furnace,GOLD_BAR),
        new Job("Gold bracelets",C,7,true,1200,JEWL_GOLD_BRACELET,furnace,GOLD_BAR),
        new Job("Sapphire rings",C,20,false,900,SAPPHIRE_RING,"Use a ring mould, gold bar and cut sapphire at Edgeville furnace.",GOLD_BAR,SAPPHIRE),
        new Job("Emerald rings",C,27,false,900,EMERALD_RING,"Use a ring mould, gold bar and cut emerald at Edgeville furnace.",GOLD_BAR,EMERALD),
        new Job("Clean ranarr",H,25,true,2600,RANARR_WEED,clean,UNIDENTIFIED_RANARR),
        new Job("Clean toadflax",H,30,true,2600,TOADFLAX,clean,UNIDENTIFIED_TOADFLAX),
        new Job("Clean irit",H,40,true,2600,IRIT_LEAF,clean,UNIDENTIFIED_IRIT),
        new Job("Maple longbows",B,55,true,1600,MAPLE_LONGBOW,bow,UNSTRUNG_MAPLE_LONGBOW,BOW_STRING),
        new Job("Yew longbows",B,70,true,1600,YEW_LONGBOW,bow,UNSTRUNG_YEW_LONGBOW,BOW_STRING),
        new Job("Magic longbows",B,85,true,1600,MAGIC_LONGBOW,bow,UNSTRUNG_MAGIC_LONGBOW,BOW_STRING),
        new Job("Iron ore",M,15,false,550,IRON_ORE,mine),
        new Job("Coal",M,30,false,220,COAL,mine),
        new Job("Gold ore",M,40,false,150,GOLD_ORE,mine),
        new Job("Mithril ore",M,55,false,110,MITHRIL_ORE,mine),
        new Job("Adamantite ore",M,70,false,70,ADAMANTITE_ORE,mine),
        new Job("Normal logs",W,1,false,300,LOGS,chop),
        new Job("Willow logs",W,30,false,550,WILLOW_LOGS,chop),
        new Job("Yew logs",W,60,false,160,YEW_LOGS,chop),
        new Job("Magic logs",W,75,true,90,MAGIC_LOGS,chop),
        new Job("Raw lobsters",F,40,false,180,RAW_LOBSTER,"Use a lobster pot at a cage spot. Bank your catch."),
        new Job("Raw sharks",F,76,true,95,RAW_SHARK,"Harpoon sharks at the Fishing Guild or Catherby.")
    );
    static class Job {
        final String name, skill, tip;
        final int level, rate, product;
        final boolean members;
        final int[] inputs;
        Job(String name,String skill,int level,boolean members,int rate,int product,String tip,int... inputs){
            this.name=name; this.skill=skill; this.level=level; this.members=members;
            this.rate=rate; this.product=product; this.tip=tip; this.inputs=inputs;
        }
    }
    final Map<String,Integer> levels=new HashMap<>();
    final Map<Integer,Long> prices=new HashMap<>();
    final Map<Integer,Long> stock=new HashMap<>();
    boolean members,bank;
    static long tax(long gp){return Math.min(5000000L,gp/50);}
    class Result {
        final Job job;
        final long sale,cost,margin,hour,units,need;
        final boolean unlocked,priced;
        final int rate;
        Result(Job j,int speed){
            job=j; rate=speed;
            unlocked=(!j.members||members)&&levels.getOrDefault(j.skill,0)>=j.level;
            sale=prices.getOrDefault(j.product,0L);
            boolean ok=sale>0;
            long sum=0, count=Long.MAX_VALUE, missing=0;
            for(int id:j.inputs){
                long price=prices.getOrDefault(id,0L);
                ok &= price>0;
                long held=stock.getOrDefault(id,0L);
                count=Math.min(count,held);
                sum+=price;
                missing+=Math.max(0L,speed-held)*price;
            }
            priced=ok; units=count; need=missing; cost=sum;
            margin=sale-tax(sale)-cost; hour=margin*speed;
        }
    }
    List<Result> rank(Map<Job,Integer> rates,String skill,boolean showLocked,boolean ready){
        List<Result> rows=new ArrayList<>();
        for(Job j:JOBS){
            Result r=new Result(j,rates.getOrDefault(j,j.rate));
            if(!skill.equals("All skills")&&!skill.equals(j.skill))continue;
            if(!showLocked&&!r.unlocked)continue;
            if(ready&&(!r.unlocked||r.units==0))continue;
            rows.add(r);
        }
        rows.sort(Comparator.comparingInt((Result r)->(r.unlocked?0:2)+(r.priced?0:1))
            .thenComparingLong(r->-r.hour));
        return rows;
    }
}
