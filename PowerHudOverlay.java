package com.example.arcaneascension.client;

import com.example.arcaneascension.ArcaneAscensionMod;
import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.power.PowerType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class PowerHudOverlay {
    public static final IGuiOverlay HUD_OVERLAY = (gui, graphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        PlayerPowerCapability.get(mc.player).ifPresent(cap -> {
            PowerType power = cap.getActivePower();
            if (power == PowerType.NONE) return;

            int x = 12;
            int y = screenHeight - 68;
            int width = 176;
            int height = 52;

            // Dark translucent panel with power-colored border
            graphics.fill(x, y, x + width, y + height, 0xCC0F172A);
            int border = 0xFF000000 | power.colorHex;
            graphics.fill(x, y, x + width, y + 2, border);
            graphics.fill(x, y + height - 2, x + width, y + height, border);

            // Emblem badge on left
            graphics.fill(x + 6, y + 8, x + 30, y + 32, 0x44000000 | power.colorHex);
            graphics.drawCenteredString(mc.font, power.displayName.substring(0, 1), x + 18, y + 16, border);

            int level = cap.getLevel(power);
            PowerType.AbilitySpec spec = power.getAbility(cap.getSelectedAbilityIndex());
            String abilityName = spec != null ? spec.name() : "";

            graphics.drawString(mc.font, power.displayName + " §7[Ур." + level + "]", x + 36, y + 8, border, true);
            graphics.drawString(mc.font, "§fАбилка: §e" + abilityName, x + 36, y + 19, 0xFFFFFF, true);

            // Cooldown bar & timer
            float cdRatio = cap.getCooldownRatio();
            int barX = x + 36;
            int barY = y + 31;
            int barW = 130;
            int barH = 6;
            graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF1E293B);
            int readyWidth = Math.round(barW * (1.0f - cdRatio));
            int cdColor = cdRatio > 0 ? 0xFFEF4444 : 0xFF22C55E;
            graphics.fill(barX, barY, barX + readyWidth, barY + barH, cdColor);

            String cdText = cdRatio > 0
                    ? String.format("КД: %.1fс", cap.getCooldownTicksRemaining() / 20.0f)
                    : "ГОТОВО [R]";
            graphics.drawString(mc.font, cdText + " §8| [C/V]", x + 36, y + 40, 0xCBD5E1, false);
        });
    };

    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("arcane_power_hud", HUD_OVERLAY);
    }
}
