package dev.deathpointer.mixin;

import dev.deathpointer.DeathPointer;
import dev.deathpointer.DeathPointerConfig;
import dev.deathpointer.DeathSpot;
import dev.deathpointer.MarkerView;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void deathpointer$drawMarker(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || ((Hud) (Object) this).isHidden()) {
            return;
        }
        DeathPointer mod = DeathPointer.get();
        DeathPointerConfig config = mod.config();
        DeathSpot point = mod.tracker().current(config, minecraft.level.dimension(),
                player.getX(), player.getY(), player.getZ(), player.isAlive(), System.nanoTime());
        if (point == null) {
            return;
        }

        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 eye = camera.position();
        Vector3fc forward = camera.forwardVector();
        Vector3fc up = camera.upVector();
        Vector3fc left = camera.leftVector();
        MarkerView view = mod.view();
        view.update(point,
                player.getX(), player.getY(), player.getZ(),
                eye.x, eye.y, eye.z,
                forward.x(), forward.y(), forward.z(),
                up.x(), up.y(), up.z(),
                left.x(), left.y(), left.z(),
                camera.getFov(), graphics.guiWidth(), graphics.guiHeight());

        deathpointer$drawSkull(graphics, view, view.iconX() + 1, view.iconY() + 1, MarkerView.SHADOW_COLOR);
        deathpointer$drawSkull(graphics, view, view.iconX(), view.iconY(), config.color());
        if (config.showDistance()) {
            Font font = minecraft.font;
            String label = view.distanceLabel();
            graphics.text(font, label, view.distanceX(font.width(label)), view.distanceY(), MarkerView.TEXT_COLOR, true);
        }
    }

    @Unique
    private static void deathpointer$drawSkull(GuiGraphicsExtractor graphics, MarkerView view, int left, int top, int color) {
        for (int i = 0; i < view.strokeCount(); i++) {
            int x = left + view.strokeX(i);
            int y = top + view.strokeY(i);
            graphics.fill(x, y, x + view.strokeLength(i), y + MarkerView.DOT, color);
        }
    }
}
