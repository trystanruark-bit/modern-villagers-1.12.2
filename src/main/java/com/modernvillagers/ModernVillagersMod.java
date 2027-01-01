package com.modernvillagers;

import com.modernvillagers.init.ModGuiHandler;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.proxy.CommonProxy;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerCapability;
import com.modernvillagers.villager.ModernVillagerStorage;
import com.modernvillagers.villager.TradeTableRegistry;
import com.modernvillagers.villager.event.VillagerEventHandler;
import com.modernvillagers.world.VillageRetrofitHandler;
import com.modernvillagers.world.village.ModernVillageGenerator;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = ModernVillagersMod.MODID,
    name = ModernVillagersMod.NAME,
    version = ModernVillagersMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class ModernVillagersMod {

    public static final String MODID = "modernvillagers";
    public static final String NAME = "Modern Villagers";
    public static final String VERSION = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static ModernVillagersMod INSTANCE;

    @SidedProxy(
        clientSide = "com.modernvillagers.proxy.ClientProxy",
        serverSide = "com.modernvillagers.proxy.CommonProxy"
    )
    public static CommonProxy PROXY;

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(com.modernvillagers.init.ModBlocks.LECTERN);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CapabilityManager.INSTANCE.register(
            IModernVillager.class,
            new ModernVillagerStorage(),
            ModernVillagerCapability::new
        );
        ModNetwork.init();
        PROXY.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(INSTANCE, new ModGuiHandler());
        TradeTableRegistry.init();
        MinecraftForge.EVENT_BUS.register(new VillagerEventHandler());
        MinecraftForge.EVENT_BUS.register(new VillageRetrofitHandler());
        ModernVillageGenerator villageGen = new ModernVillageGenerator();
        MinecraftForge.TERRAIN_GEN_BUS.register(villageGen);
        GameRegistry.registerWorldGenerator(villageGen, 10);
        PROXY.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ModConfig.parseExtraWorkstations();
        PROXY.postInit(event);
    }
}
