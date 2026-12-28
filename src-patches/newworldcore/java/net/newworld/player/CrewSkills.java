package net.newworld.player;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.puffish.skillsmod.api.SkillsAPI;
import static net.newworld.player.ChapterOne.done;

/** One independent, capped budget per page. Existing Sefer and points source IDs are stable. */
final class CrewSkills {
    private CrewSkills(){}
    private static final ResourceLocation SOURCE=ResourceLocation.parse("newworldcore:logbook");
    private static final Block[] STONES={Blocks.STONE,Blocks.DEEPSLATE,Blocks.GRANITE,Blocks.DIORITE,
        Blocks.ANDESITE,Blocks.TUFF,Blocks.CALCITE,Blocks.NETHERRACK,Blocks.END_STONE};
    private static final int[] WALK={100,400,1000,2500,5000,10000,20000};
    private static final int[] DIG={16,64,192,512,1024,2048,4096};
    private static final String[][] TASKS={
        {"aboard","lab","grid","network","map","synthesis","complete"},
        {},{},
        {"trail","horizon","map","archive","sample_koz","sample_kiragi","sample_arsiv"},
        {"return_home","field_pack","iron","gold","pearl","sample_koz","sample_yarik"},
        {"fe_tour","engine_tour","warp_tour","grid","metals","network","synthesis"}
    };

    static boolean has(ServerPlayer p,String page,String name){
        return SkillsAPI.getCategory(ResourceLocation.fromNamespaceAndPath("newworldcore",page))
                .map(c->c.streamUnlockedSkills(p).anyMatch(s->name.equals(s.getId()))).orElse(false);
    }
    static int efficiency(ServerPlayer p,String first,String second){
        return has(p,"muhendislik",second)?80:has(p,"muhendislik",first)?90:100;
    }
    private static int milestones(long total,int[] limits){
        int n=0;
        for(int v:limits)if(total>=v)n++;
        return n;
    }
    static void update(ServerPlayer p){
        var stats=p.getStats();
        long cm=(long)stats.getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM))
                +stats.getValue(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))
                +stats.getValue(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM));
        long mined=0;
        for(var block:STONES)mined+=stats.getValue(Stats.BLOCK_MINED.get(block));
        var notices=new StringBuilder();
        for(int i=0;i<TASKS.length;i++){
            var category=SkillsAPI.getCategory(ResourceLocation.fromNamespaceAndPath("newworldcore",SkillJournal.PAGES[i])).orElse(null);
            if(category==null)continue;
            int n=i==1?milestones(cm/100,WALK):i==2?milestones(mined,DIG):0;
            for(String key:TASKS[i])if(done(p,key))n++;
            if(n>category.getPoints(p,SOURCE)){
                category.setPointsSilently(p,SOURCE,n);
                if(!notices.isEmpty())notices.append(" • ");
                notices.append(SkillJournal.NAMES[i]).append(" ").append(n).append("/7");
            }
        }
        if(!notices.isEmpty())p.sendSystemMessage(Component.literal("§bBeceriler §f"+notices+" §7• N → Sefer → Beceri günlüğü"));
    }
    static int journal(ServerPlayer p){
        int packed=0;
        for(int i=0;i<SkillJournal.PAGES.length;i++){
            var c=SkillsAPI.getCategory(ResourceLocation.fromNamespaceAndPath("newworldcore",SkillJournal.PAGES[i])).orElse(null);
            if(c==null) continue;
            packed|=Math.clamp(c.getPoints(p,SOURCE),0,7)<<(3*i);
        }
        return SkillJournal.BASE+packed;
    }
}
