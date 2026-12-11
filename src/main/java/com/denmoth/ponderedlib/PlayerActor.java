package com.denmoth.ponderedlib;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

import java.util.UUID;

/** The viewer in person, or Steve instead, so that tools are held the way they are in the game. */
public class PlayerActor extends RemotePlayer {
	private static final PlayerSkin STEVE = new PlayerSkin(ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png"),
			null, null, null, PlayerSkin.Model.WIDE, true);
	private static final PlayerTeam NAMELESS = new PlayerTeam(new Scoreboard(), PonderedLib.ID);

	static {
		NAMELESS.setNameTagVisibility(Team.Visibility.NEVER);
	}

	public final Actor actor;
	private boolean caped;

	PlayerActor(Level scene, Actor actor) {
		super(Minecraft.getInstance().level, new GameProfile(UUID.randomUUID(), "Actor"));
		this.actor = actor;
		// it has to be lit as a part of the scene, not of the world behind it
		setLevel(scene);
		getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 127);
		setMainArm(Minecraft.getInstance().player.getMainArm());
	}

	@Override
	public PlayerSkin getSkin() {
		return PonderedLib.ACTORS.get() == PonderedLib.Actors.STEVE ? STEVE : Minecraft.getInstance().player.getSkin();
	}

	@Override
	public PlayerTeam getTeam() {
		return NAMELESS;
	}

	/** Uses what it holds, such as blocking with a shield. */
	void use(InteractionHand hand, boolean using) {
		useItem = using ? getItemInHand(hand) : ItemStack.EMPTY;
		useItemRemaining = using ? 72000 : 0;
		setLivingEntityFlag(LIVING_ENTITY_FLAG_IS_USING, using);
		setLivingEntityFlag(LIVING_ENTITY_FLAG_OFF_HAND, hand == InteractionHand.OFF_HAND);
	}

	void glide(boolean gliding) {
		setSharedFlag(FLAG_FALL_FLYING, gliding);
		setPose(gliding ? Pose.FALL_FLYING : Pose.STANDING);
		fallFlyTicks = 0;
	}

	@Override
	public void tick() {
		if (isFallFlying())
			fallFlyTicks++;
		actor.tick();
		xCloakO = xCloak;
		yCloakO = yCloak;
		zCloakO = zCloak;
		// the cape trails behind, except at the start
		double pull = caped ? .25 : 1;
		xCloak += (getX() - xCloak) * pull;
		yCloak += (getY() - yCloak) * pull;
		zCloak += (getZ() - zCloak) * pull;
		if (!caped) {
			xCloakO = xCloak;
			yCloakO = yCloak;
			zCloakO = zCloak;
			caped = true;
		}
	}
}
