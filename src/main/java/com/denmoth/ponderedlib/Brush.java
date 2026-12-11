package com.denmoth.ponderedlib;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Draws plain coloured shapes into a scene. */
public record Brush(VertexConsumer out, Matrix4f pose) {
	public static Brush of(MultiBufferSource buffer, GuiGraphics graphics) {
		return new Brush(buffer.getBuffer(RenderType.debugQuads()), graphics.pose().last().pose());
	}

	public void line(Vec3 a, Vec3 b, double width, int argb) {
		Vec3 along = b.subtract(a);
		Vec3 side = along.cross(Math.abs(along.y) > .9 * along.length() ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0))
				.normalize().scale(width);
		Vec3 up = along.cross(side).normalize().scale(width);
		quad(a.add(side), b.add(side), b.subtract(side), a.subtract(side), argb);
		quad(a.add(up), b.add(up), b.subtract(up), a.subtract(up), argb);
	}

	public void box(Vec3 c, double x, double y, double z, int argb) {
		for (int s = -1; s <= 1; s += 2) {
			quad(c.add(s * x, -y, -z), c.add(s * x, y, -z), c.add(s * x, y, z), c.add(s * x, -y, z), argb);
			quad(c.add(-x, s * y, -z), c.add(x, s * y, -z), c.add(x, s * y, z), c.add(-x, s * y, z), argb);
			quad(c.add(-x, -y, s * z), c.add(x, -y, s * z), c.add(x, y, s * z), c.add(-x, y, s * z), argb);
		}
	}

	public void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int argb) {
		for (Vec3 v : new Vec3[]{a, b, c, d})
			out.addVertex(pose, (float) v.x, (float) v.y, (float) v.z).setColor(argb);
	}
}
