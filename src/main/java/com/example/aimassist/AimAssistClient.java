package com.example.aimassist;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import java.util.Comparator;

public class AimAssistClient implements ClientModInitializer {
  static boolean enabled = false;
  static final double RANGE = 6.0;
  static final float SMOOTH = 0.25f;
  static final KeyBinding.Category CATEGORY =
      KeyBinding.Category.create(Identifier.of("aimassist", "main"));

  @Override
  public void onInitializeClient() {
    KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
        "key.aimassist.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));

    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      while (toggle.wasPressed()) {
        enabled = !enabled;
        if (client.player != null)
          client.player.sendMessage(Text.literal("Aim assist: " + (enabled ? "ON" : "OFF")), true);
      }
      if (!enabled || client.player == null || client.world == null) return;

      Entity t = client.world.getOtherEntities(client.player,
              client.player.getBoundingBox().expand(RANGE),
              e -> e instanceof LivingEntity && e.isAlive() && !(e instanceof PlayerEntity))
          .stream().min(Comparator.comparingDouble(client.player::distanceTo)).orElse(null);
      if (t == null) return;

      Vec3d d = t.getBoundingBox().getCenter().subtract(client.player.getEyePos());
      float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
      float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));

      client.player.setYaw(client.player.getYaw()
          + MathHelper.wrapDegrees(yaw - client.player.getYaw()) * SMOOTH);
      client.player.setPitch(client.player.getPitch()
          + (pitch - client.player.getPitch()) * SMOOTH);
    });
  }
}
