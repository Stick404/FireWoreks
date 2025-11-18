package com.github.Stick404.fireworeks.client;

import com.github.Stick404.fireworeks.Fireworeks;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class FireworeksClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRenderers.register(Fireworeks.FIREWOREK_ROCKET, FireWorekRenderer::new);
    }
}
