package com.modernvillagers.villager.event;

import com.modernvillagers.ModConfig;
import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.init.ModGuiHandler;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketSyncVillager;
import com.modernvillagers.villager.*;
import com.modernvillagers.villager.ai.*;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHarvestFarmland;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAIVillagerMate;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VillagerEventHandler {

    private static final ResourceLocation CAP_KEY = new ResourceLocation(ModernVillagersMod.MODID, "modern_villager");
    private static final String NBT_CURER_UUID = "mv_curer_uuid";

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityVillager) {
            event.addCapability(CAP_KEY, new ModernVillagerProvider());
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) event.getEntity();
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null) return;

        // Check if this villager belongs to another mod's custom profession
        if (ModConfig.preserveModdedProfessions && isExternalModdedProfession(villager)) {
            data.setModdedProfession(true);
            data.setInitialized(true);
            return;
        }

        if (!data.isInitialized()) {
            data.setInitialized(true);
            data.setBiomeType(VillagerBiomeType.fromBiome(villager.world.getBiome(villager.getPosition())));
            // 10% chance of Nitwit on fresh spawn (if adult), otherwise start unemployed until claiming a workstation
            if (!villager.isChild() && villager.getRNG().nextFloat() < 0.08F) {
                data.setProfession(VillagerProfessionType.NITWIT);
            } else {
                data.setProfession(VillagerProfessionType.NONE);
            }
        }

        // Check if a zombie villager was just cured at this exact position!
        checkAndApplyZombieCureBonus(villager, data);

        // Disable vanilla 1.12.2 food-pickup so our modern food-seeking & breeding AI tracks food points accurately
        villager.setCanPickUpLoot(false);

        // Replace vanilla 1.12.2 door-breeding & old farming AI with modern AI tasks
        installModernAI(villager);
    }

    private boolean isExternalModdedProfession(EntityVillager villager) {
        if (villager.getProfessionForge() == null || villager.getProfessionForge().getRegistryName() == null) {
            return false;
        }
        String domain = villager.getProfessionForge().getRegistryName().getNamespace();
        return !"minecraft".equals(domain);
    }

    private void installModernAI(EntityVillager villager) {
        List<EntityAIBase> toRemove = new ArrayList<>();
        boolean alreadyInstalled = false;
        for (EntityAITasks.EntityAITaskEntry entry : villager.tasks.taskEntries) {
            if (ModConfig.enableBedBreeding && entry.action instanceof EntityAIVillagerMate) {
                toRemove.add(entry.action);
            }
            if (entry.action instanceof EntityAIHarvestFarmland) {
                toRemove.add(entry.action);
            }
            if (entry.action instanceof EntityAIFindWorkstation) {
                alreadyInstalled = true;
            }
        }
        for (EntityAIBase ai : toRemove) {
            villager.tasks.removeTask(ai);
        }
        if (!alreadyInstalled) {
            villager.tasks.addTask(2, new EntityAIFindAndSleepInBed(villager));
            villager.tasks.addTask(3, new EntityAIModernBreed(villager));
            villager.tasks.addTask(4, new EntityAIRestockAtWorkstation(villager));
            villager.tasks.addTask(5, new EntityAIFindWorkstation(villager));
            villager.tasks.addTask(6, new EntityAIGatherAtBell(villager));
            villager.tasks.addTask(7, new EntityAIShareFoodAndFarm(villager));
        }
    }

    @SubscribeEvent
    public void onPlayerStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof EntityVillager) || !(event.getEntityPlayer() instanceof EntityPlayerMP)) return;
        EntityVillager villager = (EntityVillager) event.getTarget();
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null) {
            ModNetwork.INSTANCE.sendTo(new PacketSyncVillager(villager, data), (EntityPlayerMP) event.getEntityPlayer());
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        ItemStack held = player.getHeldItem(event.getHand());

        // Track who cures a weak Zombie Villager with a Golden Apple
        if (target instanceof EntityZombieVillager && !event.getWorld().isRemote) {
            EntityZombieVillager zv = (EntityZombieVillager) target;
            if (held.getItem() == Items.GOLDEN_APPLE && held.getMetadata() == 0 && zv.isPotionActive(MobEffects.WEAKNESS)) {
                zv.getEntityData().setString(NBT_CURER_UUID, player.getUniqueID().toString());
            }
            return;
        }

        if (!(target instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) target;
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession()) return;

        // Allow name tags & spawn eggs to work normally
        if (held.getItem() == Items.NAME_TAG || held.getItem() == Items.SPAWN_EGG) return;

        // Cancel vanilla 1.12.2 trading GUI
        event.setCanceled(true);

        if (!event.getWorld().isRemote) {
            if (villager.isChild() || data.isSleeping() || !data.getProfession().isWorkProfession() || data.getOffers().isEmpty()) {
                villager.world.playSound(null, villager.getPosition(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                return;
            }
            player.openGui(ModernVillagersMod.INSTANCE, ModGuiHandler.GUI_TRADING, event.getWorld(), villager.getEntityId(), 0, 0);
        }
    }

    private void checkAndApplyZombieCureBonus(EntityVillager villager, IModernVillager data) {
        List<EntityZombieVillager> nearbyZombies = villager.world.getEntitiesWithinAABB(
            EntityZombieVillager.class, villager.getEntityBoundingBox().grow(3.0)
        );
        for (EntityZombieVillager zv : nearbyZombies) {
            NBTTagCompound ed = zv.getEntityData();
            if (ed.hasKey(NBT_CURER_UUID)) {
                try {
                    UUID curer = UUID.fromString(ed.getString(NBT_CURER_UUID));
                    data.getGossipManager().addCureBonus(curer);
                    villager.world.setEntityState(villager, (byte) 14);
                    // Also spread minor positive gossip to nearby villagers within 16 blocks
                    List<EntityVillager> others = villager.world.getEntitiesWithinAABB(
                        EntityVillager.class, villager.getEntityBoundingBox().grow(16.0)
                    );
                    for (EntityVillager other : others) {
                        if (other == villager) continue;
                        IModernVillager od = other.getCapability(ModernVillagerProvider.CAPABILITY, null);
                        if (od != null) {
                            od.getGossipManager().addTradeBonus(curer);
                        }
                    }
                    ed.removeTag(NBT_CURER_UUID);
                    break;
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    @SubscribeEvent
    public void onVillagerHurt(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) event.getEntityLiving();
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession()) return;

        // Wake up if sleeping
        if (data.isSleeping()) {
            data.setSleeping(false);
            ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
        }

        // Negative gossip if hurt by a player
        Entity attacker = event.getSource().getTrueSource();
        if (attacker instanceof EntityPlayer) {
            data.getGossipManager().addMinorNegative(attacker.getUniqueID(), 25);
        }
    }

    @SubscribeEvent
    public void onVillagerDeath(LivingDeathEvent event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityVillager)) return;
        Entity attacker = event.getSource().getTrueSource();
        if (!(attacker instanceof EntityPlayer)) return;

        EntityVillager victim = (EntityVillager) event.getEntityLiving();
        List<EntityVillager> witnesses = victim.world.getEntitiesWithinAABB(
            EntityVillager.class, victim.getEntityBoundingBox().grow(16.0)
        );
        for (EntityVillager w : witnesses) {
            if (w == victim) continue;
            IModernVillager wd = w.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (wd != null && !wd.isModdedProfession()) {
                wd.getGossipManager().addMajorNegative(attacker.getUniqueID(), 100);
            }
        }
    }

    @SubscribeEvent
    public void onVillagerTick(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) event.getEntityLiving();
        // Daily gossip decay at dawn (timeOfDay == 0)
        if (villager.world.getWorldTime() % 24000L == 0L) {
            IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (data != null && !data.isModdedProfession()) {
                data.getGossipManager().decay();
            }
        }
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        BlockPos pos = event.getPos();
        Block block = event.getPlacedBlock().getBlock();

        // 1. Instant workstation detection + green sparkles
        VillagerProfessionType prof = VillagerProfessionType.fromWorkstation(block);
        if (prof != null && prof.isWorkProfession()) {
            List<EntityVillager> nearby = world.getEntitiesWithinAABB(
                EntityVillager.class, new AxisAlignedBB(pos).grow(ModConfig.poiSearchRadius)
            );
            EntityVillager best = null;
            double bestDist = Double.MAX_VALUE;
            for (EntityVillager v : nearby) {
                if (v.isChild() || !v.isEntityAlive()) continue;
                IModernVillager d = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d == null || d.isModdedProfession() || d.isSleeping()) continue;
                if (d.getProfession() == VillagerProfessionType.NITWIT) continue;
                boolean canClaim = (d.getProfession() == VillagerProfessionType.NONE && d.getWorkstationPos() == null)
                    || (d.areTradesLocked() && d.getProfession() == prof && d.getWorkstationPos() == null);
                if (canClaim) {
                    double dist = v.getDistanceSqToCenter(pos);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = v;
                    }
                }
            }
            if (best != null) {
                IModernVillager d = best.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d != null) {
                    d.setWorkstationPos(pos);
                    if (!d.areTradesLocked()) {
                        d.setProfession(prof);
                        d.getOffers().clear();
                        d.generateOffersForLevel(VillagerLevel.NOVICE, best.getRNG());
                    }
                    world.playSound(null, pos, prof.getWorkSound(), SoundCategory.NEUTRAL, 0.8F, 1.0F);
                    POIHelper.spawnParticlesAtBlock(world, pos, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    POIHelper.spawnParticlesAtEntity(best, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(best, d), best);
                }
            }
            return;
        }

        // 2. Instant bed detection + green sparkles
        if (block instanceof BlockBed) {
            BlockPos headPos = POIHelper.resolveBedHead(world, pos);
            if (headPos == null) return;
            List<EntityVillager> nearby = world.getEntitiesWithinAABB(
                EntityVillager.class, new AxisAlignedBB(headPos).grow(ModConfig.poiSearchRadius)
            );
            EntityVillager best = null;
            double bestDist = Double.MAX_VALUE;
            for (EntityVillager v : nearby) {
                if (!v.isEntityAlive()) continue;
                IModernVillager d = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d == null || d.isModdedProfession() || d.getBedPos() != null) continue;
                double dist = v.getDistanceSqToCenter(headPos);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = v;
                }
            }
            if (best != null) {
                IModernVillager d = best.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d != null) {
                    d.setBedPos(headPos);
                    POIHelper.spawnParticlesAtBlock(world, headPos, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    POIHelper.spawnParticlesAtEntity(best, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(best, d), best);
                }
            }
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        BlockPos pos = event.getPos();
        Block block = event.getState().getBlock();

        // 1. Instant workstation break -> angry particles + profession reset if unlocked
        VillagerProfessionType prof = VillagerProfessionType.fromWorkstation(block);
        if (prof != null && prof.isWorkProfession()) {
            List<EntityVillager> nearby = world.getEntitiesWithinAABB(
                EntityVillager.class, new AxisAlignedBB(pos).grow(ModConfig.poiSearchRadius + 16)
            );
            for (EntityVillager v : nearby) {
                IModernVillager d = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d != null && pos.equals(d.getWorkstationPos())) {
                    d.setWorkstationPos(null);
                    POIHelper.spawnParticlesAtEntity(v, EnumParticleTypes.VILLAGER_ANGRY, 6);
                    if (!d.areTradesLocked()) {
                        d.resetProfessionAndTrades();
                        ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(v, d), v);
                    }
                    break;
                }
            }
            return;
        }

        // 2. Instant bed break -> angry particles + wake up
        if (block instanceof BlockBed) {
            BlockPos headPos = POIHelper.resolveBedHead(world, pos);
            BlockPos target = headPos != null ? headPos : pos;
            List<EntityVillager> nearby = world.getEntitiesWithinAABB(
                EntityVillager.class, new AxisAlignedBB(target).grow(ModConfig.poiSearchRadius + 16)
            );
            for (EntityVillager v : nearby) {
                IModernVillager d = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (d != null && (target.equals(d.getBedPos()) || pos.equals(d.getBedPos()))) {
                    d.setBedPos(null);
                    d.setSleeping(false);
                    POIHelper.spawnParticlesAtEntity(v, EnumParticleTypes.VILLAGER_ANGRY, 6);
                    ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(v, d), v);
                    break;
                }
            }
        }
    }
}
