package com.denmoth.ponderedlib;

import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;

/** Lightning, light beams, flowing fluids: anything painted anew every frame. */
public final class Glow extends AnimatedSceneElementBase {
	public interface Painter {
		void paint(Brush brush, float time);
	}

	private final int life;
	private final Painter painter;
	int age;

	/** life: in ticks, negative to stay. */
	public Glow(int life, Painter painter) {
		this.life = life;
		this.painter = painter;
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (++age == life)
			setVisible(false);
	}

	@Override
	protected void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		painter.paint(Brush.of(buffer, graphics), age + pt);
	}
}
