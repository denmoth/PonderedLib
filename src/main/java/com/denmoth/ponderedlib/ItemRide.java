package com.denmoth.ponderedlib;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An item that follows a path, falling where it leads straight down. Belts do not move items without a server. */
class ItemRide extends ItemEntity {
	private final Vec3[] path;
	private int next = 1;
	private double fall;

	ItemRide(Level level, ItemStack stack, Vec3[] path) {
		super(level, path[0].x, path[0].y, path[0].z, stack, 0, 0, 0);
		this.path = path;
		// or it would be seen flying in from the corner of the scene
		setOldPosAndRot();
	}

	@Override
	public void tick() {
		age++;
		if (next == path.length) {
			discard();
			return;
		}
		Vec3 left = path[next].subtract(position());
		boolean falling = left.y < 0 && left.horizontalDistance() < .05;
		fall = falling ? fall + .03 : 0;
		double speed = falling ? fall : .07;
		Vec3 at = position();
		// goes around corners without slowing down
		while (next < path.length && path[next].distanceTo(at) <= speed) {
			speed -= path[next].distanceTo(at);
			at = path[next++];
		}
		if (next < path.length)
			at = at.add(path[next].subtract(at).normalize().scale(speed));
		setPos(at);
	}
}
