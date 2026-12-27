package com.nightmarechess.item;

import com.nightmarechess.morph.MorphManager;
import com.nightmarechess.network.ModPayloads;
import com.nightmarechess.registry.ModContent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;

public class JumpscareScreamItem extends AbilityItem {
    public JumpscareScreamItem(Settings settings) {
        super(settings, 100);
    }

    @Override
    protected void activate(ServerPlayerEntity player) {
        ServerWorld world = player.getEntityWorld();
        MorphManager.broadcast(world.getServer(), new ModPayloads.Jumpscare(player.getUuid()));
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModContent.SCREAM, SoundCategory.PLAYERS, 1.0f, 1.0f);

        for (ServerPlayerEntity target : world.getPlayers()) {
            // Spectators are skipped so a spectating camera operator keeps a clean shot.
            if (target == player || target.isSpectator() || target.squaredDistanceTo(player) > 64.0) continue;
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2));
            ServerPlayNetworking.send(target, new ModPayloads.Shake(3.0f, 25));
        }
    }
}
