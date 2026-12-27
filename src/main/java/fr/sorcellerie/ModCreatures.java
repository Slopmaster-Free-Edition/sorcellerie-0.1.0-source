package fr.sorcellerie;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreatures {
    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Sorcellerie.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Mandrake>> MANDRAKE = ENTITIES.registerEntityType(
            "mandrake", Mandrake::new, MobCategory.MONSTER, builder -> builder.sized(0.5F, 0.6F));

    static void init(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        modEventBus.addListener(ModCreatures::attributes);
        NeoForge.EVENT_BUS.addListener(ModCreatures::onBlockDrops);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MANDRAKE.get(), Silverfish.createAttributes().build());
    }

    private static void onBlockDrops(BlockDropsEvent event) {
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(event.getBreaker() instanceof Player)) {
            return;
        }
        // Mature mandrake harvested during the day.
        if (event.getState().is(Sorcellerie.MANDRAKE_CROP.get())
                && Sorcellerie.MANDRAKE_CROP.get().isMaxAge(event.getState()) && level.isBrightOutside()) {
            release(level, pos, MANDRAKE.get());
            level.playSound(null, pos, BuiltInRegistries.SOUND_EVENT.getValue(
                    Identifier.withDefaultNamespace("entity.ghast.scream")), SoundSource.HOSTILE, 2.0F, 1.6F);
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(8))) {
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200));
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200));
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
            }
        }
        // Critter Snare: free the captured animal.
        if (event.getState().is(ModPlants.CRITTER_SNARE.get())) {
            int captured = event.getState().getValue(CritterSnareBlock.CAPTURED);
            if (captured != 0) {
                release(level, pos, BuiltInRegistries.ENTITY_TYPE.getValue(
                        Identifier.withDefaultNamespace(captured == 1 ? "bat" : "frog")));
            }
        }
    }

    private static void release(ServerLevel level, BlockPos pos, EntityType<?> type) {
        Entity entity = type.create(level, EntitySpawnReason.TRIGGERED);
        if (entity != null) {
            entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            level.addFreshEntity(entity);
        }
    }

    private ModCreatures() {}
}
