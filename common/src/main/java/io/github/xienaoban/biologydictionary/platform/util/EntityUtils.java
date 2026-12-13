package io.github.xienaoban.biologydictionary.platform.util;

import io.github.xienaoban.biologydictionary.mixin.entity.HorseIMixin;
import io.github.xienaoban.biologydictionary.mixin.entity.LivingEntityIMixin;
import io.github.xienaoban.biologydictionary.mixin.entity.MobIMixin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class EntityUtils {
    public static void init() {
        EntityVanillaDeobfuscation.clazzToName.get(null);
    }

    // ============================================================================ //
    //                              Entity Class Utils                              //
    // ============================================================================ //

    public static List<Class<? extends Entity>> topDown(Entity entity) {
        return topDown(entity.getClass());
    }

    public static List<Class<? extends Entity>> bottomUp(Entity entity) {
        return bottomUp(entity.getClass());
    }

    public static List<Class<? extends Entity>> topDown(Class<? extends Entity> entityClazz) {
        List<Class<? extends Entity>> list = bottomUp(entityClazz);
        Collections.reverse(list);
        return list;
    }

    public static List<Class<? extends Entity>> bottomUp(Class<? extends Entity> entityClazz) {
        List<Class<? extends Entity>> list = new ArrayList<>();
        Class<? extends Entity> clazz = entityClazz;
        while (clazz != Entity.class) {
            list.add(clazz);
            clazz = clazz.getSuperclass().asSubclass(Entity.class);
        }
        list.add(Entity.class);
        return list;
    }

    public static List<Class<? extends Entity>> getVanillaEntityClazzes() {
        return EntityVanillaDeobfuscation.clazzes;
    }

    public static boolean isVanillaEntity(Entity entity) {
        return isVanillaEntity(entity.getClass());
    }

    public static boolean isVanillaEntity(Class<? extends Entity> entityClass) {
        return EntityVanillaDeobfuscation.clazzToName.containsKey(entityClass);
    }

    /**
     * Get deobfuscated class name of the vanilla entity class (or interfaces).
     * @param clazz Entity class
     * @return deobfuscated class name or null if not vanilla entity class
     */
    public static String getDeobfuscatedName(Class<?> clazz) {
        return EntityVanillaDeobfuscation.clazzToName.get(clazz);
    }

    public static <E extends Entity> E create(E entity) {
        return create(getEntityType(entity), getLevel(entity));
    }

    public static <E extends Entity> E create(EntityType<E> entityType, Level level) {
        return create(entityType, level, EntitySpawnReason.LOAD);
    }

    public static <E extends Entity> E create(EntityType<E> entityType, Level level, EntitySpawnReason reason) {
        E entity = entityType.create(level, reason);
        // Everything this mod creates is a detached model, never an entity that lives in a level.
        setAsDetachedModel(entity);
        return entity;
    }

    public static Entity create(CompoundTag nbt, Level level) {
        return create(nbt, level, EntitySpawnReason.LOAD);
    }

    public static Entity create(CompoundTag nbt, Level level, EntitySpawnReason reason) {
        ValueInput valueInput = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), nbt);
        return create(valueInput, level, reason);
    }

    public static Entity create(ValueInput valueInput, Level level, EntitySpawnReason reason) {
        Entity entity = EntityType.create(valueInput, level, new EntitySpawnRequest(reason, true)).orElse(null);
        // Everything this mod creates is a detached model, never an entity that lives in a level.
        setAsDetachedModel(entity);
        return entity;
    }

    /**
     * Marks the entity as a detached model: it never enters a level, so nothing ever updates its
     * level dependent state (ground contact, fluid interaction, ...). Such entities exist to be read
     * from (default properties, NBT) or rendered, never to be simulated.
     *
     * @see net.minecraft.world.level.BaseSpawner#SET_DISPLAY_ENTITY_ID
     */
    public static void setAsDetachedModel(Entity entity) {
        if (entity != null) { entity.setId(-1); }
    }

    /**
     * @see #setAsDetachedModel(Entity)
     */
    public static boolean isDetachedModel(Entity entity) {
        return entity != null && entity.getId() == -1;
    }

    public static <E extends Entity> EntityType<E> getEntityType(E entity) {
        return Misc.cast(entity.getType());
    }

    public static <E extends Entity> EntityType<E> getEntityType(String key) {
        Identifier id = IdentifierUtils.fromStringOrNull(key);
        return id == null ? null : getEntityType(id);
    }

    public static <E extends Entity> EntityType<E> getEntityType(ResourceKey<EntityType<?>> key) {
        return getEntityType(IdentifierUtils.getId(key));
    }

    public static <E extends Entity> EntityType<E> getEntityType(Identifier key) {
        return Misc.cast(BuiltInRegistries.ENTITY_TYPE.getOptional(key).orElse(null));
    }

    public static String getEntityTypeName(EntityType<?> entityType) {
        return entityType.getDescriptionId();
    }

    public static Component getEntityTypeNameText(EntityType<?> entityType) {
        return entityType.getDescription();
    }

    public static Identifier getEntityTypeId(Entity entity) {
        return getEntityTypeId(entity.getType());
    }

    public static Identifier getEntityTypeId(EntityType<?> entityType) {
        return EntityType.getKey(entityType);
    }

    public static String getEntityTypeIdName(Entity entity) {
        return getEntityTypeIdName(entity.getType());
    }

    public static String getEntityTypeIdName(EntityType<?> entityType) {
        return IdentifierUtils.toString(getEntityTypeId(entityType));
    }

    // ============================================================================ //
    //                             Entity Method Utils                              //
    // ============================================================================ //

    public static String getNameString(Entity entity) {
        return entity.getPlainTextName();
    }

    public static Component getNameText(Entity entity) {
        return entity.getName();
    }

    public static Level getLevel(Entity entity) {
        return entity.level();
    }

    public static int getId(Entity entity) {
        return entity.getId();
    }

    public static boolean isFakeEntity(Entity entity) {
        return entity.level().getEntity(entity.getId()) != entity;
    }

    public static void playSound(Entity entity, SoundEvent soundEvent) {
        entity.playSound(soundEvent);
    }

    public static void playSound(Entity entity, SoundEvent soundEvent, float volume, float pitch) {
        entity.playSound(soundEvent, volume, pitch);
    }

    public static SoundEvent getHurtSound(LivingEntity entity) {
        return ((LivingEntityIMixin) entity).biologydictionary$getHurtSound(
                entity.level().damageSources().generic());
    }

    public static SoundEvent getDeathSound(LivingEntity entity) {
        return ((LivingEntityIMixin) entity).biologydictionary$getDeathSound();
    }

    public static SoundEvent getAmbientSound(Mob entity) {
        return ((MobIMixin) entity).biologydictionary$getAmbientSound();
    }

    public static float getHealth(LivingEntity entity) {
        return entity.getHealth();
    }

    public static float getMaxHealth(LivingEntity entity) {
        return entity.getMaxHealth();
    }

    /**
     * Hurt a living entity with damage source on server side.
     */
    public static void hurt(LivingEntity entity, DamageSource damageSource, float amount) {
        if (entity.level() instanceof ServerLevel serverLevel) {
            entity.hurtServer(serverLevel, damageSource, amount);
        }
    }

    /**
     * Heal a living entity by given amount.
     */
    public static void heal(LivingEntity entity, float amount) {
        entity.heal(amount);
    }

    // ============================================================================ //
    //                               Entity NBT Utils                               //
    // ============================================================================ //

    /**
     * NBT uses {@code nbt.contains(key) == false} to represent null nbt, rather than
     * using {@code nbt[key] = null}.
     * Therefore, merging NBT cannot handle cases where the nbt is null.
     * So we have to remove the key from NBT to represent the null nbt.
     *
     * @deprecated Just use {@code nbt[key] = new CompoundTag()} to represent null.
     */
    @Deprecated
    public static final String NBT_TO_RM_KEY = ".biologydictionary-remove$";

    public static CompoundTag getNbt(Entity entity) {
        // A bug in 1.21.8: If leash the mob and then cancel the leash,
        // `this.writeLeashData(valueOutput, this.leashData);` will fail on client side.
        if (entity instanceof Mob mob) {
            Leashable.LeashData d = mob.getLeashData();
            if (d != null && d.leashHolder == null && d.delayedLeashInfo == null) {
                mob.setLeashData(null);
            }
        }

        TagValueOutput nbtOut = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(nbtOut);
        return nbtOut.buildResult();
    }

    public static void setNbt(Entity entity, CompoundTag nbt) {
        TagValueInput nbtIn = (TagValueInput) TagValueInput.create(
                ProblemReporter.DISCARDING, entity.registryAccess(), nbt);
        entity.load(nbtIn);
    }

    public static void mergeNbt(Entity entity, CompoundTag nbt) {
        CompoundTag oldVanillaNbt = getNbt(entity);
        CompoundTag newVanillaNbt = oldVanillaNbt.merge(nbt);
        // removeNullNbt(newVanillaNbt);
        setNbt(entity, newVanillaNbt);
    }

    @Deprecated
    public static void removeNullNbt(CompoundTag nbt) {
        ListTag list = (ListTag) NbtUtils.getOr(nbt, NBT_TO_RM_KEY, null);
        if (list != null) {
            NbtUtils.remove(nbt, NBT_TO_RM_KEY);
            for (Tag nbt2 : list) {
                String key = ((StringTag) nbt2).value();
                NbtUtils.remove(nbt, key);
            }
        }
    }

    @Deprecated
    public static void setNullNbt(CompoundTag nbt, String key) {
        ListTag list = (ListTag) NbtUtils.getOr(nbt, NBT_TO_RM_KEY, null);
        if (list == null) {
            list = new ListTag();
            NbtUtils.put(nbt, NBT_TO_RM_KEY, list);
        }
        list.add(StringTag.valueOf(key));
    }

    public static CompoundTag getNbtToDisplay(Entity entity) {
        CompoundTag nbt = EntityUtils.getNbt(entity);
        return adaptNbtToDisplay(entity, nbt);
    }

    public static CompoundTag adaptNbtToDisplay(Entity entity, CompoundTag nbt) {
        NbtUtils.remove(nbt, "AngryAt");
        NbtUtils.remove(nbt, "CustomName");
        NbtUtils.remove(nbt, "CustomNameVisible");
        NbtUtils.remove(nbt, "Dimension");
        NbtUtils.remove(nbt, "HurtTime");
        NbtUtils.remove(nbt, "Pos");
        NbtUtils.remove(nbt, "Rotation");

        if (entity instanceof LivingEntity) {
            NbtUtils.remove(nbt, "Brain");
            NbtUtils.remove(nbt, "SleepingX");
            NbtUtils.remove(nbt, "SleepingY");
            NbtUtils.remove(nbt, "SleepingZ");
        }

        if (entity instanceof Player) {
            NbtUtils.remove(nbt, "Inventory");
        } else if (entity instanceof Dolphin) {
            NbtUtils.remove(nbt, "GotFish");
        } else if (entity instanceof Camel) {
            NbtUtils.remove(nbt, "LastPoseTick");
        }

        return nbt;
    }

    public static <E extends Entity> void setupForDisplay(E entity) {
        // Display entities never enter a level, so nothing would ever ground them; without this,
        // animation packs play their airborne poses (e.g. the falling/limb-spread animation).
        entity.setOnGround(true);
    }

    // ============================================================================ //
    //                        Entity Data Getters & Setters                         //
    // ============================================================================ //

    public static boolean isEnemy(Entity entity) {
        return entity instanceof Enemy;
    }

    public static boolean isEnemy(Class<? extends Entity> entityClass) {
        return Enemy.class.isAssignableFrom(entityClass);
    }

    public static boolean isNeutral(Entity entity) {
        return entity instanceof NeutralMob;
    }

    public static boolean isNeutral(Class<? extends Entity> entityClass) {
        return NeutralMob.class.isAssignableFrom(entityClass);
    }

    /**
     * Only living entities can be friendly. Neutral mobs are also considered friendly in this mod.
     */
    public static boolean isFriendly(LivingEntity entity) {
        return !isEnemy(entity);
    }

    /**
     * Only living entities can be friendly. Neutral mobs are also considered friendly in this mod.
     */
    public static boolean isFriendly(Class<? extends LivingEntity> entityClass) {
        return !isEnemy(entityClass);
    }

    /**
     * Aquatic entities are the water animals plus the ageable water creatures, which are
     * not water animals in vanilla (turtles, axolotls and frogs, for instance).
     */
    public static boolean isAquatic(Class<? extends Entity> entityClass) {
        return WaterAnimal.class.isAssignableFrom(entityClass)
                || AgeableWaterCreature.class.isAssignableFrom(entityClass);
    }

    /**
     * The entities of the "flying" category of the entity list. Vanilla has no common
     * ancestor for them, so they are listed one by one.
     */
    public static boolean isFlying(Class<? extends Entity> entityClass) {
        return entityClass == Bat.class || entityClass == Allay.class || entityClass == Bee.class
                || entityClass == HappyGhast.class || entityClass == Parrot.class;
    }

    /**
     * Can be used in client side.
     */
    public static boolean isBaby(AgeableMob entity) {
        return entity.isBaby();
    }

    public static GoalSelector getGoalSelector(Mob entity) {
        return ((MobIMixin) entity).biologydictionary$getGoalSelector();
    }

    public static WrappedGoal getWrappedGoal(Mob entity, Class<? extends Goal> goalClass) {
        for (WrappedGoal wrappedGoal : getGoalSelector(entity).getAvailableGoals()) {
            if (wrappedGoal.getGoal().getClass() == goalClass) {
                return wrappedGoal;
            }
        }
        return null;
    }

    public static List<WrappedGoal> getWrappedGoals(Mob entity, Class<? extends Goal> goalClass) {
        List<WrappedGoal> res = new ArrayList<>();
        for (WrappedGoal wrappedGoal : getGoalSelector(entity).getAvailableGoals()) {
            if (wrappedGoal.getGoal().getClass() == goalClass) {
                res.add(wrappedGoal);
            }
        }
        return res;
    }

    public static <G extends Goal> G getGoal(Mob entity, Class<G> goalClass) {
        WrappedGoal wrappedGoal = getWrappedGoal(entity, goalClass);
        if (wrappedGoal == null) { return null; }
        return Misc.cast(wrappedGoal.getGoal());
    }

    public static <G extends Goal> List<G> getGoals(Mob entity, Class<G> goalClass) {
        List<G> res = new ArrayList<>();
        for (WrappedGoal wrappedGoal : getWrappedGoals(entity, goalClass)) {
            res.add(Misc.cast(wrappedGoal.getGoal()));
        }
        return res;
    }

    public static void setVariantAndMarkings(Horse entity, Variant variant, Markings markings) {
        ((HorseIMixin) entity).biologydictionary$invokeSetVariantAndMarkings(variant, markings);
    }
}
