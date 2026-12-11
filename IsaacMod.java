package com.isaacmod;

import com.isaacmod.entity.IsaacBombEntity;
import com.isaacmod.entity.IsaacEntity;
import com.isaacmod.entity.TearEntity;
import com.isaacmod.item.ArtifactItem;
import com.isaacmod.item.BibleItem;
import com.isaacmod.item.BrimstoneItem;
import com.isaacmod.item.D6Item;
import com.isaacmod.item.IsaacBombItem;
import com.isaacmod.item.MomsKnifeItem;
import com.isaacmod.item.RedHeartItem;
import com.isaacmod.item.TearItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IsaacMod implements ModInitializer {
    public static final String MOD_ID = "isaacmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<EntityType<?>> ISAAC_ENTITY_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "isaac"));
    public static final RegistryKey<EntityType<?>> TEAR_ENTITY_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "tear"));
    public static final RegistryKey<EntityType<?>> BOMB_ENTITY_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, "isaac_bomb"));

    public static final EntityType<IsaacEntity> ISAAC_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            ISAAC_ENTITY_KEY,
            EntityType.Builder.create(IsaacEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.65f, 1.38f)
                    .eyeHeight(1.05f)
                    .maxTrackingRange(8)
                    .build(ISAAC_ENTITY_KEY)
    );

    public static final EntityType<TearEntity> TEAR_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            TEAR_ENTITY_KEY,
            EntityType.Builder.<TearEntity>create(TearEntity::new, SpawnGroup.MISC)
                    .dimensions(0.28f, 0.28f)
                    .maxTrackingRange(4)
                    .trackingTickInterval(10)
                    .build(TEAR_ENTITY_KEY)
    );

    public static final EntityType<IsaacBombEntity> BOMB_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            BOMB_ENTITY_KEY,
            EntityType.Builder.<IsaacBombEntity>create(IsaacBombEntity::new, SpawnGroup.MISC)
                    .dimensions(0.35f, 0.35f)
                    .maxTrackingRange(4)
                    .trackingTickInterval(10)
                    .build(BOMB_ENTITY_KEY)
    );

    private static RegistryKey<Item> itemKey(String name) {
        return RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name));
    }

    public static final RegistryKey<Item> ISAAC_SPAWN_EGG_KEY = itemKey("isaac_spawn_egg");
    public static final RegistryKey<Item> BIBLE_KEY = itemKey("bible");
    public static final RegistryKey<Item> BRIMSTONE_KEY = itemKey("brimstone");
    public static final RegistryKey<Item> SACRED_HEART_KEY = itemKey("sacred_heart");
    public static final RegistryKey<Item> SPOON_BENDER_KEY = itemKey("spoon_bender");
    public static final RegistryKey<Item> POLYPHEMUS_KEY = itemKey("polyphemus");
    public static final RegistryKey<Item> SAD_ONION_KEY = itemKey("sad_onion");
    public static final RegistryKey<Item> CRICKETS_HEAD_KEY = itemKey("crickets_head");
    public static final RegistryKey<Item> SCORPIO_KEY = itemKey("scorpio");
    public static final RegistryKey<Item> HOLY_MANTLE_KEY = itemKey("holy_mantle");
    public static final RegistryKey<Item> GROWTH_HORMONES_KEY = itemKey("growth_hormones");
    public static final RegistryKey<Item> MOMS_KNIFE_KEY = itemKey("moms_knife");
    public static final RegistryKey<Item> D6_KEY = itemKey("d6");
    public static final RegistryKey<Item> TEAR_KEY = itemKey("tear");
    public static final RegistryKey<Item> RED_HEART_KEY = itemKey("red_heart");
    public static final RegistryKey<Item> SOUL_HEART_KEY = itemKey("soul_heart");
    public static final RegistryKey<Item> GOLDEN_HEART_KEY = itemKey("golden_heart");
    public static final RegistryKey<Item> ISAAC_BOMB_KEY = itemKey("isaac_bomb");

    public static final Item ISAAC_SPAWN_EGG = Registry.register(
            Registries.ITEM, ISAAC_SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Settings().registryKey(ISAAC_SPAWN_EGG_KEY).spawnEgg(ISAAC_ENTITY))
    );

    public static final Item BIBLE_ITEM = Registry.register(
            Registries.ITEM, BIBLE_KEY,
            new BibleItem(new Item.Settings().registryKey(BIBLE_KEY).maxCount(1).rarity(Rarity.UNCOMMON))
    );

    public static final Item BRIMSTONE_ITEM = Registry.register(
            Registries.ITEM, BRIMSTONE_KEY,
            new BrimstoneItem(new Item.Settings().registryKey(BRIMSTONE_KEY).maxCount(1).rarity(Rarity.EPIC))
    );

    public static final Item SACRED_HEART_ITEM = Registry.register(
            Registries.ITEM, SACRED_HEART_KEY,
            new ArtifactItem(new Item.Settings().registryKey(SACRED_HEART_KEY).maxCount(1).rarity(Rarity.EPIC),
                    StatusEffects.STRENGTH, 300, 1, true)
    );

    public static final Item SPOON_BENDER_ITEM = Registry.register(
            Registries.ITEM, SPOON_BENDER_KEY,
            new ArtifactItem(new Item.Settings().registryKey(SPOON_BENDER_KEY).maxCount(1).rarity(Rarity.RARE),
                    StatusEffects.NIGHT_VISION, 400, 0, false)
    );

    public static final Item POLYPHEMUS_ITEM = Registry.register(
            Registries.ITEM, POLYPHEMUS_KEY,
            new ArtifactItem(new Item.Settings().registryKey(POLYPHEMUS_KEY).maxCount(1).rarity(Rarity.RARE),
                    StatusEffects.STRENGTH, 240, 1, false)
    );

    public static final Item SAD_ONION_ITEM = Registry.register(
            Registries.ITEM, SAD_ONION_KEY,
            new ArtifactItem(new Item.Settings().registryKey(SAD_ONION_KEY).maxCount(1).rarity(Rarity.UNCOMMON),
                    StatusEffects.HASTE, 300, 1, false)
    );

    public static final Item CRICKETS_HEAD_ITEM = Registry.register(
            Registries.ITEM, CRICKETS_HEAD_KEY,
            new ArtifactItem(new Item.Settings().registryKey(CRICKETS_HEAD_KEY).maxCount(1).rarity(Rarity.RARE),
                    StatusEffects.STRENGTH, 240, 0, false)
    );

    public static final Item SCORPIO_ITEM = Registry.register(
            Registries.ITEM, SCORPIO_KEY,
            new ArtifactItem(new Item.Settings().registryKey(SCORPIO_KEY).maxCount(1).rarity(Rarity.UNCOMMON),
                    StatusEffects.SPEED, 240, 0, false)
    );

    public static final Item HOLY_MANTLE_ITEM = Registry.register(
            Registries.ITEM, HOLY_MANTLE_KEY,
            new ArtifactItem(new Item.Settings().registryKey(HOLY_MANTLE_KEY).maxCount(1).rarity(Rarity.RARE),
                    StatusEffects.RESISTANCE, 300, 1, false)
    );

    public static final Item GROWTH_HORMONES_ITEM = Registry.register(
            Registries.ITEM, GROWTH_HORMONES_KEY,
            new ArtifactItem(new Item.Settings().registryKey(GROWTH_HORMONES_KEY).maxCount(1).rarity(Rarity.UNCOMMON),
                    StatusEffects.SPEED, 300, 1, false)
    );

    public static final Item MOMS_KNIFE_ITEM = Registry.register(
            Registries.ITEM, MOMS_KNIFE_KEY,
            new MomsKnifeItem(ToolMaterial.DIAMOND, 5.0f, -1.8f,
                    new Item.Settings().registryKey(MOMS_KNIFE_KEY).rarity(Rarity.RARE))
    );

    public static final Item D6_ITEM = Registry.register(
            Registries.ITEM, D6_KEY,
            new D6Item(new Item.Settings().registryKey(D6_KEY).maxCount(1).maxDamage(64).rarity(Rarity.RARE))
    );

    public static final Item TEAR_ITEM = Registry.register(
            Registries.ITEM, TEAR_KEY,
            new TearItem(new Item.Settings().registryKey(TEAR_KEY).maxCount(64))
    );

    public static final Item RED_HEART_ITEM = Registry.register(
            Registries.ITEM, RED_HEART_KEY,
            new RedHeartItem(new Item.Settings().registryKey(RED_HEART_KEY).maxCount(16), 4.0f, false, false)
    );

    public static final Item SOUL_HEART_ITEM = Registry.register(
            Registries.ITEM, SOUL_HEART_KEY,
            new RedHeartItem(new Item.Settings().registryKey(SOUL_HEART_KEY).maxCount(16), 0.0f, true, false)
    );

    public static final Item GOLDEN_HEART_ITEM = Registry.register(
            Registries.ITEM, GOLDEN_HEART_KEY,
            new RedHeartItem(new Item.Settings().registryKey(GOLDEN_HEART_KEY).maxCount(16).rarity(Rarity.UNCOMMON), 4.0f, true, true)
    );

    public static final Item ISAAC_BOMB_ITEM = Registry.register(
            Registries.ITEM, ISAAC_BOMB_KEY,
            new IsaacBombItem(new Item.Settings().registryKey(ISAAC_BOMB_KEY).maxCount(16))
    );

    public static final RegistryKey<ItemGroup> ISAAC_TAB_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "isaac_tab"));

    public static final ItemGroup ISAAC_TAB = Registry.register(
            Registries.ITEM_GROUP,
            ISAAC_TAB_KEY,
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(BRIMSTONE_ITEM))
                    .displayName(Text.translatable("itemGroup.isaacmod.isaac_tab"))
                    .entries((context, entries) -> {
                        entries.add(ISAAC_SPAWN_EGG);
                        entries.add(BIBLE_ITEM);
                        entries.add(BRIMSTONE_ITEM);
                        entries.add(SACRED_HEART_ITEM);
                        entries.add(SPOON_BENDER_ITEM);
                        entries.add(POLYPHEMUS_ITEM);
                        entries.add(SAD_ONION_ITEM);
                        entries.add(CRICKETS_HEAD_ITEM);
                        entries.add(SCORPIO_ITEM);
                        entries.add(HOLY_MANTLE_ITEM);
                        entries.add(GROWTH_HORMONES_ITEM);
                        entries.add(MOMS_KNIFE_ITEM);
                        entries.add(D6_ITEM);
                        entries.add(TEAR_ITEM);
                        entries.add(RED_HEART_ITEM);
                        entries.add(SOUL_HEART_ITEM);
                        entries.add(GOLDEN_HEART_ITEM);
                        entries.add(ISAAC_BOMB_ITEM);
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(ISAAC_ENTITY, IsaacEntity.createIsaacAttributes());

        SpawnRestriction.register(
                ISAAC_ENTITY,
                SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                PathAwareEntity::canMobSpawn
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.DARK_FOREST, BiomeKeys.DRIPSTONE_CAVES),
                SpawnGroup.CREATURE,
                ISAAC_ENTITY,
                6,
                1,
                2
        );

        LOGGER.info("Isaac Mod 2.0.0 initialized for Minecraft 1.21.11!");
    }
}
