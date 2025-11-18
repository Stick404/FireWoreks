package com.github.Stick404.fireworeks.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

@Environment(value= EnvType.CLIENT)
public class FireWorekRenderingState extends EntityRenderState {
    public final ItemStackRenderState item = new ItemStackRenderState();
}
