package dev.deathpointer.mixin;

import dev.deathpointer.DeathPointer;
import dev.deathpointer.DeathSpot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void deathpointer$newConnection(CallbackInfo ci) {
        DeathPointer.get().tracker().clear();
    }

    /** At HEAD this first runs on the network thread, which only passes the packet on. The main thread runs it again. */
    @Inject(method = "handlePlayerCombatKill", at = @At("HEAD"))
    private void deathpointer$recordDeath(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isSameThread()) {
            return;
        }
        DeathPointer mod = DeathPointer.get();
        LocalPlayer player = minecraft.player;
        if (!mod.config().enabled() || player == null || minecraft.level == null
                || minecraft.level.getEntity(packet.playerId()) != player) {
            return;
        }
        DeathSpot point = new DeathSpot(player.getX(), player.getY(), player.getZ(), minecraft.level.dimension(), System.nanoTime());
        mod.tracker().mark(point);
        if (mod.config().chatMessage()) {
            minecraft.gui.hud.getChat().addClientSystemMessage(Component.literal(point.chatLine()));
        }
    }
}
