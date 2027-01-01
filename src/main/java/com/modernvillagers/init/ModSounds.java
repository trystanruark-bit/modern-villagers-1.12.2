package com.modernvillagers.init;

import com.modernvillagers.ModernVillagersMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ModernVillagersMod.MODID)
public class ModSounds {

    private static final List<SoundEvent> ALL_SOUNDS = new ArrayList<>();

    public static final SoundEvent BLOCK_BELL_USE = create("block.bell.use");
    public static final SoundEvent BLOCK_BARREL_OPEN = create("block.barrel.open");
    public static final SoundEvent BLOCK_BARREL_CLOSE = create("block.barrel.close");
    public static final SoundEvent BLOCK_COMPOSTER_FILL = create("block.composter.fill");
    public static final SoundEvent BLOCK_COMPOSTER_FILL_SUCCESS = create("block.composter.fill_success");
    public static final SoundEvent BLOCK_COMPOSTER_READY = create("block.composter.ready");
    public static final SoundEvent BLOCK_COMPOSTER_EMPTY = create("block.composter.empty");
    public static final SoundEvent BLOCK_GRINDSTONE_USE = create("block.grindstone.use");
    public static final SoundEvent BLOCK_SMITHING_TABLE_USE = create("block.smithing_table.use");
    public static final SoundEvent BLOCK_SMOKER_SMOKE = create("block.smoker.smoke");
    public static final SoundEvent BLOCK_BLASTFURNACE_FIRE_CRACKLE = create("block.blastfurnace.fire_crackle");
    public static final SoundEvent ITEM_BOOK_PUT = create("item.book.put");
    public static final SoundEvent ITEM_BOOK_PAGE_TURN = create("item.book.page_turn");
    public static final SoundEvent UI_CARTOGRAPHY_TABLE_TAKE_RESULT = create("ui.cartography_table.take_result");
    public static final SoundEvent UI_LOOM_SELECT_PATTERN = create("ui.loom.select_pattern");
    public static final SoundEvent UI_LOOM_TAKE_RESULT = create("ui.loom.take_result");
    public static final SoundEvent UI_STONECUTTER_TAKE_RESULT = create("ui.stonecutter.take_result");

    public static final SoundEvent ENTITY_VILLAGER_WORK_ARMORER = create("entity.villager.work_armorer");
    public static final SoundEvent ENTITY_VILLAGER_WORK_BUTCHER = create("entity.villager.work_butcher");
    public static final SoundEvent ENTITY_VILLAGER_WORK_CARTOGRAPHER = create("entity.villager.work_cartographer");
    public static final SoundEvent ENTITY_VILLAGER_WORK_FARMER = create("entity.villager.work_farmer");
    public static final SoundEvent ENTITY_VILLAGER_WORK_FISHERMAN = create("entity.villager.work_fisherman");
    public static final SoundEvent ENTITY_VILLAGER_WORK_FLETCHER = create("entity.villager.work_fletcher");
    public static final SoundEvent ENTITY_VILLAGER_WORK_LIBRARIAN = create("entity.villager.work_librarian");
    public static final SoundEvent ENTITY_VILLAGER_WORK_MASON = create("entity.villager.work_mason");
    public static final SoundEvent ENTITY_VILLAGER_WORK_SHEPHERD = create("entity.villager.work_shepherd");
    public static final SoundEvent ENTITY_VILLAGER_WORK_TOOLSMITH = create("entity.villager.work_toolsmith");
    public static final SoundEvent ENTITY_VILLAGER_WORK_WEAPONSMITH = create("entity.villager.work_weaponsmith");

    private static SoundEvent create(String name) {
        ResourceLocation loc = new ResourceLocation(ModernVillagersMod.MODID, name);
        SoundEvent event = new SoundEvent(loc).setRegistryName(loc);
        ALL_SOUNDS.add(event);
        return event;
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        for (SoundEvent sound : ALL_SOUNDS) {
            event.getRegistry().register(sound);
        }
    }
}
