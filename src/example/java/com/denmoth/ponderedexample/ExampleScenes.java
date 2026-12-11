package com.denmoth.ponderedexample;

import com.denmoth.ponderedlib.Actor;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

class ExampleScenes {
	static void mining(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "mining", "Getting through a wall");
		k.fill("minecraft:stone", 0, 1, 3, 4, 3, 4).fill("minecraft:iron_ore", 2, 2, 3, 2, 2, 3).fill("minecraft:gold_ore", 2, 1, 4, 2, 1, 4);
		for (int y = 1; y < 4; y++)
			k.show(0, y, 3, 4, y, 4).idle(4);

		Actor player = Actor.player(k, 2.5, 1, -.3, 0).hold(k.stackOf("minecraft:iron_pickaxe"));
		k.idle(15).key(2, 2, 2).talk("A player can walk into the scene and show how it's done");
		player.walk(2.5, 1, 1.9);
		for (int z = 3; z < 5; z++) {
			for (int y = 2; y > 0; y--) {
				player.look(0, y == 2 ? 5 : 35);
				for (int i = 0; i < 3; i++) {
					player.swing();
					k.puff(ParticleTypes.CRIT, new Vec3(2.5, y + .5, z - .1), Vec3.ZERO, 2, 3).idle(8);
				}
				k.broken(2, y, z, z == 3 && y == 2 ? "minecraft:raw_iron" : z == 4 && y == 1 ? "minecraft:raw_gold" : "minecraft:cobblestone");
				k.idle(6);
			}
			player.look(0).walk(2.5, 1, z == 3 ? 2.9 : 2.2);
		}
		player.look(135);
		k.key(2, 1, 3).say("What breaks leaves its drops, and they fall like real ones");
	}

	static void fighting(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "fighting", "Dealing with visitors");
		Actor player = Actor.player(k, 1.2, 1, 1.6, 135);
		k.idle(15).key().focus(new Vec3(1.1, 2.2, 1.5)).talk("Actors can be dressed and armed");
		EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST};
		String[] armor = {"boots", "leggings", "chestplate"};
		for (int i = 0; i < 3; i++) {
			player.wear(slots[i], k.stackOf("minecraft:iron_" + armor[i]));
			k.idle(10);
		}
		player.hold(k.stackOf("minecraft:iron_sword"));
		k.idle(10);
		player.offhand(k.stackOf("minecraft:shield"));
		k.idle(50);

		Vec3 front = new Vec3(2, 2, 2.2);
		Actor[] zombies = {Actor.zombie(k, 4.5, 3.7, 115), Actor.zombie(k, 3, 4.6, 150)};
		for (Actor zombie : zombies)
			k.puff(ParticleTypes.POOF, zombie.chest(), Vec3.ZERO, 6, 2);
		zombies[0].go(2.4, 1, 2.3, .05);
		zombies[1].go(2.9, 1, 4.2, .04);
		player.look(-60).use(InteractionHand.OFF_HAND, true);
		k.key().focus(front).talk("There are monsters to fight, too");
		k.idle(60);
		for (int i = 0; i < 2; i++) {
			zombies[0].swing();
			k.idle(3).puff(ParticleTypes.CRIT, front, Vec3.ZERO, 4, 3).idle(18);
		}
		player.use(InteractionHand.OFF_HAND, false);
		for (Actor zombie : zombies) {
			k.idle(8);
			for (int i = 0; i < 3; i++) {
				player.swing();
				zombie.hurt().knockback(player);
				if (i == 2)
					zombie.die();
				else
					zombie.go(2.4, 1, 2.3, .09);
				k.puff(ParticleTypes.SWEEP_ATTACK, front, Vec3.ZERO, 1, 1).idle(26);
			}
			if (zombie == zombies[0])
				zombies[1].go(2.4, 1, 2.3, .09);
			k.idle(18);
		}
		player.hold(ItemStack.EMPTY).offhand(ItemStack.EMPTY).look(135);
		k.idle(8);
		player.cheer();
		k.idle(15);
	}

	static void effects(SceneBuilder s, SceneBuildingUtil u) {
		Kit k = new Kit(s, u, "effects", "Making it pretty");
		k.place("minecraft:copper_block", 3, 1, 4).place("minecraft:lightning_rod", 3, 2, 4);
		for (int x = 2; x > 0; x--)
			k.place("minecraft:chain[axis=x]", x, 1, 4);
		k.place("minecraft:redstone_lamp", 0, 1, 4).idle(5);
		k.key(3, 2, 4).talk("Lightning strikes");
		for (int i = 0; i < 3; i++)
			k.lightning(new Vec3(3.5, 3, 4.5)).puff(ParticleTypes.ELECTRIC_SPARK, new Vec3(3.5, 3, 4.5), new Vec3(0, .05, 0), 4, 4).idle(24);

		k.key(1, 1, 4).pulse(0xffc830, .13, 2.5, 1, 4, .45, 1, 4);
		k.talk("Energy runs");
		k.idle(35).swap("minecraft:redstone_lamp[lit=true]", 0, 1, 4).idle(40);

		k.place("minecraft:spruce_log", 4, 1, 1).place("minecraft:barrel[facing=up]", 4, 2, 1);
		for (int x = 3; x > 1; x--)
			k.place("minecraft:lightning_rod[facing=west]", x, 2, 1);
		k.place("minecraft:cauldron", 1, 1, 1).key(1, 2, 1).pulse(0x3f76e4, .16, 3.4, 2, 1, 1.75, 2, 1);
		k.idle(28);
		// a Glow is painted anew every frame, so it can be anything: here, water pouring out of the last rod
		k.glow(-1, (brush, time) -> {
			Vec3 last = spout(0);
			for (double way = .1; way <= Math.min(1.01, time / 8); way += .1) {
				Vec3 next = spout(way);
				brush.line(last, next, .07 + Math.sin(time * .9 - way * 9) * .012, 0xe03f76e4);
				last = next;
			}
		});
		k.puff(ParticleTypes.SPLASH, new Vec3(1.5, 1.95, 1.5), Vec3.ZERO, 1.5f, 70).talk("Water pours");
		for (int level = 1; level < 4; level++)
			k.idle(20).set("minecraft:water_cauldron[level=" + level + "]", 1, 1, 1);

		k.place("minecraft:chest[facing=north]", 0, 1, 2).idle(25).key(0, 1, 2).talk("And items go everywhere");
		for (String item : new String[]{"diamond", "emerald", "apple", "gold_ingot", "amethyst_shard", "cookie", "ender_pearl", "diamond"}) {
			double turn = item.hashCode();
			k.drop("minecraft:" + item, new Vec3(.5, 2, 2.5), new Vec3(Math.cos(turn) * .07 + .04, .28, Math.sin(turn) * .07), 110).idle(6);
		}
		k.idle(80);
	}

	/** Where the water is at some point of its way from the rod to the cauldron. */
	private static Vec3 spout(double way) {
		return new Vec3(2 - way * .5, 2.5 - way * way * .9, 1.5);
	}
}
