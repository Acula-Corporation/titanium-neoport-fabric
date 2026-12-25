/*
 * Copyright (c) Forge Development LLC and contributors
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.acula.neoport.client.model;

import com.acula.neoport.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluid;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * An item with its fluid drawn through a mask. The parent model gives the item texture ({@code layer0}),
 * the mask ({@code fluid}) and the transforms. The fluid has tint index 1.
 */
public class FluidContainerModel implements UnbakedModel {
    public static final ResourceLocation BUCKET = ResourceLocation.fromNamespaceAndPath("neoport", "item/bucket_drip");

    private static final int FLUID_TINT = 1;
    // Slightly thicker than the item itself, so that the fluid is always in front of it.
    private static final float FRONT = 7.499F;
    private static final float BACK = 8.501F;

    private final ResourceLocation parentId;
    private final Fluid fluid;
    private BlockModel parent;

    public FluidContainerModel(ResourceLocation parentId, Fluid fluid) {
        this.parentId = parentId;
        this.fluid = fluid;
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        return List.of(this.parentId);
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
        this.parent = (BlockModel) resolver.apply(this.parentId);
        this.parent.resolveParents(resolver);
    }

    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) {
        BakedModel item = new ItemModelGenerator().generateBlockModel(sprites, this.parent).bake(baker, this.parent, sprites, state, false);
        TextureAtlasSprite mask = sprites.apply(this.parent.getMaterial("fluid"));
        TextureAtlasSprite texture = sprites.apply(new Material(TextureAtlas.LOCATION_BLOCKS, IClientFluidTypeExtensions.of(this.fluid).getStillTexture()));

        List<BakedQuad> quads = new ArrayList<>(item.getQuads(null, null, RandomSource.create()));
        FaceBakery bakery = new FaceBakery();
        for (BlockElement element : createMaskElements(mask.contents())) {
            element.faces.forEach((side, face) ->
                    quads.add(bakery.bakeQuad(element.from, element.to, face, texture, side, state, element.rotation, element.shade)));
        }

        Map<Direction, List<BakedQuad>> culledQuads = new EnumMap<>(Direction.class);
        for (Direction side : Direction.values()) culledQuads.put(side, List.of());
        return new SimpleBakedModel(quads, culledQuads, false, false, false, texture, this.parent.getTransforms(), ItemOverrides.EMPTY);
    }

    /** Covers the opaque pixels of the mask with as few boxes as a simple scan finds. */
    private static List<BlockElement> createMaskElements(SpriteContents mask) {
        int width = mask.width();
        int height = mask.height();
        BitSet opaque = new BitSet(width * height);
        mask.getUniqueFrames().forEach(frame -> {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (!mask.isTransparent(frame, x, y)) opaque.set(x + y * width);
                }
            }
        });

        List<BlockElement> elements = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!opaque.get(x + y * width)) continue;
                int xEnd = x + 1;
                while (xEnd < width && opaque.get(xEnd + y * width)) xEnd++;
                int yEnd = y + 1;
                while (yEnd < height && opaque.nextClearBit(x + yEnd * width) >= xEnd + yEnd * width) yEnd++;
                for (int row = y; row < yEnd; row++) opaque.clear(x + row * width, xEnd + row * width);

                Map<Direction, BlockElementFace> faces = new HashMap<>();
                for (Direction side : Direction.values()) {
                    faces.put(side, new BlockElementFace(null, FLUID_TINT, "fluid", new BlockFaceUV(null, 0)));
                }
                elements.add(new BlockElement(
                        new Vector3f(16F * x / width, 16F - 16F * yEnd / height, FRONT),
                        new Vector3f(16F * xEnd / width, 16F - 16F * y / height, BACK),
                        faces, null, true));
            }
        }
        return elements;
    }
}
