package com.denmoth.ponderedlib;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

@Mod(value = PonderedLib.ID, dist = Dist.CLIENT)
public class PonderedLib {
	public static final String ID = "pondered_lib";

	private static final ModConfigSpec.Builder CONFIG = new ModConfigSpec.Builder();
	public static final ModConfigSpec.EnumValue<Actors> ACTORS = CONFIG
			.comment("Where your character appears: in every scene it can help in, only where a tool needs a holder, or never")
			.defineEnum("actors", Actors.EVERYWHERE);
	public static final ModConfigSpec.BooleanValue EFFECTS = CONFIG
			.comment("Sparks on wires and fluids running through pipes").define("effects", true);

	public enum Actors implements TranslatableEnum {
		EVERYWHERE, WHERE_NEEDED, NEVER;

		@Override
		public Component getTranslatedName() {
			return Component.translatable(ID + ".configuration.actors." + name().toLowerCase(Locale.ROOT));
		}
	}

	public PonderedLib(ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, CONFIG.build());
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
}
