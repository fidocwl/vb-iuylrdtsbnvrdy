package com.example.targethealth;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Draws "[heart] 12/20" under the crosshair while you aim at another player.
 * The heart and number turn yellow when that player has absorption.
 * Press H (changeable in Controls) to open the settings screen.
 */
public class TargetHealthClient implements ClientModInitializer {
	public static final String MOD_ID = "targethealth";

	private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "target_health");

	// Vanilla heart sprites from the game's own HUD (no textures to ship).
	private static final Identifier HEART_RED = Identifier.withDefaultNamespace("hud/heart/full");
	private static final Identifier HEART_YELLOW = Identifier.withDefaultNamespace("hud/heart/absorbing_full");

	private static final int HEART_SIZE = 9;
	private static final int GAP = 2;

	private static KeyMapping openConfigKey;

	@Override
	public void onInitializeClient() {
		TargetHealthConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openConfigKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.targethealth.config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openConfigKey.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new TargetHealthConfigScreen());
				}
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, HUD_ID, TargetHealthClient::render);
	}

	private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			return;
		}

		HitResult hit = mc.hitResult;
		if (!(hit instanceof EntityHitResult entityHit) || !(entityHit.getEntity() instanceof Player target)) {
			return;
		}
		if (target == mc.player) {
			return;
		}

		// Read live values every frame so it updates as fast as the server sends health.
		int health = (int) Math.ceil(target.getHealth());
		int maxHealth = (int) Math.ceil(target.getMaxHealth());
		int absorption = (int) Math.ceil(target.getAbsorptionAmount());
		draw(graphics, mc.font, health, maxHealth, absorption);
	}

	/** Shared by the real HUD and the preview in the settings screen. */
	static void draw(GuiGraphics graphics, Font font, int health, int maxHealth, int absorption) {
		TargetHealthConfig cfg = TargetHealthConfig.get();
		boolean hasAbsorption = absorption > 0;

		String text = hasAbsorption
				? health + "+" + absorption + "/" + maxHealth
				: health + "/" + maxHealth;

		int totalWidth = HEART_SIZE + GAP + font.width(text);
		int x = graphics.guiWidth() / 2 - totalWidth / 2 + cfg.offsetX;
		int y = graphics.guiHeight() / 2 + cfg.offsetY;

		Identifier heart = hasAbsorption ? HEART_YELLOW : HEART_RED;
		int color = 0xFF000000 | (hasAbsorption ? cfg.absorptionColor : cfg.normalColor);

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, heart, x, y, HEART_SIZE, HEART_SIZE);
		graphics.drawString(font, text, x + HEART_SIZE + GAP, y + 1, color, true);
	}
}
