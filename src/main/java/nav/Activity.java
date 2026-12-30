package nav;

import java.util.*;
import static net.runelite.api.gameval.ItemID.*;

/** Noncombat methods with measured yields. No assumed harvest, success rate, or lap speed. */
final class Activity {
    static final String FARM="Farming", THIEF="Thieving", AGILITY="Agility", SUN="Children of the Sun";
    static final List<String> SKILLS=List.of(FARM,THIEF,AGILITY);
    static final int[] COMPOST={BUCKET_ULTRACOMPOST,BUCKET_SUPERCOMPOST,BUCKET_COMPOST,0};
    static final String[] COMPOST_LABELS={"Ultracompost","Supercompost","Compost","None / included in costs"};
    static final List<Activity> ALL=List.of(
        herb("Guam",9,GUAM_SEED,UNIDENTIFIED_GUAM),
        herb("Marrentill",14,MARRENTILL_SEED,UNIDENTIFIED_MARENTILL),
        herb("Tarromin",19,TARROMIN_SEED,UNIDENTIFIED_TARROMIN),
        herb("Harralander",26,HARRALANDER_SEED,UNIDENTIFIED_HARRALANDER),
        herb("Ranarr",32,RANARR_SEED,UNIDENTIFIED_RANARR),
        herb("Toadflax",38,TOADFLAX_SEED,UNIDENTIFIED_TOADFLAX),
        herb("Irit",44,IRIT_SEED,UNIDENTIFIED_IRIT),
        herb("Avantoe",50,AVANTOE_SEED,UNIDENTIFIED_AVANTOE),
        herb("Kwuarm",56,KWUARM_SEED,UNIDENTIFIED_KWUARM),
        herb("Snapdragon",62,SNAPDRAGON_SEED,UNIDENTIFIED_SNAPDRAGON),
        herb("Huasca",65,HUASCA_SEED,UNIDENTIFIED_HUASCA),
        herb("Cadantine",67,CADANTINE_SEED,UNIDENTIFIED_CADANTINE),
        herb("Lantadyme",73,LANTADYME_SEED,UNIDENTIFIED_LANTADYME),
        herb("Dwarf weed",79,DWARF_WEED_SEED,UNIDENTIFIED_DWARF_WEED),
        herb("Torstol",85,TORSTOL_SEED,UNIDENTIFIED_TORSTOL),
        thief("Warriors",25,PICKPOCKET_COIN_POUCH_WARRIOR,18),
        thief("Guards",40,PICKPOCKET_COIN_POUCH_GUARD,30),
        thief("Ardougne knights",55,PICKPOCKET_COIN_POUCH_KNIGHT,50),
        thief("Paladins",70,PICKPOCKET_COIN_POUCH_PALADIN,80),
        new Activity("Rooftop marks",AGILITY,1,GRACE,0,0,10,"marks",
            "Exchange 10 marks of grace at the Rogues' Den for 100 amylase crystals."),
        new Activity("Brimhaven",AGILITY,1,AGILITYARENA_VOUCHER,0,0,60,"vouchers",
            "Exchange 60 vouchers for 100 crystals. Count vouchers, not XP tickets. Include your entrance fee."),
        new Activity("Agility Pyramid",AGILITY,30,AGILITY_PYRAMID_GOLD_PYRAMID,0,10000,0,"tops",
            "Collect the top and sell to Simon Templeton for 10,000 GP. Include water, food and travel."),
        new Activity("Colossal Wyrm",AGILITY,50,VARLAMORE_WYRM_AGILITY_TERMITE,0,0,100,"termites",
            "Speak to Worm Tongue. Exchange 100 termites for 100 amylase crystals.")
    );

    final String name,skill,unit,tip;
    final int level,tracked,seed,coins,pack;
    private Activity(String name,String skill,int level,int tracked,int seed,int coins,int pack,String unit,String tip) {
        this.name=name;this.skill=skill;this.level=level;this.tracked=tracked;this.seed=seed;
        this.coins=coins;this.pack=pack;this.unit=unit;this.tip=tip;
    }
    private static Activity herb(String name,int level,int seed,int item) {
        return new Activity(name,FARM,level,item,seed,0,0,"herbs",
            "Count grimy herbs. Charge one seed and the chosen compost per patch, even for dead crops.");
    }
    private static Activity thief(String name,int level,int item,int coins) {
        return new Activity(name,THIEF,level,item,0,coins,0,"successes",
            "Count successful picks, including doubles once. Include failed attempts in the elapsed time.");
    }
    boolean farm(){return seed!=0;}
    boolean thief(){return skill.equals(THIEF);}
    boolean paladin(){return tracked==PICKPOCKET_COIN_POUCH_PALADIN;}
    boolean needsQuest(Model m){return tracked==VARLAMORE_WYRM_AGILITY_TERMITE && !m.quests.contains(SUN);}
    boolean available(Model m){return m.members && m.levels.getOrDefault(skill,0)>=level && !needsQuest(m);}
    long initialCost(){return tracked==AGILITYARENA_VOUCHER?200:0;}
    static boolean fullRogue(Model m){
        return m.worn.containsAll(Set.of(ROGUESDEN_BODY,ROGUESDEN_HELM,ROGUESDEN_LEGS,ROGUESDEN_GLOVES,ROGUESDEN_BOOTS));
    }
    static Set<Integer> priceIds(){
        Set<Integer> ids=new HashSet<>(Set.of(AMYLASE,CHAOSRUNE));
        for(int id:COMPOST)if(id!=0)ids.add(id);
        for(Activity a:ALL)if(a.farm()){ids.add(a.seed);ids.add(a.tracked);}
        return ids;
    }

    // A snapshot of the prices at review time. Never value the untradeable tokens themselves.
    final class Quote {
        final long material,price,perItem,perUnit;
        final boolean known;
        Quote(Model m,int compost){
            long seedCost=farm()?m.buy(seed):0;
            long compostCost=farm()&&compost!=0?m.buy(compost):0;
            material=seedCost+compostCost;
            int saleItem=farm()?tracked:paladin()?CHAOSRUNE:pack>0?AMYLASE:0;
            price=m.prices.getOrDefault(saleItem,0L);
            perItem=price-Model.tax(price);
            perUnit=coins+perItem*(farm()?1:paladin()?2:pack>0?100:0);
            known=(saleItem==0||price>0)&&(!farm()||(seedCost>0&&(compost==0||compostCost>0)));
        }
        long breakEven(int patches,long extras){
            if(!known || !farm())throw new IllegalStateException("Missing crop quote");
            return (patches*material+extras+perItem-1)/perItem;
        }
    }

    static final class Sample {
        final int count,patches,bonus,compost;
        final double minutes;
        final long extras;
        Sample(int count,int patches,int bonus,int compost,double minutes,long extras) {
            if(count<0||count>1000000||patches<0||patches>10000||bonus<0||bonus>count)
                throw new IllegalArgumentException("Check the counts. Doubles cannot exceed successful picks.");
            if(!Double.isFinite(minutes)||minutes<0||minutes>100000)
                throw new IllegalArgumentException("Check elapsed minutes.");
            if(extras<0||extras>1000000000L)throw new IllegalArgumentException("Check your extra GP costs.");
            this.count=count;this.patches=patches;this.bonus=bonus;
            this.compost=compost;this.minutes=minutes;this.extras=extras;
        }
    }
    final class Result {
        final Sample sample;
        final Quote quote;
        final long net,cost,gross,fee,items;
        final int packs,remainder;
        final Long hourly;
        Result(Model m,Sample s){
            if(farm() && s.patches==0)throw new IllegalArgumentException("Count every planted patch, including failures.");
            if(!farm() && s.minutes<=0)throw new IllegalArgumentException("Enter the full session length in minutes.");
            if(!thief() && s.bonus!=0)throw new IllegalArgumentException("Only pickpockets can double.");
            quote=new Quote(m,s.compost);
            if(!quote.known)throw new IllegalArgumentException("Price unavailable. Try again after prices load.");
            sample=s;
            packs=pack==0?0:s.count/pack;
            remainder=pack==0?0:s.count%pack;
            long successes=s.count+s.bonus;
            items=farm()?s.count:paladin()?successes*2L:packs*100L;
            cost=s.extras+quote.material*s.patches;
            gross=coins*successes+items*quote.price;
            fee=items*Model.tax(quote.price);
            net=gross-fee-cost;
            // Runs span growth cycles. Short sessions and unredeemed tokens should not inflate rankings.
            hourly=farm()||s.minutes<5?null:Math.round(net*60.0/s.minutes);
        }
    }

    /** Read-only inventory deltas. No clock-based guesses about drops or failed attempts. */
    final class Counter {
        final long started;
        int count,bonus;
        double elapsed;
        boolean stopped;
        Counter(long start){started=start;}
        Activity method(){return Activity.this;}
        void observe(Model before,Model after){
            if(stopped || before==null || after==null || after.bankOpen)return;
            long change=after.bag.getOrDefault(tracked,0L)-before.bag.getOrDefault(tracked,0L);
            if(change<=0 || change>1000000-count)return;
            // Suppress transfers when a bank update and a withdrawal arrive together.
            if(before.bank && after.bank) {
                long delta=after.stock.getOrDefault(tracked,0L)-before.stock.getOrDefault(tracked,0L);
                change=Math.min(change,delta);
                if(change<=0)return;
            }
            count+=(int)change;
            if(thief()){
                long extra=after.bag.getOrDefault(COINS,0L)-before.bag.getOrDefault(COINS,0L);
                if(fullRogue(after))bonus+=(int)change;
                else if(extra>0 && extra%coins==0 && extra/coins<=change)bonus+=(int)(extra/coins);
            }
        }
        void finish(long now){
            if(!stopped)elapsed=Math.max(0.01,Math.round((now-started)/600000000.0)/100.0);
            stopped=true;
        }
    }
}
