package br.estacoes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class EstacoesClient implements ClientModInitializer {
    private static final Identifier TEXTURA = Identifier.of(Estacoes.ID, "textures/entity/relojoeiro_oco.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Estacoes.RELOJOEIRO, context ->
                new BipedEntityRenderer<RelojoeiroEntity, BipedEntityModel<RelojoeiroEntity>>(
                        context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.5f) {
                    @Override
                    public Identifier getTexture(RelojoeiroEntity entity) {
                        return TEXTURA;
                    }
                });
    }
}
