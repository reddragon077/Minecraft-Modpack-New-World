import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.util.SimpleBitStorage;
import net.newworld.player.BridgeUpgrade;

/** Standalone regression check against the final JAR and Minecraft runtime libraries. */
public final class BridgeMigrationTest {
    private static final String OLD = "computercraft:monitor_advanced";

    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static CompoundTag named(String name) {
        var t = new CompoundTag();
        t.putString("Name",name);
        return t;
    }

    private static CompoundTag entity(String id, int x, int y, int z) {
        var b = new CompoundTag();
        b.putString("id",id);
        b.putInt("x",x);
        b.putInt("y",y);
        b.putInt("z",z);
        return b;
    }

    private static void verify(int cx,int cz,boolean custom,boolean missingAnchor) {
        var chunk = new CompoundTag();
        chunk.putInt("xPos",cx);
        chunk.putInt("zPos",cz);
        var section = new CompoundTag();
        var states = new CompoundTag();
        var sections = new ListTag();
        var entities = new ListTag();
        var palette = new ListTag();
        // Force a four-to-five bit transition while retaining an unrelated monitor.
        palette.add(named("minecraft:air"));
        palette.add(named(OLD));
        palette.add(named("minecraft:chest"));
        for (int i=3;i<16;i++) palette.add(named("test:fitting_"+i));
        var indices = new int[4096];
        for (int i=3;i<16;i++) indices[3800+i]=i;
        var expected = new HashMap<Integer,CompoundTag>();
        int anchors=0;
        for (int i=0;i<4096;i++) {
            int x=cx*16+(i&15),y=128+(i>>8),z=cz*16+((i>>4)&15);
            var target = BridgeUpgrade.tile(x,y,z);
            if (target==null) continue;
            boolean anchor=target.contains("Properties");
            if (custom && x==1 && y==130 && z==12 || missingAnchor && anchor) {
                var chest=entity("minecraft:chest",x,y,z);
                chest.putString("CustomName","Player storage");
                entities.add(chest);
                indices[i]=2;
                expected.put(i,named("minecraft:chest"));
            } else {
                indices[i]=1;
                expected.put(i,target);
                entities.add(entity(OLD,x,y,z));
                if (anchor) anchors++;
            }
        }
        indices[4095]=1;
        var spare=entity(OLD,cx*16+15,143,cz*16+15);
        entities.add(spare);
        states.put("palette",palette);
        states.putLongArray("data",new SimpleBitStorage(4,4096,indices).getRaw());
        section.putByte("Y",(byte)8);
        section.put("block_states",states);
        sections.add(section);
        chunk.put("sections",sections);
        chunk.put("block_entities",entities);
        BridgeUpgrade.migrate(chunk);
        var saved=chunk.copy();
        BridgeUpgrade.migrate(chunk);
        check(saved.equals(chunk),"second load changed a migrated chunk");
        var all=states.getList("palette",10);
        int bits=Math.max(4,32-Integer.numberOfLeadingZeros(all.size()-1));
        var data=new SimpleBitStorage(bits,4096,states.getLongArray("data"));
        for (int i=0;i<4096;i++) {
            var wanted=expected.getOrDefault(i,palette.getCompound(indices[i]));
            check(wanted.equals(all.getCompound(data.get(i))),"block at "+i);
        }
        check(entities.contains(spare),"unrelated monitor");
        check(entities.stream().filter(a->"newworldcore:wall_display".equals(((CompoundTag)a).getString("id"))).count()==anchors,"anchors");
        check(entities.stream().filter(a->OLD.equals(((CompoundTag)a).getString("id"))).count()==1,"monitor tags");
        check(entities.stream().filter(a->"Player storage".equals(((CompoundTag)a).getString("CustomName"))).count()==
              Arrays.stream(indices).filter(i->i==2).count(),"custom NBT");
    }

    public static void main(String[] args) {
        for (int x=-1;x<=0;x++) for (int z=-1;z<=0;z++) {
            verify(x,z,false,false);
            verify(x,z,true,false);
            verify(x,z,true,true);
        }
        System.out.println("12 migration cases passed including edited tiles, absent controllers, custom NBT, repacking and reloading.");
    }
}
