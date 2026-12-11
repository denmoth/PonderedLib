package com.denmoth.ponderedexample;

import com.denmoth.ponderedlib.SceneKit;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

/** Every mod has one of these, with whatever its own scenes keep repeating. */
class Kit extends SceneKit<Kit> {
	Kit(SceneBuilder s, SceneBuildingUtil u, String id, String title) {
		super(Example.ID, s, u, id, title, 5, 1.2f);
	}
}
