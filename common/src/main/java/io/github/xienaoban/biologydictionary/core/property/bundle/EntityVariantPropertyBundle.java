package io.github.xienaoban.biologydictionary.core.property.bundle;

import io.github.xienaoban.biologydictionary.core.property.builtin.AbstractProperty;
import io.github.xienaoban.biologydictionary.mixin.entity.AxolotlIMixin;
import io.github.xienaoban.biologydictionary.mixin.entity.FoxIMixin;
import io.github.xienaoban.biologydictionary.mixin.entity.MushroomCowIMixin;
import io.github.xienaoban.biologydictionary.platform.util.EntityUtils;
import io.github.xienaoban.biologydictionary.platform.util.IdentifierUtils;
import io.github.xienaoban.biologydictionary.platform.util.Misc;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.IntStream;

public final class EntityVariantPropertyBundle {
    private static final Bundle<VariantHandler<?, ?>> BUNDLE = new Bundle<>();
    private static final String NBT_KEY = "V_OR_T"; // Variant or Type

    public static void init() {
        register(STANDARD_PATTERN);

        register(EntityType.VILLAGER, new VillagerTypeHandler());
        register(EntityType.HORSE, new HorseVariantHandler(), new HorseMarkingsHandler());
        register(EntityType.PANDA, new PandaMainGeneHandler(), new PandaHiddenGeneHandler());
    }

    public static void register(Function<Entity, VariantHandler<?, ?>> pattern) {
        BUNDLE.register(pattern);
    }

    public static void register(EntityType<?> entityType, VariantHandler<?, ?>... variantHandlers) {
        BUNDLE.register(entityType, variantHandlers);
    }

    public static <E extends Entity, V> List<VariantHandler<E, V>> getHandlers(E entity) {
        return Misc.cast(BUNDLE.getHandlers(entity));
    }

    public interface VariantHandler<E extends Entity, V> {
        /**
         * Only the first variant handler in the list checks it.
         */
        default boolean isStandard() { return true; }

        List<V> getVariants();
        V getVariant(E entity);
        void setVariant(E entity, V variant);
        CompoundTag variantToNbt(V variant);
        V nbtToVariant(Tag nbt);
        String getVariantName(V variant);
    }

    public interface PropertyVariantHandler<E extends Entity, V> extends VariantHandler<E, V> {
        AbstractProperty<? super E, V> createProperty();

        @Override
        default V getVariant(E entity) {
            return createProperty().withEntity(entity).getVal();
        }

        @Override
        default void setVariant(E entity, V variant) {
            createProperty().withVal(variant).setTo(entity);
        }

        @Override
        default CompoundTag variantToNbt(V variant) {
            return createProperty().withVal(variant).toTag();
        }

        @Override
        default V nbtToVariant(Tag nbt) {
            return createProperty().withTag((CompoundTag) nbt).getVal();
        }
    }

    // 1.19.2 keeps these variants as bare ints, so the names live here instead of a registry.
    private static final String[] RABBIT_VARIANT_NAMES = {"brown", "white", "black", "white_splotched", "gold", "salt", "evil"};
    private static final String[] PARROT_VARIANT_NAMES = {"red_blue", "blue", "green", "yellow_blue", "gray"};
    private static final String[] LLAMA_VARIANT_NAMES = {"creamy", "white", "brown", "gray"};

    /**
     * 1.19.2 has no {@code VariantHolder}, so every entity type exposes its variant through
     * its own getter / setter pair. Only the types whose variants have a translated name are
     * listed here; the vanilla types without names of their own (boats, shulkers, paintings,
     * tropical fish) are left out, since they could only ever render a raw translation key.
     * The setters of Fox, MushroomCow and Axolotl are private, so they are reached through the
     * {@code XxxIMixin} invoker interfaces.
     */
    static final Function<Entity, VariantHandler<?, ?>> STANDARD_PATTERN = entity -> {
        if (entity instanceof Cat) {
            return registryVariantHandler(Registry.CAT_VARIANT, Cat::getCatVariant, Cat::setCatVariant);
        }
        if (entity instanceof Fox) {
            return enumVariantHandler(Fox.Type.class, Fox::getFoxType,
                    (fox, type) -> ((FoxIMixin) fox).biologydictionary$setFoxType(type), Fox.Type::getName);
        }
        if (entity instanceof MushroomCow) {
            return enumVariantHandler(MushroomCow.MushroomType.class, MushroomCow::getMushroomType,
                    (cow, type) -> ((MushroomCowIMixin) cow).biologydictionary$setMushroomType(type),
                    type -> type.name().toLowerCase());
        }
        if (entity instanceof Axolotl) {
            return enumVariantHandler(Axolotl.Variant.class, Axolotl::getVariant,
                    (axolotl, variant) -> ((AxolotlIMixin) axolotl).biologydictionary$setVariant(variant),
                    Axolotl.Variant::getName);
        }
        if (entity instanceof Rabbit) {
            return intVariantHandler(RABBIT_VARIANT_NAMES, Rabbit::getRabbitType, Rabbit::setRabbitType);
        }
        if (entity instanceof Parrot) {
            return intVariantHandler(PARROT_VARIANT_NAMES, Parrot::getVariant, Parrot::setVariant);
        }
        if (entity instanceof Llama) {
            return intVariantHandler(LLAMA_VARIANT_NAMES, Llama::getVariant, Llama::setVariant);
        }
        return null;
    };

    private static <E extends Entity, V> VariantHandler<E, V> registryVariantHandler(
            Registry<V> registry, Function<E, V> getter, BiConsumer<E, V> setter) {
        List<V> variants = registry.registryKeySet().stream()
                .map(registry::get)
                .filter(Objects::nonNull)
                .toList();
        return new SimpleVariantHandler<>(
                variants, getter, setter,
                variant -> IdentifierUtils.toString(Objects.requireNonNull(registry.getKey(variant))),
                name -> Objects.requireNonNull(registry.get(IdentifierUtils.fromString(name))),
                variant -> Objects.requireNonNull(registry.getKey(variant)).getPath());
    }

    private static <E extends Entity, V extends Enum<V>> VariantHandler<E, V> enumVariantHandler(
            Class<V> clazz, Function<E, V> getter, BiConsumer<E, V> setter, Function<V, String> name) {
        return new SimpleVariantHandler<>(
                Arrays.asList(clazz.getEnumConstants()), getter, setter,
                Enum::name,
                nbtName -> Enum.valueOf(clazz, nbtName),
                name);
    }

    private static <E extends Entity> VariantHandler<E, Integer> intVariantHandler(
            String[] names, Function<E, Integer> getter, BiConsumer<E, Integer> setter) {
        return new SimpleVariantHandler<>(
                IntStream.range(0, names.length).boxed().toList(), getter, setter,
                variant -> Integer.toString(variant),
                Integer::valueOf,
                variant -> names[variant]);
    }

    /**
     * Variant handler for the plain getter / setter shapes that 1.19.2 exposes.
     */
    public record SimpleVariantHandler<E extends Entity, V>(
            List<V> variants,
            Function<E, V> getter,
            BiConsumer<E, V> setter,
            Function<V, String> variantToNbtValue,
            Function<String, V> nbtValueToVariant,
            Function<V, String> variantName
    ) implements VariantHandler<E, V> {

        @Override
        public List<V> getVariants() {
            return variants;
        }

        @Override
        public V getVariant(E entity) {
            return getter.apply(entity);
        }

        @Override
        public void setVariant(E entity, V variant) {
            setter.accept(entity, variant);
        }

        @Override
        public CompoundTag variantToNbt(V variant) {
            CompoundTag res = new CompoundTag();
            res.putString(NBT_KEY, variantToNbtValue.apply(variant));
            return res;
        }

        @Override
        public V nbtToVariant(Tag nbt) {
            return nbtValueToVariant.apply(((CompoundTag) nbt).getString(NBT_KEY));
        }

        @Override
        public String getVariantName(V variant) {
            return variantName.apply(variant);
        }
    }

    public static final class VillagerTypeHandler implements VariantHandler<Villager, ResourceKey<VillagerType>> {

        @Override
        public boolean isStandard() { return false; }

        @Override
        public List<ResourceKey<VillagerType>> getVariants() {
            return Registry.VILLAGER_TYPE.registryKeySet().stream().toList();
        }

        @Override
        public ResourceKey<VillagerType> getVariant(Villager entity) {
            VillagerType vt = entity.getVillagerData().getType();
            return Registry.VILLAGER_TYPE.getResourceKey(vt).orElseThrow();
        }

        @Override
        public void setVariant(Villager entity, ResourceKey<VillagerType> variant) {
            entity.setVillagerData(entity.getVillagerData()
                    .setType(Objects.requireNonNull(Registry.VILLAGER_TYPE.get(variant))));
        }

        @Override
        public CompoundTag variantToNbt(ResourceKey<VillagerType> variant) {
            CompoundTag res = new CompoundTag();
            res.putString(NBT_KEY, IdentifierUtils.toString(variant.location()));
            return res;
        }

        @Override
        public ResourceKey<VillagerType> nbtToVariant(Tag nbt) {
            ResourceLocation location = IdentifierUtils.fromString(((CompoundTag) nbt).getString(NBT_KEY));
            return ResourceKey.create(Registry.VILLAGER_TYPE_REGISTRY, location);
        }

        @Override
        public String getVariantName(ResourceKey<VillagerType> variant) {
            ResourceLocation id = IdentifierUtils.getId(variant);
            return id.getPath().toLowerCase();
        }
    }

    public static final class HorseVariantHandler implements VariantHandler<Horse, net.minecraft.world.entity.animal.horse.Variant> {

        @Override
        public List<net.minecraft.world.entity.animal.horse.Variant> getVariants() {
            return Arrays.asList(net.minecraft.world.entity.animal.horse.Variant.values());
        }

        @Override
        public net.minecraft.world.entity.animal.horse.Variant getVariant(Horse entity) {
            return entity.getVariant();
        }

        @Override
        public void setVariant(Horse entity, net.minecraft.world.entity.animal.horse.Variant variant) {
            EntityUtils.setVariantAndMarkings(entity, variant, entity.getMarkings());
        }

        @Override
        public CompoundTag variantToNbt(net.minecraft.world.entity.animal.horse.Variant variant) {
            CompoundTag res = new CompoundTag();
            res.putString(NBT_KEY, variant.name());
            return res;
        }

        @Override
        public net.minecraft.world.entity.animal.horse.Variant nbtToVariant(Tag nbt) {
            return net.minecraft.world.entity.animal.horse.Variant.valueOf(((CompoundTag) nbt).getString(NBT_KEY));
        }

        @Override
        public String getVariantName(net.minecraft.world.entity.animal.horse.Variant variant) {
            return variant.name().toLowerCase();
        }
    }

    public static final class HorseMarkingsHandler implements VariantHandler<Horse, net.minecraft.world.entity.animal.horse.Markings> {

        @Override
        public List<net.minecraft.world.entity.animal.horse.Markings> getVariants() {
            return Arrays.asList(net.minecraft.world.entity.animal.horse.Markings.values());
        }

        @Override
        public net.minecraft.world.entity.animal.horse.Markings getVariant(Horse entity) {
            return entity.getMarkings();
        }

        @Override
        public void setVariant(Horse entity, net.minecraft.world.entity.animal.horse.Markings variant) {
            EntityUtils.setVariantAndMarkings(entity, entity.getVariant(), variant);
        }

        @Override
        public CompoundTag variantToNbt(net.minecraft.world.entity.animal.horse.Markings variant) {
            CompoundTag res = new CompoundTag();
            res.putString(NBT_KEY, variant.name());
            return res;
        }

        @Override
        public net.minecraft.world.entity.animal.horse.Markings nbtToVariant(Tag nbt) {
            return net.minecraft.world.entity.animal.horse.Markings.valueOf(((CompoundTag) nbt).getString(NBT_KEY));
        }

        @Override
        public String getVariantName(net.minecraft.world.entity.animal.horse.Markings variant) {
            return "markings." + variant.name().toLowerCase();
        }
    }

    public static sealed class PandaMainGeneHandler
            implements VariantHandler<Panda, Panda.Gene> permits PandaHiddenGeneHandler {
        @Override
        public boolean isStandard() { return false; }

        @Override
        public List<Panda.Gene> getVariants() {
            return Arrays.asList(Panda.Gene.values());
        }

        @Override
        public Panda.Gene getVariant(Panda entity) {
            return entity.getMainGene();
        }

        @Override
        public void setVariant(Panda entity, Panda.Gene variant) {
            entity.setMainGene(variant);
        }

        @Override
        public CompoundTag variantToNbt(Panda.Gene variant) {
            CompoundTag res = new CompoundTag();
            res.putString(NBT_KEY, variant.name());
            return res;
        }

        @Override
        public Panda.Gene nbtToVariant(Tag nbt) {
            return Enum.valueOf(Panda.Gene.class, ((CompoundTag) nbt).getString(NBT_KEY));
        }

        @Override
        public String getVariantName(Panda.Gene variant) {
            return variant.name().toLowerCase();
        }
    }

    public static final class PandaHiddenGeneHandler extends PandaMainGeneHandler {

        @Override
        public Panda.Gene getVariant(Panda entity) {
            return entity.getHiddenGene();
        }

        @Override
        public void setVariant(Panda entity, Panda.Gene variant) {
            entity.setHiddenGene(variant);
        }
    }
}
