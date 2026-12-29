package net.newworld.player;

import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Keep old inventory_changed evidence when a component was used before its page opened. */
@EventBusSubscriber(modid="newworldcore")
public final class WorkshopEvidence {
    private record ItemGoal(long task,String node,String item,long count){}
    private static final List<ItemGoal> ITEMS=load();
    private static List<ItemGoal> load(){
        try(var reader=new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(WorkshopEvidence.class.getResourceAsStream("/newworld-item-evidence.txt")),
                StandardCharsets.UTF_8))){
            return reader.lines().map(line->{
                String[] fields=line.split(" ");
                return new ItemGoal(Long.parseLong(fields[0],16),fields[1],fields[2],Long.parseLong(fields[3]));
            }).toList();
        }catch(IOException ex){throw new UncheckedIOException(ex);}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || p.tickCount%100!=0)return;
        var book=ServerQuestFile.INSTANCE;
        if(book!=null)book.getTeamData(p).ifPresent(data->credit(p,book,data));
    }
    static void credit(ServerPlayer p,ServerQuestFile book,TeamData data){
        for(var goal:ITEMS){
            if(!(book.getTask(goal.task()) instanceof ItemTask task) || data.isCompleted(task)
                || !data.canStartTasks(task.getQuest()) || task.consumesResources()
                || task.getMaxProgress()!=goal.count() || !ChapterOne.done(p,goal.node()))continue;
            if(BuiltInRegistries.ITEM.getKey(task.getItemStack().getItem()).toString().equals(goal.item()))
                data.setProgress(task,goal.count());
        }
    }
}
