package io.github.xienaoban.biologydictionary.platform.util;

import io.github.xienaoban.biologydictionary.platform.ClientOnly;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.fish.WaterAnimal;

@ClientOnly
public final class RenderUtils {

    public static <E extends Entity, S extends EntityRenderState> EntityRenderer<E, S> getRenderer(
        EntityRenderDispatcher renderDispatcher, E entity) {
        return Misc.cast(renderDispatcher.getRenderer(entity));
    }

    public static <E extends Entity, S extends EntityRenderState> EntityRenderState createRenderState(
        EntityRenderer<E, S> renderer) {
        return renderer.createRenderState();
    }

    public static <E extends Entity, S extends EntityRenderState> void extractRenderState(
        EntityRenderer<E, S> renderer, E entity, S renderState) {
        extractRenderState(renderer, entity, renderState, 1F);
    }

    public static <E extends Entity, S extends EntityRenderState> void extractRenderState(
        EntityRenderer<E, S> renderer, E entity, S renderState, float tickDelta) {
        renderer.extractRenderState(entity, renderState, tickDelta);
    }

    /**
     * State-side counterpart to {@link EntityUtils#setupForDisplay}, for detached models as marked
     * by {@link EntityUtils#setAsDetachedModel}. Such an entity never enters a level, so nothing
     * ever updates its fluid interaction and a water animal would be rendered as beached.
     */
    public static void setupForDisplay(Entity entity, EntityRenderState renderState) {
        if (entity instanceof WaterAnimal && renderState instanceof LivingEntityRenderState state) {
            state.isInWater = true;
        }
    }

    public static <E extends Entity, S extends EntityRenderState> S createRenderState(
        EntityRenderDispatcher renderDispatcher, E entity) {
        return createRenderState(renderDispatcher, entity, 1F);
    }

    public static <E extends Entity, S extends EntityRenderState> S createRenderState(
        EntityRenderDispatcher renderDispatcher, E entity, float tickDelta) {
        return Misc.cast(renderDispatcher.extractEntity(entity, tickDelta));
    }

    public static void renderBodyOnly(EntityRenderState entityRenderState) {
        entityRenderState.lightCoords = 15728880;
        entityRenderState.shadowPieces.clear();
        entityRenderState.outlineColor = 0;
        entityRenderState.leashStates = null;
        entityRenderState.nameTag = null;
    }
}
