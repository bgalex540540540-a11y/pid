package com.nightmarechess.registry;

import com.nightmarechess.NightmareChess;
import com.nightmarechess.block.ChessTrapBlock;
import com.nightmarechess.entity.RookEntity;
import com.nightmarechess.item.JumpscareScreamItem;
import com.nightmarechess.item.KnightBlinkItem;
import com.nightmarechess.item.RookItem;
import com.nightmarechess.item.SoundboardItem;
import com.nightmarechess.item.TrapBlockItem;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;

import java.util.List;
import java.util.function.Function;

public final class ModContent {
    // Sounds: a fixed 40 block range (match attenuation_distance in sounds.json).
    public static final SoundEvent THE_ROOK = sound("the_rook");
    public static final SoundEvent BLUNDER = sound("blunder");
    public static final SoundEvent CHECKMATE = sound("checkmate");
    public static final SoundEvent SCREAM = sound("scream");
    public static final SoundEvent TRAP_ALARM = sound("trap_alarm");

    public static final Block CHESS_TRAP_BLOCK = block("chess_trap_block");

    public static final EntityType<RookEntity> ROOK_ENTITY = rookEntity();

    public static final Item THE_ROOK_ITEM = item("the_rook_item", RookItem::new);
    public static final Item KNIGHT_BLINK = item("knight_blink", KnightBlinkItem::new);
    public static final Item SCREAM_ITEM = item("jumpscare_scream", JumpscareScreamItem::new);
    public static final Item SOUND_ROOK = item("soundboard_rook", s -> new SoundboardItem(THE_ROOK, s));
    public static final Item SOUND_BLUNDER = item("soundboard_blunder", s -> new SoundboardItem(BLUNDER, s));
    public static final Item SOUND_CHECKMATE = item("soundboard_checkmate", s -> new SoundboardItem(CHECKMATE, s));
    public static final Item TRAP_ITEM = item("chess_trap_block",
            s -> new TrapBlockItem(CHESS_TRAP_BLOCK, s.useBlockPrefixedTranslationKey()));

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, NightmareChess.id(name),
                SoundEvent.of(NightmareChess.id(name), 40.0f));
    }

    private static Block block(String name) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, NightmareChess.id(name));
        return Registry.register(Registries.BLOCK, key, new ChessTrapBlock(
                AbstractBlock.Settings.create().registryKey(key).strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE)));
    }

    private static EntityType<RookEntity> rookEntity() {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, NightmareChess.id("rook"));
        return Registry.register(Registries.ENTITY_TYPE, key,
                EntityType.Builder.<RookEntity>create(RookEntity::new, SpawnGroup.MISC)
                        .dimensions(0.9f, 1.4f).maxTrackingRange(8).trackingTickInterval(2).build(key));
    }

    private static Item item(String name, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, NightmareChess.id(name));
        Item.Settings settings = new Item.Settings().registryKey(key);
        return Registry.register(Registries.ITEM, key, factory.apply(settings));
    }

    /** Hotbar slots 1 to 7, in order. */
    public static List<Item> abilities() {
        return List.of(THE_ROOK_ITEM, KNIGHT_BLINK, SCREAM_ITEM, SOUND_ROOK, SOUND_BLUNDER, SOUND_CHECKMATE, TRAP_ITEM);
    }

    public static void init() {
        // Loading this class registers everything above.
    }
}
