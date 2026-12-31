package com.teamtea.eclipticseasons.mixin.common.entity;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.teamtea.eclipticseasons.api.EclipticSeasonsApi;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Entity.class})
public abstract class MixinEntity {
    //
    // @Shadow
    // private Level level;

    @Shadow
    public abstract Level level();

    @WrapOperation(at = {@At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;")},
            method = {"playStepSound"})
    public BlockSoundSet eclipticseasons$playStepSound(BlockState instance, LevelReader levelReader, Operation<BlockSoundSet> original, @Local(argsOnly = true) BlockPos pos) {
        if (EclipticSeasonsApi.getInstance().isSnowyBlock(this.level(), instance, pos))
            instance = Blocks.SNOW.defaultBlockState();
        return original.call(instance, levelReader);
    }

    @WrapOperation(at = {@At(value = "NEW",
            target = "(Lnet/minecraft/core/particles/ParticleType;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/core/particles/BlockParticleOption;")},
            method = {"spawnSprintParticle"})
    public BlockParticleOption eclipticseasons$spawnSprintParticle_snow(ParticleType<?> type, BlockState state, Operation<BlockParticleOption> original, @Local(ordinal = 0) BlockPos pos) {
        if (EclipticSeasonsApi.getInstance().isSnowyBlock(this.level(), state, pos)) {
            state = Blocks.SNOW.defaultBlockState();
        }
        return original.call(type, state);
    }
}
