package com.denmoth.ponderedlib;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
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
			.comment("Who appears in scenes: your character wherever it can help, your character only where it has to, or Steve wherever he can help")
			.defineEnum("actors", Actors.EVERYWHERE);
	public static final ModConfigSpec.BooleanValue EFFECTS = CONFIG
			.comment("Sparks on wires and fluids running through pipes").define("effects", true);

	public enum Actors implements TranslatableEnum {
		EVERYWHERE, WHERE_NEEDED, STEVE;

		@Override
		public Component getTranslatedName() {
			return Component.translatable(ID + ".configuration.actors." + name().toLowerCase(Locale.ROOT));
		}
	}

	public PonderedLib(IEventBus bus, ModContainer container) {
		container.registerConfig(ModConfig.Type.CLIENT, CONFIG.build());
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
		bus.addListener((FMLLoadCompleteEvent event) -> event.enqueueWork(() -> share(container)));
	}

	/** Mods that depend on the library offer its settings as their own, unless they have a settings screen already. */
	private static void share(ModContainer library) {
		ModList.get().forEachModContainer((id, mod) -> {
			if (mod.getModInfo().getDependencies().stream().anyMatch(d -> d.getModId().equals(ID))
					&& mod.getCustomExtension(IConfigScreenFactory.class).isEmpty())
				mod.registerExtensionPoint(IConfigScreenFactory.class, (self, parent) -> new ConfigurationScreen(library, parent));
		});
	}
}
