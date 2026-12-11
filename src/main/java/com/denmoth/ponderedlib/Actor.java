package com.denmoth.ponderedlib;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Rotations;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiFunction;
import java.util.function.Consumer;

/** A creature that does what the scene tells it to. */
public final class Actor {
	private static final float WALK = .13f;

	private final SceneKit<?> k;
	private final Vec3 start;
	/** Where it stands at this point of the script. */
	private Vec3 planned;
	private LivingEntity body;
	private Vec3 goal;
	private double speed, pace;
	/** In the air, or pushed around: how it moves, and the height it comes down to. */
	private Vec3 push;
	private double ground;
	private float facing, pitch;
	private boolean dying, stiff, lowering;
	private float[] arms;
	private float armsShown, armsShownBefore;

	private Actor(SceneKit<?> k, Vec3 start, float yaw, BiFunction<Level, Actor, LivingEntity> species) {
		this.k = k;
		this.start = planned = start;
		// the scene may be played again, so it starts over with a new one
		k.s.world().createEntity(level -> {
			goal = push = null;
			arms = null;
			armsShown = armsShownBefore = pitch = 0;
			pace = 0;
			dying = stiff = lowering = false;
			facing = yaw;
			body = species.apply(level, this);
			body.moveTo(start.x, start.y, start.z, yaw, 0);
			body.setYBodyRot(yaw);
			body.setYHeadRot(yaw);
			body.yBodyRotO = body.yHeadRotO = yaw;
			return body;
		});
	}

	public static Actor zombie(SceneKit<?> k, double x, double z, float yaw) {
		return new Actor(k, new Vec3(x, 1, z), yaw, (level, actor) -> new Zombie(level) {
			@Override
			public void tick() {
				actor.tick();
			}
		});
	}

	/** Whether the viewer's character may also show up where it only adds to the picture. */
	public static boolean everywhere() {
		return PonderedLib.ACTORS.get() == PonderedLib.Actors.EVERYWHERE;
	}

	/** The viewer's character, for scenes that need one. If it is turned off, its tools are seen on their own. */
	public static Actor player(SceneKit<?> k, double x, double y, double z, float yaw) {
		Vec3 at = new Vec3(x, y, z);
		if (PonderedLib.ACTORS.get() != PonderedLib.Actors.NEVER)
			return new Actor(k, at, yaw, PlayerActor::new);
		return new Actor(k, at, yaw, (level, actor) -> {
			ArmorStand stand = new ArmorStand(level, x, y, z) {
				@Override
				public void tick() {
					actor.tick();
				}
			};
			stand.setInvisible(true);
			stand.setShowArms(true);
			stand.setRightArmPose(new Rotations(-20, 0, 0));
			return stand;
		});
	}

	void tick() {
		body.yBodyRotO = body.yBodyRot;
		body.yHeadRotO = body.yHeadRot;
		// capes swing by the difference to these
		body.setOldPosAndRot();
		body.hurtTime = Math.max(0, body.hurtTime - 1);
		body.oAttackAnim = body.attackAnim;
		if (body.swinging && ++body.swingTime > 6) {
			body.swinging = false;
			body.swingTime = 0;
		}
		body.attackAnim = body.swingTime / 6f;
		if (dying && ++body.deathTime >= 20)
			body.discard();
		armsShownBefore = armsShown;
		armsShown = Mth.approach(armsShown, lowering || arms == null ? 0 : 1, .15f);
		float turn = facing, stride = 0;
		if (push != null) {
			body.setPos(body.position().add(push));
			push = new Vec3(push.x * .8, push.y - .06, push.z * .8);
			if (push.y < 0 && body.getY() <= ground) {
				body.setPos(body.getX(), ground, body.getZ());
				push = null;
			}
		} else if (goal != null) {
			Vec3 left = goal.subtract(body.position());
			double distance = left.length();
			// sets off and comes to a halt gradually
			pace = Math.min(Math.min(speed, pace + speed * .25), distance * .4 + .015);
			if (distance <= pace) {
				goal = null;
				pace = 0;
			} else {
				if (left.horizontalDistance() > .01 && !stiff)
					turn = (float) (Mth.atan2(left.z, left.x) * Mth.RAD_TO_DEG) - 90;
				left = left.scale(pace / distance);
			}
			body.setPos(body.position().add(left));
			stride = stiff ? 0 : (float) Math.min(1, left.horizontalDistance() * 4);
		}
		// the head leads, the body follows
		body.setYHeadRot(body.yHeadRot + Mth.clamp(Mth.wrapDegrees(turn - body.yHeadRot) * .4f, -24, 24));
		body.setYBodyRot(body.yBodyRot + Mth.clamp(Mth.wrapDegrees(turn - body.yBodyRot) * .28f, -16, 16));
		body.setYRot(body.yBodyRot);
		body.setXRot(Mth.lerp(.3f, body.getXRot(), pitch));
		body.walkAnimation.update(stride, .4f);
	}

	/** Called while its model is being posed. */
	public void pose(HumanoidModel<?> model, float partialTick) {
		float shown = Mth.lerp(partialTick, armsShownBefore, armsShown);
		if (arms == null || shown == 0)
			return;
		pose(model.rightArm, arms[0], arms[1], shown);
		pose(model.leftArm, arms[2], arms[3], shown);
	}

	private void pose(ModelPart arm, float x, float z, float shown) {
		float share = shown * shown * (3 - 2 * shown);
		arm.xRot = Mth.lerp(share, arm.xRot, x * Mth.DEG_TO_RAD);
		arm.yRot = Mth.lerp(share, arm.yRot, 0);
		arm.zRot = Mth.lerp(share, arm.zRot, z * Mth.DEG_TO_RAD);
	}

	public Vec3 feet() {
		return body == null ? start : body.position();
	}

	public Vec3 chest() {
		return feet().add(0, 1.1, 0);
	}

	/** Only there while the scene plays. */
	public LivingEntity body() {
		return body;
	}

	public Actor then(Consumer<LivingEntity> action) {
		k.s.addInstruction(scene -> action.accept(body));
		return this;
	}

	/** Moves there without waiting. */
	public Actor go(double x, double y, double z, double speed) {
		Vec3 to = planned = new Vec3(x, y, z);
		return then(e -> {
			goal = to;
			this.speed = speed;
			Vec3 way = to.subtract(e.position());
			if (way.horizontalDistance() > .01 && !stiff)
				facing = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90;
		});
	}

	/** Walks there and waits until it has arrived. */
	public Actor walk(double x, double y, double z) {
		double distance = planned.distanceTo(new Vec3(x, y, z));
		go(x, y, z, WALK);
		k.idle((int) (distance / WALK) + 12);
		return this;
	}

	/** Moves without moving its legs or turning around, as when hanging from something. */
	public Actor carried(boolean carried) {
		return then(e -> stiff = carried);
	}

	public Actor look(float yaw) {
		return look(yaw, 0);
	}

	public Actor look(float yaw, float down) {
		return then(e -> {
			facing = yaw;
			pitch = down;
		});
	}

	/** Holds its arms like this: how far forward and how far to the side, in degrees, right arm first. */
	public Actor arms(float rightX, float rightZ, float leftX, float leftZ) {
		return then(e -> {
			lowering = false;
			arms = new float[]{rightX, rightZ, leftX, leftZ};
			armsShown = Math.min(armsShown, .3f);
		});
	}

	public Actor relax() {
		return then(e -> lowering = true);
	}

	public Actor hold(ItemStack item) {
		return then(e -> e.setItemInHand(InteractionHand.MAIN_HAND, item.copy()));
	}

	public Actor offhand(ItemStack item) {
		return then(e -> e.setItemInHand(InteractionHand.OFF_HAND, item.copy()));
	}

	public Actor use(InteractionHand hand, boolean using) {
		return then(e -> {
			if (e instanceof PlayerActor player)
				player.use(hand, using);
		});
	}

	public Actor glide(boolean gliding) {
		return then(e -> {
			if (e instanceof PlayerActor player)
				player.glide(gliding);
		});
	}

	public Actor wear(EquipmentSlot slot, ItemStack item) {
		return then(e -> e.setItemSlot(slot, item.copy()));
	}

	public Actor sneak(boolean sneaking) {
		return then(e -> e.setPose(sneaking ? Pose.CROUCHING : Pose.STANDING));
	}

	public Actor swing() {
		return then(e -> {
			e.swingingArm = InteractionHand.MAIN_HAND;
			e.swinging = true;
			e.swingTime = 0;
		});
	}

	private void push(Vec3 motion) {
		if (push == null)
			ground = body.getY();
		push = motion;
	}

	public Actor jump() {
		return then(e -> push(new Vec3(0, .33, 0)));
	}

	/** Jumps with its arms up and bobs up and down, as one does after a win. Takes about two and a half seconds. */
	public Actor cheer() {
		arms(-165, 15, -165, -15);
		k.idle(5);
		for (int i = 0; i < 3; i++) {
			jump();
			k.idle(12);
		}
		relax();
		for (int i = 0; i < 2; i++) {
			sneak(true);
			k.idle(4);
			sneak(false);
			k.idle(4);
		}
		return this;
	}

	/** Throws it back from whoever has hit it. It goes on with what it was doing once it has landed. */
	public Actor knockback(Actor from) {
		return then(e -> push(e.position().subtract(from.feet()).multiply(1, 0, 1).normalize().scale(.24).add(0, .2, 0)));
	}

	public Actor hurt() {
		return then(e -> e.hurtTime = e.hurtDuration = 10);
	}

	public Actor burn() {
		return then(e -> e.setRemainingFireTicks(400));
	}

	public Actor die() {
		return then(e -> {
			goal = null;
			dying = true;
			e.hurtTime = 10;
		});
	}

	public Actor leave() {
		return then(Entity::discard);
	}
}
