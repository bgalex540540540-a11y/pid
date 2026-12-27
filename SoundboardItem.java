package com.nightmarechess.item;

import com.nightmarechess.server.Scheduler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

/** Plays a line, then repeats it quieter and lower to fake a cave echo. */
public class SoundboardItem extends AbilityItem {
    private final SoundEvent sound;

    public SoundboardItem(SoundEvent sound, Settings settings) {
        super(settings, 40);
        this.sound = sound;
    }

    @Override
    protected void activate(ServerPlayerEntity player) {
        ServerWorld world = player.getEntityWorld();
        double x = player.getX();
        double y = player.getEyeY();
        double z = player.getZ();
        play(world, x, y, z, 1.0f, 1.0f);
        Scheduler.later(6, () -> play(world, x, y, z, 0.5f, 0.96f));
        Scheduler.later(13, () -> play(world, x, y, z, 0.25f, 0.92f));
        Scheduler.later(21, () -> play(world, x, y, z, 0.12f, 0.88f));
    }

    private void play(ServerWorld world, double x, double y, double z, float volume, float pitch) {
        world.playSound(null, x, y, z, sound, SoundCategory.PLAYERS, volume, pitch);
    }
}
