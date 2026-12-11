package com.denmoth.ponderedexample;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** A mod with a few scenes made with the library: hold W over a pickaxe, a sword or a lightning rod. */
@Mod(value = Example.ID, dist = Dist.CLIENT)
public class Example implements PonderPlugin {
	public static final String ID = "pondered_example";

	public Example() {
		PonderIndex.addPlugin(this);
	}

	@Override
	public String getModId() {
		return ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		helper.forComponents(ResourceLocation.withDefaultNamespace("iron_pickaxe")).addStoryBoard("plate5", ExampleScenes::mining);
		helper.forComponents(ResourceLocation.withDefaultNamespace("iron_sword")).addStoryBoard("plate5", ExampleScenes::fighting);
		helper.forComponents(ResourceLocation.withDefaultNamespace("lightning_rod")).addStoryBoard("plate5", ExampleScenes::effects);
	}
}
