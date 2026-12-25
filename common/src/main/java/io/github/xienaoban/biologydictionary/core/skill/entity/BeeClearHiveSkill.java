package io.github.xienaoban.biologydictionary.core.skill.entity;

import io.github.xienaoban.biologydictionary.core.property.VanillaEntityProperties;
import io.github.xienaoban.biologydictionary.core.skill.EntityTargetedSkill;
import io.github.xienaoban.biologydictionary.core.skill.SkillCost;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.animal.bee.Bee;

public record BeeClearHiveSkill() implements EntityTargetedSkill<Bee> {
    public static final Meta<BeeClearHiveSkill> META = new BuiltInMeta<>(
            BeeClearHiveSkill.class,
            SkillCost.ofExpPoints(1),
            buf -> new BeeClearHiveSkill());

    @Override
    public void write(FriendlyByteBuf buf) {}

    @Override
    public void serverDo(ServerContext<Bee> ctx) {
        VanillaEntityProperties.OfBee.createHivePosProperty().withVal(null).setTo(ctx.entity());
    }
}
