package com.jsorrell.carpetskyadditions.helpers;

import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsCriteriaTriggers;
import com.jsorrell.carpetskyadditions.gen.SkyBlockStructures;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Playing {@link PortalMelody#ANCIENT_CITY} on Note Blocks in front of an Ancient City portal makes the portal
 * malfunction and spit out a Chiseled Soulshale.
 */
public class AncientPortalSoulshale {
    private static final double NOTE_RANGE = 12;
    private static final double PLAYER_RANGE = 50;
    private static final int COOLDOWN = 60 * 20;

    private record PortalKey(ResourceKey<Level> dimension, BoundingBox frame) {}

    private static class PortalState {
        final PortalMelody.Listener listener = new PortalMelody.Listener(PortalMelody.ANCIENT_CITY);
        long cooldownEnd = Long.MIN_VALUE;
    }

    // Only kept in memory: neither played tones nor cooldown survive a restart
    private static final Map<PortalKey, PortalState> PORTALS = new HashMap<>();
    private static final List<Malfunction> ACTIVE = new ArrayList<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> ACTIVE.removeIf(Malfunction::tick));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PORTALS.clear();
            ACTIVE.clear();
        });
    }

    /** Called whenever a Note Block makes a sound, whether it was used, hit, or powered. */
    public static void onNotePlayed(ServerLevel level, BlockPos pos, BlockState state) {
        if (!SkyAdditionsSettings.doAncientPortalSoulshale) return;

        BoundingBox frame = findPortalFrame(level, pos);
        if (frame == null) return;

        PortalState portal =
                PORTALS.computeIfAbsent(new PortalKey(level.dimension(), frame), key -> new PortalState());
        long time = level.getGameTime();
        if (time < portal.cooldownEnd) return;

        if (portal.listener.play(state.getValue(NoteBlock.INSTRUMENT), state.getValue(NoteBlock.NOTE), time)) {
            portal.cooldownEnd = time + COOLDOWN;
            ACTIVE.add(new Malfunction(level, frame, time));
        }
    }

    /**
     * Finds the portal from the saved structure data instead of searching for Reinforced Deepslate. The city center
     * piece gives the exact position and rotation of the frame, the same way as when the frame was generated. It is
     * therefore the same for every Note Block, and can't be faked. The blocks are then checked, because the frame is
     * missing when generateAncientCityPortals was off during generation.
     */
    private static BoundingBox findPortalFrame(ServerLevel level, BlockPos pos) {
        Structure ancientCity =
                level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(BuiltinStructures.ANCIENT_CITY);
        if (ancientCity == null) return null;

        StructureStart start = level.structureManager().getStructureAt(pos, ancientCity);
        if (start == null) return null;

        for (StructurePiece piece : start.getPieces()) {
            if (!SkyBlockStructures.AncientCityPortalStructure.isCityCenter(piece)) continue;
            BoundingBox frame = new SkyBlockStructures.AncientCityPortalStructure(piece).getFrame();
            if (AABB.of(frame).distanceToSqr(Vec3.atCenterOf(pos)) <= NOTE_RANGE * NOTE_RANGE
                    && isFrameIntact(level, frame)) {
                return frame;
            }
        }
        return null;
    }

    private static boolean isFrameIntact(ServerLevel level, BoundingBox frame) {
        for (BlockPos pos : framePositions(frame)) {
            if (!level.isLoaded(pos) || !level.getBlockState(pos).is(Blocks.REINFORCED_DEEPSLATE)) return false;
        }
        return true;
    }

    private static List<BlockPos> framePositions(BoundingBox frame) {
        boolean alongX = frame.getXSpan() > 1;
        List<BlockPos> positions = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                frame.minX(), frame.minY(), frame.minZ(), frame.maxX(), frame.maxY(), frame.maxZ())) {
            boolean horizontalSide = pos.getY() == frame.minY() || pos.getY() == frame.maxY();
            boolean verticalSide = alongX
                    ? pos.getX() == frame.minX() || pos.getX() == frame.maxX()
                    : pos.getZ() == frame.minZ() || pos.getZ() == frame.maxZ();
            if (horizontalSide || verticalSide) positions.add(pos.immutable());
        }
        return positions;
    }

    /**
     * The portal answering with the melody, starting up, failing and collapsing. Only sounds and particles, nothing is
     * damaged.
     */
    private static class Malfunction {
        private static final List<PortalMelody.Tone> TONES = PortalMelody.ANCIENT_CITY.tones();
        private static final int TONE_INTERVAL = 4;
        // The first tone comes one interval after the player's last tone, and the chord one interval after the last tone
        private static final int CHORD = (TONES.size() + 1) * TONE_INTERVAL;
        // Lets the chord ring out before the portal starts up
        private static final int STARTUP = CHORD + 12;
        private static final int STARTUP_DURATION = 84;
        private static final int END = STARTUP + STARTUP_DURATION;

        private final ServerLevel level;
        private final BoundingBox frame;
        private final Vec3 center;
        private final boolean alongX;
        private final long startTime;
        private int age = -1;

        Malfunction(ServerLevel level, BoundingBox frame, long startTime) {
            this.level = level;
            this.frame = frame;
            this.startTime = startTime;
            center = AABB.of(frame).getCenter();
            alongX = frame.getXSpan() > 1;
        }

        /** @return whether the malfunction is over */
        boolean tick() {
            // Follow the game time, so that the effects pause when the game is frozen
            while (age < level.getGameTime() - startTime && age < END) {
                runEffects(++age);
            }
            return END <= age;
        }

        private void runEffects(int age) {
            if (age < STARTUP) {
                playMelody(age);
            } else {
                runStartupEffects(age - STARTUP);
            }
        }

        /** The portal plays the melody back with the exact pitches, and then all the tones at once. */
        private void playMelody(int age) {
            if (age == CHORD) {
                TONES.forEach(this::playTone);
            } else if (0 < age && age < CHORD && age % TONE_INTERVAL == 0) {
                playTone(TONES.get(age / TONE_INTERVAL - 1));
            }
        }

        private void playTone(PortalMelody.Tone tone) {
            // The same volume as a Note Block
            sound(SoundEvents.NOTE_BLOCK_HARP.value(), 3, tone.pitch());
        }

        private void runStartupEffects(int age) {
            if (age <= 20 && age % 5 == 0) soulsAlongFrame();
            switch (age) {
                case 0 -> sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2, 1);
                case 20, 32, 44 -> {
                    sound(SoundEvents.WARDEN_HEARTBEAT, 2, 1);
                    particlesInOpening(ParticleTypes.SCULK_CHARGE_POP, 60, 0.02);
                }
                case 50 -> {
                    particles(ParticleTypes.SONIC_BOOM, center, 1, Vec3.ZERO, 0);
                    sound(SoundEvents.PORTAL_TRIGGER, 0.4f, 1);
                }
                case 70 -> {
                    sound(SoundEvents.BEACON_DEACTIVATE, 2, 0.8f);
                    particlesInOpening(ParticleTypes.LARGE_SMOKE, 80, 0.02);
                }
                case 80 -> {
                    sound(SoundEvents.GENERIC_EXPLODE.value(), 0.6f, 0.5f);
                    particles(ParticleTypes.EXPLOSION, center, 3, new Vec3(0.5, 0.5, 0.5), 0);
                }
                case STARTUP_DURATION -> ejectSoulshale();
                default -> {}
            }
        }

        private void soulsAlongFrame() {
            RandomSource random = level.getRandom();
            for (BlockPos pos : framePositions(frame)) {
                if (random.nextBoolean()) continue;
                // Just outside one of the two faces of the frame, or the frame would hide the particles
                double side = random.nextBoolean() ? 0.7 : -0.7;
                Vec3 particlePos = Vec3.atCenterOf(pos).add(alongX ? 0 : side, 0, alongX ? side : 0);
                // With a count of 0, the spread is used as the direction of the particle
                particles(ParticleTypes.SCULK_SOUL, particlePos, 0, new Vec3(0, 1, 0), 0.08);
            }
        }

        private void ejectSoulshale() {
            Player target = level.getNearestPlayer(center.x, center.y, center.z, PLAYER_RANGE, false);
            Vec3 direction = alongX ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
            if (target != null) {
                Vec3 toTarget = target.position().subtract(center).multiply(1, 0, 1);
                if (toTarget.lengthSqr() > 1.0E-4) direction = toTarget.normalize();
            }

            ItemEntity item = new ItemEntity(
                    level,
                    center.x,
                    center.y,
                    center.z,
                    new ItemStack(Items.CHISELED_SOULSHALE),
                    direction.x * 0.25,
                    0.2,
                    direction.z * 0.25);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
            sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 1);

            for (ServerPlayer player : level.players()) {
                if (player.distanceToSqr(center) <= PLAYER_RANGE * PLAYER_RANGE) {
                    SkyAdditionsCriteriaTriggers.ANCIENT_PORTAL_SOULSHALE.trigger(player);
                }
            }
        }

        private void sound(SoundEvent sound, float volume, float pitch) {
            level.playSound(null, center.x, center.y, center.z, sound, SoundSource.BLOCKS, volume, pitch);
        }

        private void particlesInOpening(ParticleOptions particle, int count, double speed) {
            // The spread is a standard deviation, so a quarter of the size keeps most particles inside the opening
            double width = (Math.max(frame.getXSpan(), frame.getZSpan()) - 2) / 4.0;
            double height = (frame.getYSpan() - 2) / 4.0;
            particles(particle, center, count, new Vec3(alongX ? width : 0.1, height, alongX ? 0.1 : width), speed);
        }

        private void particles(ParticleOptions particle, Vec3 pos, int count, Vec3 spread, double speed) {
            // The portal is so wide that the normal limit of 32 blocks is too short
            level.sendParticles(
                    particle, true, false, pos.x, pos.y, pos.z, count, spread.x, spread.y, spread.z, speed);
        }
    }
}
