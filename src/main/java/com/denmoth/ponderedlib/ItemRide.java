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
		if (left.length() > speed)
			left = left.normalize().scale(speed);
		else
			next++;
		setPos(position().add(left));
	}
}
