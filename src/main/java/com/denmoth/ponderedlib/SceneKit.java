package com.denmoth.ponderedlib;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.InputElementBuilder;
import net.createmod.ponder.api.element.PonderElement;
import net.createmod.ponder.api.element.TextElementBuilder;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.instruction.FadeIntoSceneInstruction;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Shorthand for the moves every scene repeats. Ids without a namespace are those of the mod given. */
public abstract class SceneKit<K extends SceneKit<K>> {
	public final SceneBuilder s;
	public final SceneBuildingUtil u;

	private final String mod;
	private Vec3 focus = Vec3.ZERO;

	protected SceneKit(String mod, SceneBuilder s, SceneBuildingUtil u, String id, String title, int plate, float scale) {
		this.mod = mod;
		this.s = s;
		this.u = u;
		PonderLevel level = s.getScene().getWorld();
		if (level != null) {
			// Ponder drops blocks set outside the schematic's bounds, and those only reach as high as its topmost block
			level.getBounds().encapsulate(new BlockPos(0, 24, 0));
			level.setChunkSource(new Detached(level.getChunkSource()));
		}
		s.title(id, title);
		s.configureBasePlate(0, 0, plate);
		fit(scale);
		s.addInstruction(scene -> scene.addElement(new PonderElementBase() {
			@Override
			public void tick(PonderScene playing) {
				fit(scale);
			}
		}));
		s.showBasePlate();
		s.idle(10);
	}

	/** A scene has a fixed size in GUI pixels, which is tiny on a big screen with a small GUI scale. */
	private void fit(float scale) {
		s.scaleSceneView(scale * Math.clamp(Minecraft.getInstance().getWindow().getGuiScaledHeight() / 270f, 1, 2.6f));
	}

	@SuppressWarnings("unchecked")
	private K self() {
		return (K) this;
	}

	private String id(String id) {
		return id.contains(":") ? id : mod + ":" + id;
	}

	public ItemStack stackOf(String id) {
		return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id(id))));
	}

	public BlockState block(String state) {
		try {
			return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), id(state), false).blockState();
		} catch (CommandSyntaxException e) {
			throw new IllegalArgumentException(state, e);
		}
	}

	/** Keeps blocks from reading, and running on, the real world's chunks at the scene's coordinates. */
	private static class Detached extends ChunkSource {
		private final ChunkSource real;

		Detached(ChunkSource real) {
			this.real = real;
		}

		@Override
		public LevelChunk getChunkNow(int x, int z) {
			return null;
		}

		@Override
		public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean load) {
			return real.getChunk(x, z, status, load);
		}

		@Override
		public void tick(BooleanSupplier hasTime, boolean tickChunks) {
		}

		@Override
		public String gatherStats() {
			return real.gatherStats();
		}

		@Override
		public int getLoadedChunksCount() {
			return real.getLoadedChunksCount();
		}

		@Override
		public LevelLightEngine getLightEngine() {
			return real.getLightEngine();
		}

		@Override
		public BlockGetter getLevel() {
			return real.getLevel();
		}
	}

	public K idle(int ticks) {
		s.idle(ticks);
		return self();
	}

	public K key() {
		s.addKeyframe();
		return self();
	}

	public K set(String state, int x, int y, int z) {
		return set(block(state), new BlockPos(x, y, z));
	}

	public K set(BlockState state, BlockPos pos) {
		s.world().setBlock(pos, state, false);
		return self();
	}

	/** Swaps a block that is already on show, with particles. */
	public K swap(String state, int x, int y, int z) {
		s.world().setBlock(new BlockPos(x, y, z), block(state), true);
		return self();
	}

	public K nbt(BlockPos pos, Consumer<CompoundTag> edit) {
		s.world().modifyBlockEntityNBT(u.select().position(pos), BlockEntity.class, edit, true);
		return self();
	}

	public K show(int x1, int y1, int z1, int x2, int y2, int z2) {
		return show(new BlockPos(x1, y1, z1), new BlockPos(x2, y2, z2));
	}

	public K show(BlockPos from, BlockPos to) {
		s.world().showSection(u.select().fromTo(from, to), Direction.DOWN);
		return self();
	}

	public K hide(int x1, int y1, int z1, int x2, int y2, int z2) {
		s.world().hideSection(u.select().fromTo(x1, y1, z1, x2, y2, z2), Direction.UP);
		return self();
	}

	public K place(String state, int x, int y, int z) {
		return set(state, x, y, z).show(x, y, z, x, y, z).idle(4);
	}

	/** Flips a lever. */
	public K toggle(BlockPos lever) {
		s.world().toggleRedstonePower(u.select().position(lever));
		s.effects().indicateRedstone(lever);
		return self();
	}

	public K focus(Vec3 at) {
		focus = at;
		return self();
	}

	/** What the next texts point at. */
	public K focus(int x, int y, int z) {
		return focus(u.vector().centerOf(x, y, z));
	}

	/** Starts a new step; its texts point at this block. */
	public K key(int x, int y, int z) {
		return key().focus(x, y, z);
	}

	private static int readingTime(String text) {
		return Math.clamp(text.length() * 4 / 3, 60, 130);
	}

	/** Shows text without waiting, for scenes that act while it is up. */
	public TextElementBuilder talk(String text) {
		return s.overlay().showText(readingTime(text)).text(text).pointAt(focus).placeNearTarget();
	}

	public K say(String text) {
		talk(text);
		return idle(readingTime(text) + 10);
	}

	public K say(PonderPalette color, String text) {
		talk(text).colored(color);
		return idle(readingTime(text) + 10);
	}

	public K talkShared(String key) {
		s.overlay().showText(75).sharedText(key).pointAt(focus).placeNearTarget();
		return self();
	}

	public K sayShared(String key) {
		return talkShared(key).idle(85);
	}

	public K hand(String item, int x, int y, int z) {
		InputElementBuilder input = s.overlay().showControls(u.vector().topOf(x, y, z), Pointing.DOWN, 40).rightClick();
		if (item != null)
			input.withItem(stackOf(item));
		return self();
	}

	public K outline(PonderPalette color, int x, int y, int z, int ticks) {
		return outline(color, u.select().position(x, y, z), ticks);
	}

	public K outline(PonderPalette color, Selection area, int ticks) {
		s.overlay().showOutline(color, new Object(), area, ticks);
		return self();
	}

	public K visible(PonderElement element, boolean visible) {
		s.addInstruction(scene -> element.setVisible(visible));
		return self();
	}

	public Glow glow(int life, Glow.Painter painter) {
		Glow glow = new Glow(life, painter);
		s.addInstruction(scene -> glow.age = 0);
		return fadeIn(0, glow);
	}

	/** A lightning bolt, the one thunderstorms bring. */
	public K lightning(Vec3 at) {
		s.world().createEntity(level -> {
			LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
			bolt.moveTo(at);
			bolt.setVisualOnly(true);
			return bolt;
		});
		return self();
	}

	/** The trace of a shot. */
	public K tracer(Supplier<Vec3> from, Supplier<Vec3> to, int rgb) {
		glow(5, (brush, time) -> {
			Vec3 a = from.get(), b = to.get();
			brush.line(a.lerp(b, Math.max(0, time / 5 - .4)), a.lerp(b, Math.min(1, time / 2)), .035, 0xff000000 | rgb);
		});
		return self();
	}

	/**
	 * Pulses running along the given block columns (x, y, z triples), as energy does in wires and fluids in pipes. To be seen
	 * on a wire or a pipe, they have to be thicker than it is; the thickness goes from the middle.
	 */
	public Glow pulse(int rgb, double thickness, double... path) {
		Vec3[] points = new Vec3[path.length / 3];
		for (int i = 0; i < points.length; i++)
			points[i] = new Vec3(path[3 * i] + .5, path[3 * i + 1] + .5, path[3 * i + 2] + .5);
		return glow(-1, (brush, time) -> {
			if (!PonderedLib.EFFECTS.get())
				return;
			double before = 0;
			for (int i = 1; i < points.length; i++) {
				Vec3 a = points[i - 1], b = points[i], way = b.subtract(a).normalize();
				double length = a.distanceTo(b), run = time * .06;
				for (double at = run % .8; at < before + length; at += .8)
					if (at >= before && at <= run)
						brush.box(a.add(way.scale(at - before)), reach(way.x, thickness), reach(way.y, thickness), reach(way.z, thickness), 0xe0000000 | rgb);
				before += length;
			}
		});
	}

	/** How far a pulse reaches along an axis, being a bit shorter along its way. */
	private static double reach(double way, double thickness) {
		return Math.abs(way) > .5 ? thickness * .7 : thickness;
	}

	/** Fills a box with one kind of block, without showing it. */
	public K fill(String state, int x1, int y1, int z1, int x2, int y2, int z2) {
		for (BlockPos pos : BlockPos.betweenClosed(x1, y1, z1, x2, y2, z2))
			set(block(state), pos.immutable());
		return self();
	}

	public K puff(ParticleOptions particle, Vec3 at, Vec3 motion, float amount, int ticks) {
		s.effects().emitParticles(at, s.effects().simpleParticleEmitter(particle, motion), amount, ticks);
		return self();
	}

	public <T extends AnimatedSceneElementBase> T fadeIn(int ticks, T element) {
		s.addInstruction(new FadeIntoSceneInstruction<>(ticks, null, element) {
			@Override
			@SuppressWarnings("unchecked")
			protected Class<T> getElementClass() {
				return (Class<T>) element.getClass();
			}
		});
		return element;
	}

	/** An item that travels through the given block columns (x, y, z triples) and is gone at the end. */
	public K item(String id, double... path) {
		Vec3[] points = new Vec3[path.length / 3];
		for (int i = 0; i < points.length; i++)
			points[i] = new Vec3(path[3 * i] + .5, path[3 * i + 1] + .15, path[3 * i + 2] + .5);
		s.world().createEntity(level -> new ItemRide(level, stackOf(id), points));
		return self();
	}

	/** A dropped item that falls, bounces off blocks and lies around for a while. */
	public K drop(String id, Vec3 at, Vec3 motion, int life) {
		s.world().createEntity(level -> new ItemEntity(level, at.x, at.y, at.z, stackOf(id), motion.x, motion.y, motion.z) {
			{
				setOldPosAndRot();
			}

			@Override
			public void tick() {
				super.tick();
				if (tickCount > life)
					discard();
			}
		});
		return self();
	}

	/** Breaks a block, leaving the item it drops. */
	public K broken(int x, int y, int z, String drop) {
		s.world().destroyBlock(new BlockPos(x, y, z));
		RandomSource random = RandomSource.create(x * 31L + y * 7L + z);
		return drop == null ? self() : drop(drop, new Vec3(x + .5, y + .4, z + .5),
				new Vec3((random.nextDouble() - .5) * .12, .1, (random.nextDouble() - .5) * .12), 80);
	}
}
