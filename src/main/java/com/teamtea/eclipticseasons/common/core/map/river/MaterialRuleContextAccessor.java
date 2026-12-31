package com.teamtea.eclipticseasons.common.core.map.river;

import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;

public final class MaterialRuleContextAccessor {
    private static final MethodHandle RANDOM_STATE_GETTER;

    static {
        try {
            Field field = MaterialRuleContext.class.getDeclaredField("randomState");
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(MaterialRuleContext.class, MethodHandles.lookup());
            RANDOM_STATE_GETTER = lookup.unreflectGetter(field);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static RandomState getRandomState(MaterialRuleContext context) {
        try {
            return (RandomState) RANDOM_STATE_GETTER.invokeExact(context);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }
}
