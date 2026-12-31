import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.newworld.player.BridgeUpgrade;

/** Convert only the stock DWM bridge palette. Ship templates have an offset of (−16,106,−39). */
public class BridgeTemplate {
    public static void main(String[] args)throws Exception{
        var root=NbtIo.readCompressed(Path.of(args[0]),NbtAccounter.create(64_000_000));
        var old=root.getList("palette",10);
        var next=new ListTag();
        Map<CompoundTag,Integer> keys=new LinkedHashMap<>();
        int tiles=0,air=0,anchors=0;
        for(var tag:root.getList("blocks",10)){
            var b=(CompoundTag)tag;
            var s=old.getCompound(b.getInt("state"));
            var name=s.getString("Name");
            if(name.equals("computercraft:monitor_advanced")){
                var at=b.getList("pos",3);
                s=Objects.requireNonNull(BridgeUpgrade.tile(at.getInt(0)-16,at.getInt(1)+106,at.getInt(2)-39));
                b.remove("nbt");tiles++;
                if(s.contains("Properties"))anchors++;
            }else if(name.startsWith("computercraft:")||name.endsWith("_computer_link")){
                s=new CompoundTag();s.putString("Name","minecraft:air");b.remove("nbt");air++;
            }
            b.putInt("state",keys.computeIfAbsent(s,k->{next.add(k);return next.size()-1;}));
        }
        if(tiles!=82||anchors!=3||air!=80)throw new IOException("Unexpected bridge geometry");
        root.put("palette",next);
        var out=Path.of(args[1]);
        NbtIo.writeCompressed(root,out);
        if(!NbtIo.readCompressed(out,NbtAccounter.create(64_000_000)).equals(root))throw new IOException("Round trip");
        System.out.println("Verified 3 anchors, 79 glass tiles and 80 retired blocks");
    }
}
