package com.github.yajatkaul.mega_showdown.render.layerEntities.states;

import com.cobblemon.mod.common.api.scheduling.SchedulingTracker;
import com.cobblemon.mod.common.client.render.models.blockbench.PoseableEntityState;
import com.cobblemon.mod.common.entity.generic.GenericBedrockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TeraHatState extends PoseableEntityState<GenericBedrockEntity> {
    private final SchedulingTracker schedulingTracker;

    public TeraHatState() {
        setPose("idle");
        this.schedulingTracker = new SchedulingTracker();
    }

    @Override
    public @Nullable GenericBedrockEntity getEntity() {
        return null;
    }

    @Override
    public void updatePartialTicks(float partialTicks) {
        this.setCurrentPartialTicks(partialTicks);
    }

    @Override
    public @NotNull SchedulingTracker getSchedulingTracker() {
        return schedulingTracker;
    }
}
