package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.newworld.navigation.Navigation0520GeologyDefinitions;
import net.newworld.navigation.Navigation0533DepositTemplates;
import net.newworld.navigation.NavigationDiscoverySavedData;
import net.newworld.navigation.NavigationDiscoverySavedData.Discovery;
import net.newworld.mining.MiningPhaseSavedData;

/** Per-level storage. The level supplies the dimension component of every deposit key. */
public final class DepositRuntime extends SavedData {
    private static final Factory<DepositRuntime> FACTORY = new Factory<>(DepositRuntime::new, DepositRuntime::read);
    private final Map<String, Body> bodies = new HashMap<>();
    private final Map<Long, List<Part>> chunks = new HashMap<>();
    private static final Map<String, Map<Long,List<Navigation0533DepositTemplates.Block>>> SLICES = new HashMap<>();

    private static final class Body {
        final int tier, expected;
        int initial;
        final Map<Long, Part> parts = new HashMap<>();
        long checked = Long.MIN_VALUE;

        Body(int tier, int expected) { this.tier = tier; this.expected = expected; }
        int left() { return parts.values().stream().mapToInt(p -> p.ores.size()).sum(); }
        boolean complete() { return initial > 0 && parts.size() == expected; }
    }

    private static final class Part {
        final Map<Long, String> ores = new HashMap<>();
        boolean changed(LevelChunk chunk) {
            return ores.entrySet().removeIf(e -> !e.getValue().equals(id(chunk.getBlockState(BlockPos.of(e.getKey())))));
        }
    }

    private static String id(BlockState state) { return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(); }
    private static String key(String family, int x, int y, int z) {
        return ResourceLocation.parse(family).getPath() + "/" + BlockPos.asLong(x, y, z);
    }
    private static DepositRuntime data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "newworld_reserves_v1");
    }
    private Part add(Body body, long chunk) {
        Part part = new Part();
        body.parts.put(chunk, part);
        chunks.computeIfAbsent(chunk, c -> new ArrayList<>()).add(part);
        return part;
    }
    private static DepositRuntime read(CompoundTag tag, HolderLookup.Provider lookup) {
        DepositRuntime db = new DepositRuntime();
        for (Tag entry : tag.getList("deposits", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag)entry;
            Body b = new Body(t.getInt("tier"), t.getInt("expected"));
            b.initial = t.getInt("initial");
            db.bodies.put(t.getString("key"), b);
            for (Tag item : t.getList("parts", Tag.TAG_COMPOUND)) {
                CompoundTag p = (CompoundTag)item;
                Part part = db.add(b, p.getLong("chunk"));
                CompoundTag groups = p.getCompound("ores");
                for (String block : groups.getAllKeys())
                    for (long pos : groups.getLongArray(block)) part.ores.put(pos, block);
            }
        }
        return db;
    }
    @Override public CompoundTag save(CompoundTag root, HolderLookup.Provider lookup) {
        ListTag deposits = new ListTag();
        bodies.forEach((key, b) -> {
            CompoundTag t = new CompoundTag();
            t.putString("key", key);
            t.putInt("tier", b.tier);
            t.putInt("initial", b.initial);
            t.putInt("expected", b.expected);
            ListTag parts = new ListTag();
            b.parts.forEach((chunk, part) -> {
                CompoundTag p = new CompoundTag(), ores = new CompoundTag();
                p.putLong("chunk", chunk);
                Map<String, List<Long>> groups = new HashMap<>();
                part.ores.forEach((pos, block) -> groups.computeIfAbsent(block, k -> new ArrayList<>()).add(pos));
                groups.forEach(ores::putLongArray);
                p.put("ores", ores);
                parts.add(p);
            });
            t.put("parts", parts);
            deposits.add(t);
        });
        root.put("deposits", deposits);
        return root;
    }

    // Templates are always centered at chunk-local 8,8. Split once, including only occupied chunks.
    private static Map<Long,List<Navigation0533DepositTemplates.Block>> split(Navigation0533DepositTemplates.Template t) {
        Map<Long,List<Navigation0533DepositTemplates.Block>> parts = new HashMap<>();
        for (var b : t.blocks()) {
            long k = ChunkPos.asLong((8 + b.x() - t.sx()/2) >> 4, (8 + b.z() - t.sz()/2) >> 4);
            parts.computeIfAbsent(k, ignore -> new ArrayList<>()).add(b);
        }
        return parts;
    }

    /** Registered via the original chunk event listener. Never request or edit adjacent chunks. */
    public static void generate(Object raw) {
        if (!(raw instanceof ChunkEvent.Load event) || !(event.getLevel() instanceof ServerLevel world)
                || !(event.getChunk() instanceof LevelChunk chunk) || !world.getServer().isSameThread()) return;
        boolean nether = world.dimension().equals(ServerLevel.NETHER);
        if (!nether && !world.dimension().equals(ServerLevel.OVERWORLD)) return;
        DepositRuntime db = data(world);
        long k = chunk.getPos().toLong();
        for (Part p : db.chunks.getOrDefault(k, List.of())) if (p.changed(chunk)) db.setDirty();
        if (!event.isNewChunk()) return;
        String dimension = world.dimension().location().toString();
        int cx = chunk.getPos().x, cz = chunk.getPos().z;
        for (var d : Navigation0520GeologyDefinitions.all()) {
            if (!ResourceLocation.parse(d.dimension()).toString().equals(dimension)) continue;
            int spacing = Math.max(2, Math.round(d.spacing()/16f)), spread = spacing - Math.max(1, spacing * 2/5);
            for (int rx = Math.floorDiv(cx-2,spacing); rx <= Math.floorDiv(cx+2,spacing); rx++)
                for (int rz = Math.floorDiv(cz-2,spacing); rz <= Math.floorDiv(cz+2,spacing); rz++) {
                    long seed = world.getSeed() + rx * 341873128712L + rz * 132897987541L + d.salt();
                    int[] c = PlayerGeologicalFieldSurvey0620.candidateCoordinates(seed, spacing, spread, rx, rz, d.minY(), d.maxY(), nether);
                    int dx = cx - (c[0] >> 4), dz = cz - (c[2] >> 4);
                    if (Math.abs(dx)>2 || Math.abs(dz)>2 || DepositShape.sample(seed,7,1,3)>=d.chancePermille()) continue;
                    var t = Navigation0533DepositTemplates.get(d.id());
                    if (t == null) continue;
                    var slices = SLICES.computeIfAbsent(d.id(), ignored -> split(t));
                    var blocks = slices.get(ChunkPos.asLong(dx, dz));
                    if (blocks == null) continue;
                    Body body = db.bodies.computeIfAbsent(key(d.id(), c[0], c[1], c[2]),
                            ignored -> new Body(DepositShape.tier(seed), slices.size()));
                    if (body.parts.containsKey(k)) continue;
                    Part part = db.add(body, k);
                    String biome = chunk.getNoiseBiome(cx*4+2, c[1]>>2, cz*4+2).unwrapKey()
                            .map(b -> b.location().getPath()).orElse("");
                    int threshold = 260 - 55*body.tier - DepositShape.richness(biome);
                    for (var b : blocks) {
                        int x = c[0] + b.x() - t.sx()/2, y = c[1] + b.y() - t.sy()/2, z = c[2] + b.z() - t.sz()/2;
                        double band = DepositShape.noise(seed,x,y,z);
                        if (band < threshold) continue;
                        String ore = t.palette()[b.state()];
                        for (int extra = 0; extra <= body.tier && band >= threshold + 110 * extra; extra++) {
                            int h = y + (extra == 2 ? -2 : extra);
                            BlockPos pos = new BlockPos(x,h,z);
                            if (world.isOutsideBuildHeight(h)) continue;
                            BlockState old = chunk.getBlockState(pos);
                            if (old.hasBlockEntity() || !(nether ? old.is(Blocks.NETHERRACK) || old.is(Blocks.BASALT) || old.is(Blocks.BLACKSTONE)
                                    : old.is(BlockTags.BASE_STONE_OVERWORLD))) continue;
                            String chosen = ore;
                            if (DepositShape.sample(seed ^ 431, x,h,z) < 3)
                                chosen = nether ? "minecraft:nether_gold_ore" : biome.contains("badlands") ? "minecraft:gold_ore" : "minecraft:emerald_ore";
                            if (!nether) chosen = PlayerGeologicalFieldSurvey0620.depthVariant(chosen,h);
                            Block target = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(chosen));
                            if (target == Blocks.AIR || target == old.getBlock()) continue;
                            if (chunk.setBlockState(pos, target.defaultBlockState(), false) == null) continue;
                            if (target != Blocks.CALCITE && target != Blocks.GRAVEL && target != Blocks.AMETHYST_BLOCK)
                                part.ores.put(pos.asLong(), chosen);
                        }
                    }
                    body.initial += part.ores.size();
                    if (!part.ores.isEmpty()) chunk.setUnsaved(true);
                    db.setDirty();
                }
        }
    }

    /** Only called after extraction commits, never on a full-buffer rollback. */
    public static void mined(Object level, Object target) {
        if (!(level instanceof ServerLevel world) || !(target instanceof BlockPos pos)) return;
        DepositRuntime db = data(world);
        for (Part p : db.chunks.getOrDefault(ChunkPos.asLong(pos), List.of())) {
            String expected = p.ores.get(pos.asLong());
            if (expected != null && !expected.equals(id(world.getBlockState(pos)))) {
                p.ores.remove(pos.asLong());
                db.setDirty();
            }
        }
    }

    private static Body measurement(ServerLevel origin, Discovery d) {
        if (d == null || !"GEOLOGY".equalsIgnoreCase(d.kind) || d.depositId == null
                || ResourceLocation.tryParse(d.depositId) == null) return null;
        ServerLevel level = origin.getServer().getLevel("minecraft:the_nether".equals(d.dimension) ? ServerLevel.NETHER : ServerLevel.OVERWORLD);
        if (level == null || !level.dimension().location().toString().equals(d.dimension)) return null;
        DepositRuntime db = data(level);
        Body body = db.bodies.get(key(d.depositId,d.x,d.y,d.z));
        if (body != null && body.checked != level.getGameTime()) {
            body.checked = level.getGameTime();
            body.parts.forEach((key,p) -> {
                LevelChunk loaded = level.getChunkSource().getChunkNow(ChunkPos.getX(key),ChunkPos.getZ(key));
                if (loaded != null && p.changed(loaded)) db.setDirty();
            });
        }
        return body;
    }
    public static int remaining(Object player, Object record) {
        if (!(player instanceof ServerPlayer p) || !(record instanceof Discovery d)) return -1;
        Body b = measurement(p.serverLevel(),d);
        return b != null && b.complete() ? b.left() : -1;
    }
    public static String selected(Object level, String ship, Object state, String fallback) throws Exception {
        if (!(level instanceof ServerLevel world) || !(state instanceof MiningPhaseSavedData.State phase)) return fallback;
        var data = NavigationDiscoverySavedData.get(world);
        Object row = ((Map<?,?>)PlayerOverview0670.field(data,"ships")).get(ship);
        if (row == null) return fallback;
        Object record = ((Map<?,?>)PlayerOverview0670.field(row,"discoveries")).get(PlayerOverview0670.field(row,"selectedKey"));
        if (!(record instanceof Discovery d) || !"GEOLOGY".equals(d.kind) || !Objects.equals(phase.exteriorDimension,d.dimension)
                || Math.abs((d.x>>4)-phase.chunkX)>1 || Math.abs((d.z>>4)-phase.chunkZ)>1) return fallback;
        Body b = measurement(world,d);
        if (b == null || !b.complete()) return "RESERVE UNMEASURED";
        return DepositShape.remaining(b.tier,b.left(),b.initial);
    }
}
