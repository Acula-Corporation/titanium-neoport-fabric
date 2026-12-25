package com.acula.neoport.fluid;

import net.minecraft.world.phys.Vec3;

/** Collects how one fluid touches an entity in the current tick. */
public final class FluidContact {
    public double height;
    public Vec3 flow = Vec3.ZERO;
    public int blocks;
}
