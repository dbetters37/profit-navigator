package nav;

import java.util.*;
import static net.runelite.api.gameval.ItemID.*;

final class Model {
    static final String C="Crafting", F="Fishing", M="Mining", W="Woodcutting", H="Herblore", B="Fletching";
    static final String SMITH="Smithing", MAGIC="Magic", HUNT="Hunter", COOK="Cooking", RC="Runecraft";
    static final String ALL="All skills";
    static final String CANNON="Dwarf Cannon", EAGLES="Eagles' Peak", LOST="Lost City";
    static final String smelt="Use a regular furnace near a bank, such as Edgeville. Blast Furnace costs and speeds differ.";
    static final String alchemy="Cast High Level Alchemy on noted items on the standard spellbook. Equip a fire staff to save fire runes.";
    static final String cook="Use a regular range. Count every raw fish, including burns. Enter your batch if needed.";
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
        new Job("Raw sharks",F,76,true,95,RAW_SHARK,"Harpoon sharks at the Fishing Guild or Catherby."),
        new Job("Bronze bars",SMITH,1,false,750,BRONZE_BAR,smelt,COPPER_ORE,TIN_ORE),
        bar("Steel bars",30,650,STEEL_BAR,IRON_ORE,2),
        bar("Mithril bars",50,500,MITHRIL_BAR,MITHRIL_ORE,4),
        bar("Adamantite bars",70,450,ADAMANTITE_BAR,ADAMANTITE_ORE,6),
        bar("Runite bars",85,350,RUNITE_BAR,RUNITE_ORE,8),
        new Job("Steel cannonballs",SMITH,35,true,600,MCANNONBALL,
            "Use an ammo mould at a regular furnace. A double mould speeds up production but each steel bar still yields four.",STEEL_BAR),
        new Job("Ring of recoil",MAGIC,7,true,750,RING_OF_RECOIL,
            "Cast Lvl-1 Enchant on sapphire rings. A water staff covers the water rune.",SAPPHIRE_RING,COSMICRUNE,WATERRUNE),
        new Job("Games necklace",MAGIC,7,true,750,NECKLACE_OF_MINIGAMES_8,
            "Cast Lvl-1 Enchant on sapphire necklaces. A water staff covers the water rune.",SAPPHIRE_NECKLACE,COSMICRUNE,WATERRUNE),
        new Job("Ring of dueling",MAGIC,27,true,750,RING_OF_DUELING_8,
            "Cast Lvl-2 Enchant on emerald rings. An air staff covers the three air runes.",Map.of(EMERALD_RING,1,COSMICRUNE,1,AIRRUNE,3)),
        alch("Alch magic longbow",MAGIC_LONGBOW),
        alch("Alch air battlestaff",AIR_BATTLESTAFF),
        new Job("Grey chinchompas",HUNT,53,true,150,CHINCHOMPA_CAPTURED,
            "Use box traps near Piscatoris. Set your pace from successful catches, including time spent resetting traps."),
        new Job("Red chinchompas",HUNT,63,true,150,CHINCHOMPA_BIG_CAPTURED,
            "Use box traps in the Feldip Hills. Count successful catches. Competition and trap count affect your pace."),
        new Job("Air runes",RC,1,false,1000,AIRRUNE,
            "Take pure essence and an air tiara from Falador bank to the Air Altar. Base yield only, no outfit or paid travel.",BLANKRUNE_HIGH),
        new Job("Cosmic runes",RC,27,true,700,COSMICRUNE,
            "Take pure essence and a cosmic tiara from Zanaris bank to the Cosmic Altar. Double at 59. No outfit or paid travel.",BLANKRUNE_HIGH),
        new Job("Cook bass",COOK,43,true,1100,BASS,cook+" No burns at 80.",RAW_BASS),
        new Job("Cook monkfish",COOK,62,true,1100,MONKFISH,cook+" No burns on a range at 90.",RAW_MONKFISH),
        new Job("Cook sharks",COOK,80,true,1100,SHARK,cook+" No burns at 94 with Cooking gauntlets.",RAW_SHARK),
        new Job("Cook manta rays",COOK,91,true,1100,MANTARAY,cook+" Wear a Cooking cape at 99 to prevent burns.",RAW_MANTARAY)
    );

    private static Job bar(String name,int level,int rate,int bar,int ore,int coal) {
        return new Job(name,SMITH,level,false,rate,bar,smelt,Map.of(ore,1,COAL,coal));
    }

    private static Job alch(String name,int item) {
        return new Job(name,MAGIC,55,true,1000,COINS,alchemy,Map.of(item,1,NATURERUNE,1,FIRERUNE,5));
    }

    static final class Job {
        final String name, skill, tip;
        final int level, rate, product;
        final boolean members;
        final Map<Integer,Integer> inputs;

        Job(String name,String skill,int level,boolean members,int rate,int product,String tip,int... inputs) {
            this(name,skill,level,members,rate,product,tip,ones(inputs));
        }
        Job(String name,String skill,int level,boolean members,int rate,int product,String tip,Map<Integer,Integer> inputs) {
            this.name=name; this.skill=skill; this.level=level; this.members=members;
            this.rate=rate; this.product=product; this.tip=tip;
            this.inputs=Collections.unmodifiableMap(new TreeMap<>(inputs));
        }
        private static Map<Integer,Integer> ones(int[] ids) {
            Map<Integer,Integer> counts=new HashMap<>();
            for(int id:ids) counts.merge(id,1,Integer::sum);
            return counts;
        }
        String quest() {
            if(product==MCANNONBALL) return CANNON;
            if(product==COSMICRUNE) return LOST;
            if(skill.equals(HUNT)) return EAGLES;
            return "";
        }
        int yieldAt(int lvl) {
            if(product==MCANNONBALL) return 4;
            if(product==AIRRUNE) return 1+Math.min(99,lvl)/11;
            if(product==COSMICRUNE && lvl>=59) return 2;
            return 1;
        }
        String unit() {
            if(product==MCANNONBALL) return "bars";
            if(skill.equals(RC)) return "essence";
            if(skill.equals(COOK)) return "raw fish";
            if(skill.equals(HUNT)) return "catches";
            if(skill.equals(MAGIC)) return "casts";
            return "items";
        }
        int hourlyRate(int actions,double minutes) {
            if(actions<1 || actions>100000 || !Double.isFinite(minutes) || minutes<=0)
                throw new IllegalArgumentException("Check action count and minutes.");
            long pace=Math.round(actions*60.0/minutes);
            long cap=product==COINS?1200:skill.equals(MAGIC)?2000:100000;
            if(pace<1 || pace>cap)throw new IllegalArgumentException("Use a pace between 1 and "+cap+" "+unit()+" per hour.");
            return (int)pace;
        }
        int alchTarget() {
            if(product!=COINS) return 0;
            for(int id:inputs.keySet()) if(id!=NATURERUNE && id!=FIRERUNE) return id;
            throw new IllegalStateException("Missing alchemy target");
        }
    }

    // Total attempts and successes must come from the same observed batch.
    static final class Batch {
        final int attempts, successes;
        Batch(int attempts,int successes) {
            if(attempts<1 || attempts>100000 || successes<0 || successes>attempts)
                throw new IllegalArgumentException("Check the batch counts.");
            this.attempts=attempts; this.successes=successes;
        }
    }

    final Map<String,Integer> levels=new HashMap<>();
    final Map<Integer,Long> prices=new HashMap<>(), buyPrices=new HashMap<>(), alchValues=new HashMap<>();
    // Only populated by an offline market replay with observed buy/sell counts.
    final Map<Integer,Long> buyVolume=new HashMap<>(), sellVolume=new HashMap<>();
    final Map<Integer,String> names=new HashMap<>();
    final Map<Integer,Long> stock=new HashMap<>();
    final Set<Integer> worn=new HashSet<>();
    final Set<String> quests=new HashSet<>();
    final Map<Integer,Long> bag=new HashMap<>();
    boolean members,bank,bankOpen;

    static long tax(long gp) {return Math.min(5000000L,gp/50);}
    long buy(int id) {return buyPrices.getOrDefault(id,prices.getOrDefault(id,0L));}
    boolean wearing(int... ids) {
        for(int id:ids) if(worn.contains(id)) return true;
        return false;
    }
    private boolean supplies(int rune) {
        switch(rune) {
            case FIRERUNE: return wearing(STAFF_OF_FIRE,FIRE_BATTLESTAFF,MYSTIC_FIRE_STAFF,
                LAVA_BATTLESTAFF,MYSTIC_LAVA_STAFF,STEAM_BATTLESTAFF,MYSTIC_STEAM_BATTLESTAFF,
                STEAM_BATTLESTAFF_PRETTY,MYSTIC_STEAM_BATTLESTAFF_PRETTY,SMOKE_BATTLESTAFF,MYSTIC_SMOKE_BATTLESTAFF);
            case AIRRUNE: return wearing(STAFF_OF_AIR,AIR_BATTLESTAFF,MYSTIC_AIR_STAFF,
                MIST_BATTLESTAFF,MYSTIC_MIST_BATTLESTAFF,DUST_BATTLESTAFF,MYSTIC_DUST_BATTLESTAFF,
                SMOKE_BATTLESTAFF,MYSTIC_SMOKE_BATTLESTAFF);
            case WATERRUNE: return wearing(STAFF_OF_WATER,WATER_BATTLESTAFF,MYSTIC_WATER_STAFF,
                MIST_BATTLESTAFF,MYSTIC_MIST_BATTLESTAFF,MUD_BATTLESTAFF,MYSTIC_MUD_STAFF,
                STEAM_BATTLESTAFF,MYSTIC_STEAM_BATTLESTAFF,STEAM_BATTLESTAFF_PRETTY,MYSTIC_STEAM_BATTLESTAFF_PRETTY);
            default: return false;
        }
    }
    // Conservative, regular-range thresholds. Other setups use measured batches.
    private boolean safeOnRange(int product,int lvl) {
        return (lvl>=99 && wearing(SKILLCAPE_COOKING,SKILLCAPE_COOKING_TRIMMED,SKILLCAPE_MAX))
            || (product==BASS && lvl>=80) || (product==MONKFISH && lvl>=90)
            || (product==SHARK && lvl>=94 && worn.contains(GAUNTLETS_OF_COOKING));
    }

    final class Result {
        final Job job;
        final long sale,fee,cost,margin,hour,units,need;
        final boolean unlocked,priced,needsBatch,knownPrices,questMissing;
        final int rate,output;
        final Batch batch;
        final Map<Integer,Integer> consumed=new TreeMap<>();

        Result(Job j,int speed) { this(j,speed,null); }
        Result(Job j,int speed,Batch measured) {
            job=j; rate=speed;
            int lvl=levels.getOrDefault(j.skill,0);
            questMissing=!j.quest().isEmpty() && !quests.contains(j.quest());
            unlocked=(!j.members||members) && lvl>=j.level && !questMissing;
            output=j.yieldAt(lvl);
            boolean alchemy=j.product==COINS;
            long each=alchemy?alchValues.getOrDefault(j.alchTarget(),0L):prices.getOrDefault(j.product,0L);
            sale=each*output;
            fee=alchemy?0:tax(each)*output;
            boolean ok=each>0;
            long sum=0, count=Long.MAX_VALUE, missing=0;
            for(Map.Entry<Integer,Integer> input:j.inputs.entrySet()) {
                int id=input.getKey(), qty=input.getValue();
                if(supplies(id)) continue;
                consumed.put(id,qty);
                long price=buy(id);
                ok &= price>0;
                long held=stock.getOrDefault(id,0L);
                count=Math.min(count,held/qty);
                sum+=price*qty;
                missing+=Math.max(0L,(long)speed*qty-held)*price;
            }
            knownPrices=ok;
            units=count; need=missing; cost=sum;
            boolean burns=j.skill.equals(COOK) && !safeOnRange(j.product,lvl);
            batch=burns?measured:null;
            needsBatch=burns && batch==null;
            priced=ok && !needsBatch;
            // Tax is per item. Burned fish consume inputs but have no resale value.
            long net=sale-fee;
            margin=net-cost;
            long proceeds=batch==null?net*rate:net*rate*batch.successes/batch.attempts;
            hour=priced?proceeds-cost*rate:0;
        }

        boolean thinVolume() {
            if(!priced) return false;
            if(job.product!=COINS && sellVolume.containsKey(job.product)) {
                long sold=(long)rate*output;
                if(batch!=null)sold=sold*batch.successes/batch.attempts;
                if(sellVolume.get(job.product)<sold)return true;
            }
            for(Map.Entry<Integer,Integer> e:consumed.entrySet()) {
                Long trades=buyVolume.get(e.getKey());
                if(trades!=null && trades<(long)rate*e.getValue())return true;
            }
            return false;
        }

        long breakEven(int raw) {
            long net=sale-fee;
            return net>0?(cost*raw+net-1)/net:Long.MAX_VALUE;
        }
    }

    List<Result> rank(Map<Job,Integer> rates,String skill,boolean showLocked,boolean ready) {
        return rank(rates,Map.of(),skill,showLocked,ready);
    }
    List<Result> rank(Map<Job,Integer> rates,Map<Job,Batch> batches,String skill,boolean showLocked,boolean ready) {
        List<Result> rows=new ArrayList<>();
        for(Job j:JOBS) {
            if(!skill.equals(ALL) && !skill.equals(j.skill)) continue;
            Result r=new Result(j,rates.getOrDefault(j,j.rate),batches.get(j));
            if(!showLocked && !r.unlocked) continue;
            if(ready && (!r.unlocked || r.units==0)) continue;
            rows.add(r);
        }
        rows.sort(Comparator.comparingInt((Result r)->(r.unlocked?0:2)+(r.priced?0:1))
            .thenComparingLong(r->-r.hour));
        return rows;
    }
}
