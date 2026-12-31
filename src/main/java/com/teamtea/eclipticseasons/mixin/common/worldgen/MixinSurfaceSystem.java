package com.teamtea.eclipticseasons.mixin.common.worldgen;


import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.teamtea.eclipticseasons.api.EclipticSeasonsApi;
import com.teamtea.eclipticseasons.common.core.map.BiomeHolder;
import com.teamtea.eclipticseasons.common.core.map.MapChecker;
import com.teamtea.eclipticseasons.common.core.map.river.MaterialRuleContextAccessor;
import com.teamtea.eclipticseasons.common.core.map.river.RiverBiomeResolver;
import com.teamtea.eclipticseasons.common.registry.AttachmentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warp.net.neoforged.neoforge.server.ServerLifecycleHooks;

@Mixin(ChunkTerrainBuilder.class)
public abstract class MixinSurfaceSystem {
    @Shadow
    @Final
    private MaterialRuleContext ruleContext;

    @Shadow
    @Final
    private BlockPos.MutableBlockPos mutablePos;
    private RandomState eclipticseasons$randomState;

    @Inject(at = {@At(value = "HEAD")},
            method = {"fillChunk"})
    public void eclipticseasons$buildSurface_cacheBiome_init(
            ChunkAccess chunk, NoiseChunk noiseChunk, CarvingMask carvingMask, CallbackInfo ci, @Share("biomeArrays") LocalRef<int[]> biomeHolderLocalRef, @Share("intCounter") LocalIntRef localIntRef, @Share("signal") LocalIntRef signal, @Share("biomes") LocalRef<Registry<Biome>> biomesRef, @Share(value = "sampler", namespace = EclipticSeasonsApi.MODID) LocalRef<Climate.Sampler> sampler, @Share(value = "bufferPool", namespace = EclipticSeasonsApi.MODID) LocalRef<DensityBufferPool> bufferPool
    ) {
        // BiomeHolder biomeHolder1 = chunk.getData(AttachmentRegistry.BIOME_HOLDER);
        biomeHolderLocalRef.set(new int[256]);
        localIntRef.set(0);
        eclipticseasons$randomState = MaterialRuleContextAccessor.getRandomState(ruleContext);
        signal.set(BiomeHolder.FLAG_NEED_VERSION);
        if (ServerLifecycleHooks.getCurrentServer() instanceof MinecraftServer currentServer)
            biomesRef.set(currentServer.registryAccess().lookupOrThrow(Registries.BIOME));
        bufferPool.set(eclipticseasons$randomState.acquireDensityBufferPool());
        try {
            sampler.set(eclipticseasons$randomState.createClimateSampler(SamplerContext.builder().enableCaches().useBufferArena(bufferPool.get()).build()));
        } catch (Exception e) {
            sampler.set(eclipticseasons$randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED));
        }
    }

    @Inject(at = {@At(value = "INVOKE_ASSIGN",
            shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/level/chunk/ChunkAccess;getBiome(III)Lnet/minecraft/core/Holder;")},
            method = {"fillChunk"})
    public void eclipticseasons$buildSurface_cacheBiome(
            ChunkAccess chunk, NoiseChunk noiseChunk, CarvingMask carvingMask, CallbackInfo ci, @Local(name = "surfaceBiome") Holder<Biome> biomeHolder, @Share("biomeArrays") LocalRef<int[]> biomeHolderLocalRef, @Share("intCounter") LocalIntRef localIntRef, @Share("signal") LocalIntRef signal, @Share("biomes") LocalRef<Registry<Biome>> biomesRef, @Share(value = "sampler", namespace = EclipticSeasonsApi.MODID) LocalRef<Climate.Sampler> sampler) {
        Registry<Biome> biomes = biomesRef.get();
        if (biomes == null) return;
        int i = MapChecker.biomeToId(biomes, biomeHolder.value());
        if (i > -1 && i < biomes.size()) {
            BlockPos.MutableBlockPos blockPos = mutablePos;
            biomeHolderLocalRef.get()[((blockPos.getX() & 15) * 16) + (blockPos.getZ() & 15)] = i;
            localIntRef.set(localIntRef.get() + 1);
            if (MapChecker.isSmallBiome(biomeHolder)) {
                // signal.set(BiomeHolder.FLAG_FILL_SMALL);
                Climate.TargetPoint sample = RiverBiomeResolver.getClimateTargetPoint(sampler.get(), blockPos);
                ResourceKey<Biome> biomeResourceKey = RiverBiomeResolver.getClimateBiome(sample);
                int newBiomeID = MapChecker.biomeToId(biomes, biomes.getValue(biomeResourceKey));
                if (newBiomeID > -1 && i < biomes.size()) {
                    biomeHolderLocalRef.get()[((blockPos.getX() & 15) * 16) + (blockPos.getZ() & 15)] = newBiomeID;
                }
            }
        }
    }

    @Inject(at = {@At(value = "RETURN")},
            method = {"fillChunk"})
    public void eclipticseasons$buildSurface_cacheBiome_end(
            ChunkAccess chunk, NoiseChunk noiseChunk, CarvingMask carvingMask, CallbackInfo ci, @Share("biomeArrays") LocalRef<int[]> biomeHolderLocalRef, @Share("intCounter") LocalIntRef localIntRef, @Share("signal") LocalIntRef signal, @Share(value = "bufferPool", namespace = EclipticSeasonsApi.MODID) LocalRef<DensityBufferPool> bufferPool
    ) {
        // BiomeHolder biomeHolder1 = chunk.getData(AttachmentRegistry.BIOME_HOLDER);
        if (localIntRef.get() == 256) {
            // AttachmentRegistry.BIOME_HOLDER.get(protoChunk)
            //         .copyFrom(new BiomeHolder(biomeHolderLocalRef.get(), true, signal.get()));
            chunk.setAttached(AttachmentRegistry.BIOME_HOLDER,
                    new BiomeHolder(biomeHolderLocalRef.get(), true, signal.get()));
        }
        eclipticseasons$randomState.releaseDensityBufferPool(bufferPool.get());
    }
}
