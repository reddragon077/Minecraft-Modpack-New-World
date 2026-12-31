package net.newworld.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.newworld.player.BridgeUpgrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ChunkSerializer.class,remap=false)
abstract class BridgeLoadMixin {
    @Inject(method="read",at=@At("HEAD"))
    private static void newworldcore$readWall(ServerLevel level,PoiManager poi,RegionStorageInfo info,
            ChunkPos pos,CompoundTag data,CallbackInfoReturnable<ProtoChunk> ci){
        if("dwm".equals(level.dimension().location().getNamespace()))BridgeUpgrade.migrate(data);
    }
}
